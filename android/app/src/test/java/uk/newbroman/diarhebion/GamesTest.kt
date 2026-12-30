package uk.newbroman.diarhebion

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale
import kotlin.math.sin
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class GamesTest {
    private val size = 63

    @Test fun cards_hardOnesComeBackAndKnownOnesRest() {
        val pack = Pack(size, Random(1))
        assertEquals((0 until size).toSet(), pack.cards.toSet())
        val hard = pack.cards.first()
        pack.rate(false)
        assertEquals(6, pack.cards.indexOf(hard))
        assertEquals(size, pack.cards.size)
        while (pack.cards.isNotEmpty()) pack.rate(pack.cards.first() != hard || pack.cards.count { it == hard } + pack.cards.size < 3)
        assertTrue(pack.known >= size - 1)
        pack.rate(true) // an empty pack: nothing happens
        pack.shuffle()
        assertTrue(pack.cards.size >= size - 1)
        while (pack.cards.isNotEmpty()) pack.rate(true)
        pack.shuffle()
        assertTrue("those known twice rest, unless all are", pack.cards.size <= 1 || pack.cards.size == size)
    }

    @Test fun cards_trickyOnesComeTwice() {
        val pack = Pack(size, Random(2))
        val hard = pack.cards.first()
        pack.rate(false)
        val saved = Pack(size).apply { restore(pack.save()) }
        assertEquals(pack.cards, saved.cards)
        assertEquals(pack.known, saved.known)
        saved.shuffle()
        assertEquals(2, saved.cards.count { it == hard })
        saved.restore("{broken"); saved.restore("""{"cards":[99],"level":[],"tricky":[]}""")
        assertEquals(size + 1, saved.cards.size)
    }

    @Test fun quiz_isFairAndKeepsItsPlace() {
        for (seed in 0 until 500) {
            val q = Quiz.fresh(size, Random(seed))
            assertEquals(10, q.asks.toSet().size)
            while (!q.over) {
                assertEquals(4, q.options.toSet().size)
                assertTrue(q.asked in q.options)
                assertTrue(Quiz.ALIKE.none { pair -> q.asked in pair && pair.all { it in q.options } })
                q.next() // not before an answer
                q.pick(q.asked); q.pick(q.options.first { it != q.asked })
                q.next()
            }
            assertEquals(10, q.right)
        }
        val q = Quiz.fresh(size); q.pick(q.options.first { it != q.asked }); q.next(); q.pick(q.asked)
        val r = Quiz.restore(q.save(), size)!!
        assertEquals(listOf(q.n, q.right, q.picked, q.options, q.asks), listOf(r.n, r.right, r.picked, r.options, r.asks))
        assertNull(Quiz.restore("nonsense", size)); assertNull(Quiz.restore(null, size))
    }

    @Test fun order_keepsWhatIsRight() {
        val o = Order(0, "Dyfal donc a dyr y garreg", Random(3))
        assertNull(o.check())
        for (k in listOf(0, 2, 1, 3, 5, 4)) o.put(k)
        assertEquals(false, o.check())
        assertArrayEquals(arrayOf(0, null, null, 3, null, null), o.slots)
        o.take(0); assertEquals(0, o.slots[0])
        o.put(1); o.put(2); o.put(4); o.take(4); o.put(4); o.put(5)
        assertEquals(true, o.check()); assertTrue(o.solved)
    }

    @Test fun order_aWordThatComesTwiceFitsBothPlaces() {
        val o = Order(11, "Heb Dduw, heb ddim")
        for (k in listOf(2, 1, 0, 3)) o.put(k)
        assertEquals(true, o.check())
        for (seed in 0 until 200) Order(0, "Hir pob aros", Random(seed)).let { assertNotEquals(it.words.indices.toList(), it.pool) }
    }

    @Test fun day_eachProverbOnce() {
        assertEquals(size, (20000L until 20000L + size).map { proverbOfDay(it, size) }.toSet().size)
        assertTrue(proverbOfDay(-1, size) in 0 until size)
    }

    @Test fun language_findsTheNearest() {
        fun best(vararg tags: String) = Texts.best(tags.map { Locale.forLanguageTag(it) })
        assertEquals("zh-Hans", best("zh-TW")); assertEquals("pt-BR", best("pt-PT")); assertEquals("nb", best("no-NO"))
        assertEquals("cy", best("ga-IE", "cy-GB")); assertEquals("en", best("ga-IE"))
    }

    @Test fun recording_isTrimmedAndMadeLouder() {
        assertNull(PhoneSound.tidy(ShortArray(0))); assertNull(PhoneSound.tidy(ShortArray(32000) { (it % 50).toShort() }))
        val voice = ShortArray(48000) { if (it in 16000 until 32000) (3000 * sin(it / 8.0)).toInt().toShort() else 0 }
        val tidy = PhoneSound.tidy(voice)!!
        assertTrue("${tidy.size}", tidy.size in 16000..24000)
        assertTrue(tidy.max() > 25000)
        assertFalse(tidy.take(1000).any { it > 100 })
    }
}
