package app.loci.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTest {
    @Test
    fun learningShowsEverythingAndWalksInACircle() {
        var s = Session(size = 3)
        assertTrue(s.showsWord(1) && s.showsHint(1))
        s = s.next().next().next()
        assertEquals(0, s.current)
        s = s.previous()
        assertEquals(2, s.current)
        assertEquals(1, s.goTo(1).current)
        assertEquals(2, s.goTo(99).current)
    }

    @Test
    fun recallHidesWordsUntilHintAndReveal() {
        var s = Session(size = 3).goTo(2).startRecall()
        assertEquals(Mode.RECALL, s.mode)
        assertEquals(0, s.current)
        assertFalse(s.showsHint(0))
        assertFalse(s.showsWord(0))

        s = s.hint(0)
        assertTrue(s.showsHint(0))
        assertFalse(s.showsWord(0))

        s = s.reveal(0)
        assertTrue(s.showsWord(0))
        assertFalse(s.showsWord(1))
    }

    @Test
    fun hintAfterRevealDoesNotHideTheWord() {
        val s = Session(size = 2).startRecall().reveal(1).hint(1)
        assertEquals(Visibility.REVEALED, s.visibility[1])
    }

    @Test
    fun gradingNeedsAReveal() {
        val s = Session(size = 3).startRecall()
        assertSame(s, s.grade(0, gotIt = true))
    }

    @Test
    fun gradingMovesToNextUngradedStation() {
        var s = Session(size = 3).startRecall()
        s = s.reveal(0).grade(0, gotIt = true)
        assertEquals(1, s.current)
        s = s.reveal(2).grade(2, gotIt = false)
        // Station 0 is graded, so the walk continues at station 1.
        assertEquals(1, s.current)
        assertEquals(2, s.graded)
        assertEquals(1, s.correct)
        assertFalse(s.finished)

        s = s.reveal(1).grade(1, gotIt = true)
        assertTrue(s.finished)
        assertEquals(2, s.correct)
    }

    @Test
    fun aStationIsGradedOnlyOnce() {
        val s = Session(size = 2).startRecall().reveal(0).grade(0, gotIt = true)
        assertSame(s, s.grade(0, gotIt = false))
    }

    @Test
    fun switchingBackToLearnClearsRecallState() {
        val s = Session(size = 2).startRecall().reveal(0).grade(0, gotIt = true).startLearning()
        assertEquals(Mode.LEARN, s.mode)
        assertEquals(0, s.graded)
        assertTrue(s.visibility.all { it == Visibility.HIDDEN })
    }

    @Test
    fun learnModeIgnoresRecallActions() {
        val s = Session(size = 2)
        assertEquals(s.goTo(1), s.reveal(1))
        assertEquals(s.goTo(1), s.hint(1))
        assertSame(s, s.grade(1, gotIt = true))
        assertFalse(s.finished)
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptySessionIsRejected() {
        Session(size = 0)
    }
}
