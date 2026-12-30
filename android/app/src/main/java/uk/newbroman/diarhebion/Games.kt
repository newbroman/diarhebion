package uk.newbroman.diarhebion

import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

private fun ints(a: JSONArray) = List(a.length()) { a.getInt(it) }

/**
 * The pack of cards. "Show again" brings a card back soon and marks it as tricky; "I knew it" moves it up a level.
 * A new pack holds the tricky ones twice and leaves out those known twice running, until every card is known.
 */
class Pack(private val size: Int, private val random: Random = Random) {
    var cards: List<Int> = emptyList(); private set
    /** 0: not seen, or known no longer. 1: known last time. 2: known twice running. */
    val level = IntArray(size)
    private val tricky = BooleanArray(size)
    val known get() = level.count { it > 0 }

    init { shuffle() }

    fun shuffle() {
        val rested = level.count { it >= 2 } == size
        val pack = (0 until size).filter { rested || level[it] < 2 }.shuffled(random).toMutableList()
        // the second time, always some way after the first
        for (i in tricky.indices) if (tricky[i] && i in pack) {
            val first = pack.indexOf(i)
            pack.add(minOf(pack.size, first + GAP + random.nextInt(GAP)), i)
        }
        cards = pack
    }

    fun rate(knew: Boolean) {
        val i = cards.firstOrNull() ?: return
        val rest = cards.drop(1)
        tricky[i] = !knew
        level[i] = if (knew) minOf(2, level[i] + 1) else 0
        // a card that comes again anyway is not put in a third time
        cards = if (knew || i in rest.take(GAP * 2)) rest else rest.toMutableList().apply { add(minOf(size, GAP), i) }
    }

    fun save(): String = JSONObject().put("cards", JSONArray(cards)).put("level", JSONArray(level.toList()))
        .put("tricky", JSONArray(tricky.toList())).toString()

    fun restore(saved: String?) {
        if (saved == null) return
        try {
            val o = JSONObject(saved)
            val c = ints(o.getJSONArray("cards")); val l = ints(o.getJSONArray("level")); val t = o.getJSONArray("tricky")
            if (c.any { it !in 0 until size } || l.size != size || t.length() != size) return
            cards = c; for (i in 0 until size) { level[i] = l[i].coerceIn(0, 2); tricky[i] = t.getBoolean(i) }
        } catch (e: org.json.JSONException) { /* start afresh */ }
    }

    private companion object { const val GAP = 6 }
}

/** Ten questions with four answers each. */
class Quiz private constructor(val asks: List<Int>, private val size: Int, private val random: Random) {
    var n = 0; private set
    var right = 0; private set
    var picked: Int? = null; private set
    var options: List<Int> = emptyList(); private set
    val over get() = n >= asks.size
    val asked get() = asks[n]

    private fun ask() {
        picked = null
        if (over) return
        val others = (0 until size).filter { x -> x != asked && ALIKE.none { asked in it && x in it } }
        options = (others.shuffled(random).take(3) + asked).shuffled(random)
    }

    fun pick(i: Int) { if (picked == null && !over) { picked = i; if (i == asked) right++ } }
    fun next() { if (picked != null) { n++; ask() } }

    fun save(): String = JSONObject().put("asks", JSONArray(asks)).put("n", n).put("right", right)
        .put("picked", picked ?: -1).put("options", JSONArray(options)).toString()

    companion object {
        const val ROUND = 10
        /** Pairs that mean nearly the same: never both in one question. */
        val ALIKE = listOf(setOf(39, 54), setOf(20, 60))

        fun fresh(size: Int, random: Random = Random) =
            Quiz((0 until size).shuffled(random).take(ROUND), size, random).apply { ask() }

        fun restore(saved: String?, size: Int): Quiz? = try {
            saved?.let { JSONObject(it) }?.let { o ->
                val asks = ints(o.getJSONArray("asks")); val opts = ints(o.getJSONArray("options"))
                if ((asks + opts).any { it !in 0 until size } || asks.size != ROUND || opts.size != 4) null
                else Quiz(asks, size, Random).apply {
                    n = o.getInt("n").coerceIn(0, ROUND); right = o.getInt("right").coerceIn(0, ROUND)
                    picked = o.getInt("picked").takeIf { it >= 0 }; options = opts
                }
            }
        } catch (e: org.json.JSONException) { null }
    }
}

/**
 * The words of a proverb to put in order. Each word is known by its place, so a word that comes twice is no trouble.
 * After a wrong try the words in the right place stay, and the others go back.
 */
class Order(val proverb: Int, cy: String, random: Random = Random) {
    val words: List<String> = cy.replace(",", "").split(" ")
    val pool: List<Int>
    val slots = arrayOfNulls<Int>(words.size)
    val fixed = BooleanArray(words.size)
    var solved = false; private set
    var shown = false; private set
    var tried = false; private set

    init {
        var p: List<Int>; var tries = 0
        do p = words.indices.shuffled(random) while (++tries < 20 && p.withIndex().all { (n, k) -> same(k, n) })
        pool = p
    }

    private fun same(a: Int, b: Int) = words[a].equals(words[b], ignoreCase = true)
    val left get() = pool.filter { it !in slots }

    fun put(word: Int) { val at = slots.indexOf(null); if (at >= 0 && word !in slots) slots[at] = word }
    fun take(slot: Int) { if (!fixed[slot]) slots[slot] = null }
    fun clear() { for (i in slots.indices) take(i) }

    /** True if right, false if not, null if words are left over. */
    fun check(): Boolean? {
        if (null in slots) return null
        tried = true
        for (i in slots.indices) if (same(slots[i]!!, i)) fixed[i] = true else slots[i] = null
        solved = null !in slots
        return solved
    }

    fun show() { shown = true; solved = true }
}

/** The proverb of the day: each one comes once in 63 days, never in the order of the list. */
fun proverbOfDay(epochDay: Long, size: Int): Int = Math.floorMod(epochDay * 26 + 5, size.toLong()).toInt()
