package uk.newbroman.diarhebion

import android.app.Application
import android.appwidget.AppWidgetManager
import android.widget.TextView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

class QuietSound : Sound {
    val played = mutableListOf<String>()
    var recorded: ((ShortArray?) -> Unit)? = null
    override fun proverb(i: Int, slow: Boolean, done: (Boolean) -> Unit) { played += "$i${if (slow) "s" else ""}"; done(true) }
    override fun own(voice: ShortArray, done: (Boolean) -> Unit) { played += "own"; done(true) }
    override fun record(done: (ShortArray?) -> Unit) { recorded = done }
    override fun endRecording() { recorded?.invoke(ShortArray(100)) }
    override fun stop() {}
}

/** Goes through every screen in every language and on small, large and dark screens; nothing may be cut off or too small. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class ScreensTest(private val lang: String, private val screen: String, private val font: Float) {
    @get:Rule(order = 0) val set = object : ExternalResource() {
        override fun before() {
            val tag = when (lang) { "pt-BR" -> "pt-rBR"; "zh-Hans" -> "b+zh+Hans"; else -> lang }
            RuntimeEnvironment.setQualifiers("$tag-$screen")
            RuntimeEnvironment.setFontScale(font)
        }
    }
    @get:Rule(order = 1) val rule = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val sound = QuietSound()
    private val faults = mutableListOf<String>()

    private fun look(name: String) {
        rule.waitForIdle()
        val root = rule.onRoot().fetchSemanticsNode()
        val dp = app.resources.displayMetrics.density
        for (n in rule.onAllNodes(hasClickAction()).fetchSemanticsNodes()) {
            if (n.size.height < 47.5 * dp || n.size.width < 47.5 * dp) faults += "$name: ${n.config} is ${n.size} px at $dp"
            if (n.positionInRoot.x + n.size.width > root.size.width + 1) faults += "$name: ${n.config} runs off the screen"
        }
        for (n in rule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), true).fetchSemanticsNodes()) {
            val got = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(got)
            for (r in got) {
                val s = r.layoutInput.text.text
                if (r.hasVisualOverflow) faults += "$name: cut off: $s"
                if (lang != "ja" && lang != "zh-Hans") for (l in 0 until r.lineCount - 1) {
                    val e = r.getLineEnd(l)
                    if (e in 1 until s.length && s[e - 1].isLetter() && s[e].isLetter()) faults += "$name: broken inside a word: $s"
                }
            }
        }
        rule.onRoot().captureRoboImage("build/shots/$lang-${screen.substringBefore('-')}${if ("-night" in screen) "-dark" else ""}-$name.png")
    }

    private fun tap(text: String) = press(rule.onAllNodes(hasText(text) and hasClickAction()).onFirst())
    /** What is not in the part that scrolls is in sight already. */
    private fun press(node: SemanticsNodeInteraction) { try { node.performScrollTo() } catch (e: AssertionError) { }; node.performClick() }

    @Test fun everyScreen() {
        val model = AppModel(app).also { it.sound = sound }
        var bought = ""
        val phone = object : Phone {
            override val version = "2.0.0 (4)"; override val fromPlay = true; override val canAddWidget = true
            override fun record() = model.record()
            override fun openStorePage() {}
            override fun refreshSupport() { model.support = Support.State(Support.IDS.zip(listOf("£1.99", "£4.99", "£9.99")) { a, b -> Support.Level(a, b) }) }
            override fun buy(id: String) { bought = id; model.support = model.support.copy(said = "thanks") }
            override fun addWidget() {}
        }
        rule.setContent { App(model, phone) }
        val t = model.texts
        assertEquals(lang, t.code)
        look("1-learn")
        tap(t["hear"]); tap(t["slow"]); assertEquals(listOf("0", "0s"), sound.played)
        tap(t["record"]); look("2-recording"); tap("■  " + t["stopRec"]); look("3-recorded")
        tap(t["compare"]); assertEquals(listOf("0", "own"), sound.played.takeLast(2))
        for (i in 1 until model.proverbs.size) { rule.runOnIdle { model.step(1) }; if (i % 4 == 0 || i == 22) look("learn$i") }
        rule.runOnIdle { model.open(3); model.favourite(3) }

        tap(t["allProverbs"]); look("4-list")
        rule.onNodeWithText(t["search"]).performTextInput("GWEL"); look("5-search")
        assertTrue(model.found().size in 8 until 30)
        rule.runOnIdle { model.search = "" }
        tap(t["favourites"]); assertEquals(listOf(3), model.found())
        tap(model.proverbs[3].cy); assertEquals(Page.PLAY, model.page)

        tap(t["tabCards"]); look("6-card"); rule.runOnIdle { model.turn() }; look("7-card-turned")
        rule.runOnIdle { while (model.pack.cards.isNotEmpty()) model.rate(true) }; look("8-cards-done")
        tap(t["shuffleAgain"]); assertEquals(63, model.pack.cards.size)

        tap(t["tabQuiz"]); look("9-quiz")
        rule.runOnIdle { model.pick(model.quiz.options.first { it != model.quiz.asked }) }; look("10-quiz-wrong")
        tap(t["next"])
        tap(t["modeHear"]); rule.runOnIdle { model.pick(model.quiz.asked) }; look("11-quiz-hear")
        rule.runOnIdle { while (!model.quiz.over) { model.pick(model.quiz.asked); model.nextQuestion() } }; look("12-quiz-end")
        assertEquals(10, model.best)

        tap(t["tabOrder"])
        rule.runOnIdle { while (model.order.words.size < 7) model.anotherOrder(); model.put(0); model.put(2); model.put(1) }; look("13-order")
        rule.runOnIdle { for (k in 3 until model.order.words.size) model.put(k); model.check() }; look("14-order-tried")
        tap(t["showAnswer"]); look("15-order-shown")

        press(rule.onNodeWithContentDescription(t["helpName"])); look("16-help")
        tap("${t.list("levels")[1]} · £4.99"); assertEquals("supporter_medium", bought); look("17-help-end")
        rule.runOnIdle { model.say("noMic") }; look("18-toast")
        rule.runOnIdle { model.show(Page.PLAY) }

        val kept = AppModel(app)
        assertEquals(listOf(3, setOf(3), 10, model.pack.cards), listOf(kept.at, kept.favourites, kept.best, kept.pack.cards))
        assertEquals(model.order.proverb, kept.order.proverb)
        assertEquals("", faults.distinct().joinToString("\n"))
    }

    @Test fun widget() {
        val shadow = shadowOf(AppWidgetManager.getInstance(app))
        val view = shadow.getViewFor(shadow.createWidget(ProverbWidget::class.java, R.layout.widget))
        val i = proverbOfDay(java.time.LocalDate.now().toEpochDay(), 63)
        assertEquals(Texts.proverbs(app)[i].cy, view.findViewById<TextView>(R.id.widget_cy).text.toString())
        assertEquals(Texts.load(app, lang).let { it.quote(it.meanings[i].t) }, view.findViewById<TextView>(R.id.widget_t).text.toString())
    }

    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2}")
        fun screens(): List<Array<Any>> = Texts.NAMES.keys.mapIndexed { i, l ->
            arrayOf<Any>(l, if (i % 2 == 0) "w360dp-h800dp-notnight-xhdpi" else "w360dp-h800dp-night-xhdpi", 1.15f)
        } + listOf(
            arrayOf<Any>("en", "w411dp-h891dp-notnight-xhdpi", 1f), arrayOf<Any>("en", "w800dp-h360dp-night-xhdpi", 1f),
            arrayOf<Any>("de", "w320dp-h640dp-notnight-xhdpi", 1.3f), arrayOf<Any>("bg", "w320dp-h640dp-night-xhdpi", 1.3f),
            arrayOf<Any>("fr", "w320dp-h640dp-notnight-xhdpi", 1.3f), arrayOf<Any>("nb", "w320dp-h640dp-notnight-xhdpi", 1.3f),
            arrayOf<Any>("pl", "w360dp-h800dp-night-xhdpi", 2f)
        )
    }
}
