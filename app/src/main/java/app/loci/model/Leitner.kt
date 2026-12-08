package app.loci.model

/**
 * Leitner spaced-repetition boxes.
 *
 * A word starts in box [NEW] (never graded). A correct answer moves it up one box, up to
 * [MAX]. A wrong answer sends it back to box [FIRST]. Words in box [MASTERED] or above count
 * as mastered.
 */
object Leitner {
    const val NEW = 0
    const val FIRST = 1
    const val MASTERED = 4
    const val MAX = 5

    /** The box after one grade. */
    fun next(box: Int, correct: Boolean): Int =
        if (correct) (box.coerceIn(NEW, MAX) + 1).coerceAtMost(MAX) else FIRST

    fun isMastered(box: Int): Boolean = box >= MASTERED

    /** Fraction of [boxes] that are mastered, 0 when empty. */
    fun mastery(boxes: Collection<Int>): Float =
        if (boxes.isEmpty()) 0f else boxes.count(::isMastered).toFloat() / boxes.size

    /**
     * Indices of the weakest words first: lowest box first, ties in palace order. Used to
     * point the learner at the stations that need another visit.
     */
    fun weakestFirst(boxes: List<Int>): List<Int> =
        boxes.indices.sortedWith(compareBy({ boxes[it] }, { it }))
}
