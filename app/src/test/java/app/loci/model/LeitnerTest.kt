package app.loci.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeitnerTest {
    @Test
    fun correctAnswersClimbOneBoxUpToTheTop() {
        var box = Leitner.NEW
        val seen = mutableListOf<Int>()
        repeat(7) {
            box = Leitner.next(box, correct = true)
            seen += box
        }
        assertEquals(listOf(1, 2, 3, 4, 5, 5, 5), seen)
    }

    @Test
    fun wrongAnswerSendsBackToFirstBox() {
        assertEquals(Leitner.FIRST, Leitner.next(Leitner.MAX, correct = false))
        assertEquals(Leitner.FIRST, Leitner.next(Leitner.NEW, correct = false))
    }

    @Test
    fun outOfRangeBoxesAreClamped() {
        assertEquals(1, Leitner.next(-3, correct = true))
        assertEquals(Leitner.MAX, Leitner.next(99, correct = true))
    }

    @Test
    fun masteryCountsBoxesFromFourUp() {
        assertFalse(Leitner.isMastered(3))
        assertTrue(Leitner.isMastered(4))
        assertEquals(0f, Leitner.mastery(emptyList()), 0f)
        assertEquals(0.5f, Leitner.mastery(listOf(0, 3, 4, 5)), 1e-6f)
    }

    @Test
    fun weakestFirstSortsByBoxThenPalaceOrder() {
        assertEquals(listOf(1, 3, 0, 2), Leitner.weakestFirst(listOf(2, 0, 5, 0)))
    }
}
