package uk.newbroman.diarhebion

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

enum class Tab(val cy: String, val key: String) {
    LEARN("Dysgu", "tabLearn"), CARDS("Cardiau", "tabCards"), QUIZ("Cwis", "tabQuiz"), ORDER("Trefnu", "tabOrder")
}

enum class Page { PLAY, LIST, HELP }
enum class Voice { NONE, RECORDING, READY }

/** Everything the screens show. It outlives a turn of the phone, and what matters is kept in [store] too. */
class AppModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    var sound: Sound = PhoneSound(app)
    val proverbs = Texts.proverbs(app)
    private val size = proverbs.size

    var texts by mutableStateOf(Texts.load(app, Texts.language(app))); private set
    var tab by mutableStateOf(Tab.LEARN); private set
    var page by mutableStateOf(Page.PLAY); private set
    /** A short message at the foot of the screen, by its key. Each one is new, even with the same words. */
    var toast by mutableStateOf<Pair<Int, String>?>(null)
    var support by mutableStateOf(Support.State())

    /** The games are plain objects: reading this in a screen draws it again after each move. */
    var moves by mutableIntStateOf(0); private set
    private inline fun move(what: () -> Unit) { what(); moves++ }

    // Learn
    var at by mutableIntStateOf(store.getInt("at", 0).coerceIn(0, size - 1)); private set
    var favourites by mutableStateOf(
        store.getStringSet("favourites", null).orEmpty().mapNotNull { it.toIntOrNull() }.filter { it in 0 until size }.toSet()
    ); private set
    var voice by mutableStateOf(Voice.NONE); private set
    private var own: ShortArray? = null
    var search by mutableStateOf("")
    var onlyFavourites by mutableStateOf(false)

    // Cards
    val pack = Pack(size).apply { restore(store.getString("pack", null)) }
    var turned by mutableStateOf(false); private set
    var welshFirst by mutableStateOf(store.getBoolean("welshFirst", false)); private set

    // Quiz: one to read and one to hear, each with its own round and best score
    var hearing by mutableStateOf(store.getBoolean("hearing", false)); private set
    private val quizzes = Array(2) { Quiz.restore(store.getString("quiz$it", null), size) ?: Quiz.fresh(size) }
    val quiz get() = quizzes[mode]
    private val mode get() = if (hearing) 1 else 0
    val best get() = store.getInt("best$mode", 0)

    // Order: the proverbs still to come, so that none comes twice before all have come once
    private var queue = store.getString("queue", null).orEmpty().split(",").mapNotNull { it.toIntOrNull() }.filter { it in 0 until size }
    var order = nextOrder(first = true); private set
    var note by mutableStateOf<String?>(null); private set

    fun reload() { val code = Texts.language(getApplication()); if (code != texts.code) texts = Texts.load(getApplication(), code) }

    fun language(code: String) {
        Texts.choose(getApplication(), code)
        if (code != texts.code) texts = Texts.load(getApplication(), code)
        ProverbWidget.refresh(getApplication())
    }

    fun show(t: Tab) { quiet(); tab = t; page = Page.PLAY }
    fun show(p: Page) { quiet(); page = p }

    /** Stops every sound and forgets the learner's recording. */
    fun quiet() { sound.stop(); voice = Voice.NONE; own = null }

    fun hear(i: Int, slow: Boolean = false) {
        if (voice == Voice.RECORDING) voice = Voice.NONE
        sound.proverb(i, slow) { if (!it) say("noSound") }
    }

    fun say(key: String) { toast = (toast?.first ?: 0) + 1 to key }

    fun open(i: Int) { quiet(); at = i.coerceIn(0, size - 1); store.edit().putInt("at", at).apply(); tab = Tab.LEARN; page = Page.PLAY }
    fun step(d: Int) = open((at + d + size) % size)

    fun favourite(i: Int) {
        favourites = if (i in favourites) favourites - i else favourites + i
        store.edit().putStringSet("favourites", favourites.map { it.toString() }.toSet()).apply()
    }

    /** The proverbs the list shows: what was typed may be in the Welsh or in any of its meanings. */
    fun found(): List<Int> {
        val words = plain(search).split(" ").filter { it.isNotBlank() }
        return proverbs.indices.filter { i ->
            if (onlyFavourites && i !in favourites) return@filter false
            val m = texts.meanings[i]
            val all = plain("${proverbs[i].cy} ${m.t} ${m.lit} ${m.mean}")
            words.all { it in all }
        }
    }

    fun record() {
        own = null; voice = Voice.RECORDING
        sound.record { got -> own = got; voice = if (got == null) Voice.NONE else Voice.READY; if (got == null) say("recFailed") }
    }
    fun endRecording() = sound.endRecording()
    fun mine() { own?.let { sound.own(it) { ok -> if (!ok) say("noSound") } } }
    fun compare() { val v = own ?: return; sound.proverb(at, false) { ok -> if (ok) sound.own(v) { if (!it) say("noSound") } else say("noSound") } }

    fun turn() { if (pack.cards.isNotEmpty()) turned = !turned }
    fun welshFirst() { welshFirst = !welshFirst; turned = false; store.edit().putBoolean("welshFirst", welshFirst).apply() }
    fun rate(knew: Boolean) = card { pack.rate(knew) }
    fun shuffle() = card { pack.shuffle() }
    private fun card(what: () -> Unit) { quiet(); turned = false; move(what); store.edit().putString("pack", pack.save()).apply() }

    fun hearing(on: Boolean) {
        if (on == hearing) return
        quiet(); hearing = on; store.edit().putBoolean("hearing", on).apply()
        if (on && !quiz.over && quiz.picked == null) hear(quiz.asked)
    }
    fun pick(i: Int) { quiet(); move { quiz.pick(i) }; keepQuiz(); if (!hearing || i != quiz.asked) hear(quiz.asked) }
    fun nextQuestion() {
        quiet(); move { quiz.next() }
        if (quiz.over && quiz.right > best) store.edit().putInt("best$mode", quiz.right).apply()
        keepQuiz()
        if (hearing && !quiz.over) hear(quiz.asked)
    }
    fun newQuiz() { quiet(); move { quizzes[mode] = Quiz.fresh(size) }; keepQuiz(); if (hearing) hear(quiz.asked) }
    private fun keepQuiz() = store.edit().putString("quiz$mode", quiz.save()).apply()

    private fun nextOrder(first: Boolean = false): Order {
        if (!first) queue = queue.drop(1)
        if (queue.isEmpty()) queue = (0 until size).shuffled()
        store.edit().putString("queue", queue.joinToString(",")).apply()
        return Order(queue[0], proverbs[queue[0]].cy)
    }
    fun anotherOrder() { quiet(); note = null; move { order = nextOrder() } }
    fun put(word: Int) { note = null; move { order.put(word) } }
    fun take(slot: Int) { note = null; move { order.take(slot) } }
    fun clear() { note = null; move { order.clear() } }
    fun check() = move {
        note = when (order.check()) { null -> "orderMore"; true -> "orderRight"; false -> "orderWrong" }
        if (order.solved) hear(order.proverb)
    }
    fun showOrder() = move { order.show(); note = "orderShown"; hear(order.proverb) }

    /** What the web page of 1.1.1 and before had kept. */
    fun moved(lang: String?, place: Int?) {
        if (lang != null) language(lang)
        if (place != null && at == 0) { at = place.coerceIn(0, size - 1); store.edit().putInt("at", at).apply() }
    }

    override fun onCleared() = sound.stop()
}
