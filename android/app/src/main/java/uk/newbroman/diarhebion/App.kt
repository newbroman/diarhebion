package uk.newbroman.diarhebion

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun App(model: AppModel, phone: Phone) = Look(model.texts) {
    Box(Modifier.fillMaxSize().background(inks.paper).windowInsetsPadding(WindowInsets.safeDrawing), Alignment.TopCenter) {
        BackHandler(model.page != Page.PLAY) { model.show(Page.PLAY) }
        Box(Modifier.widthIn(max = 560.dp).fillMaxSize().semantics { paneTitle = paneName(model) }) {
            when (model.page) {
                Page.HELP -> Help(model, phone)
                Page.LIST -> ProverbList(model)
                Page.PLAY -> key(model.tab) {
                    when (model.tab) {
                        Tab.LEARN -> Learn(model, phone)
                        Tab.CARDS -> Cards(model, phone)
                        Tab.QUIZ -> QuizScreen(model, phone)
                        Tab.ORDER -> OrderScreen(model, phone)
                    }
                }
            }
        }
        Toast(model)
    }
}

private fun paneName(m: AppModel) = when (m.page) {
    Page.HELP -> m.texts["helpName"]; Page.LIST -> m.texts["allProverbs"]; Page.PLAY -> m.texts[m.tab.key]
}

/** The header, the tabs and a screen that scrolls, with [foot] always in the same place below it. */
@Composable
fun Play(model: AppModel, phone: Phone, foot: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Header(phone.version.substringBefore(' ')) { model.show(Page.HELP) }
            Tabs(model)
            Spacer(Modifier.height(16.dp))
            content()
            Spacer(Modifier.height(20.dp))
        }
        if (foot != null) Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) { foot() }
    }
}

/** A size that follows the phone's text size, but no further than the width of the screen allows. */
@Composable
private fun atMost(size: TextUnit, share: Float): TextUnit = with(LocalDensity.current) {
    min(size.toDp(), minOf(LocalConfiguration.current.screenWidthDp, 560).dp * share).toSp()
}

@Composable
private fun Header(version: String, help: () -> Unit) {
    val t = texts
    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Daffodil(Modifier.size(46.dp))
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            val title = atMost(30.sp, .072f)
            Say(
                buildAnnotatedString {
                    append(welsh("Diarhebion"))
                    withStyle(SpanStyle(inks.soft, atMost(15.sp, .04f), FontWeight.Normal, fontFamily = Newsreader)) { append("  $version") }
                },
                Modifier.semantics { heading() },
                TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Black, fontSize = title, lineHeight = title * 1.1f), inks.brandText
            )
            Aside(t["subtitle"], style = Type.small.copy(lineHeight = 18.sp))
        }
        val name = t["helpName"]
        Press(help, Modifier.semantics { contentDescription = name }, shape = CircleShape, padding = PaddingValues(0.dp)) {
            Say("?", style = Type.heading)
        }
    }
}

private val petal = Path().apply { moveTo(50f, 50f); cubicTo(36f, 33f, 38f, 12f, 50f, 3f); cubicTo(62f, 12f, 64f, 33f, 50f, 50f); close() }

@Composable
fun Daffodil(modifier: Modifier = Modifier) = Canvas(modifier) {
    scale(size.width / 100, size.height / 100, androidx.compose.ui.geometry.Offset.Zero) {
        val middle = androidx.compose.ui.geometry.Offset(50f, 50f)
        for (i in 0 until 6) rotate(60f * i, middle) { drawPath(petal, Color(0xFFE6B432)) }
        drawCircle(Color(0xFFE07B2A), 14f, middle)
        drawCircle(Color(0xFFA94A12), 8f, middle)
    }
}

@Composable
private fun Tabs(model: AppModel) {
    val outer = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(inks.card2, outer).border(2.dp, inks.line, outer).padding(6.dp).selectableGroup(),
        Arrangement.spacedBy(4.dp)
    ) {
        for (tab in Tab.entries) {
            val on = tab == model.tab
            Column(
                Modifier.weight(1f).fillMaxHeight().defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (on) inks.brand else Color.Transparent)
                    .selectable(on, role = Role.Tab) { model.show(tab) }.padding(horizontal = 1.dp, vertical = 4.dp),
                Arrangement.Center, Alignment.CenterHorizontally
            ) {
                val big = atMost(15.sp, .042f); val small = atMost(13.sp, .034f)
                Say(welsh(tab.cy), style = Type.button.copy(fontSize = big, lineHeight = big * 1.2f), color = if (on) Color.White else inks.ink, align = TextAlign.Center)
                Say(texts[tab.key], style = Type.small.copy(fontSize = small, lineHeight = small * 1.2f), color = if (on) Color.White else inks.soft, align = TextAlign.Center)
            }
        }
    }
}

/** Two choices side by side, one of them on. */
@Composable
fun Choice(first: String, second: String, secondOn: Boolean, choose: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(), Arrangement.spacedBy(8.dp)) {
        for ((text, second_) in listOf(first to false, second to true)) {
            val on = secondOn == second_
            val shape = RoundedCornerShape(12.dp)
            Box(
                Modifier.weight(1f).fillMaxHeight().defaultMinSize(minHeight = 48.dp).clip(shape)
                    .background(if (on) inks.card2 else Color.Transparent).border(if (on) 2.dp else 1.dp, if (on) inks.line else inks.soft, shape)
                    .selectable(on, role = Role.RadioButton) { choose(second_) }.padding(8.dp, 6.dp),
                Alignment.Center
            ) { Say((if (on) "✓ " else "") + text, style = Type.button, align = TextAlign.Center) }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.Toast(model: AppModel) {
    val now = model.toast
    LaunchedEffect(now) { if (now != null) { delay(6000); model.toast = null } }
    Box(Modifier.align(Alignment.BottomCenter).padding(16.dp, 80.dp).widthIn(max = 520.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
        if (now != null) Say(
            texts[now.second], Modifier.background(inks.ink, RoundedCornerShape(12.dp)).padding(16.dp, 12.dp),
            Type.body.copy(fontWeight = FontWeight.SemiBold), inks.paper, TextAlign.Center
        )
    }
}
