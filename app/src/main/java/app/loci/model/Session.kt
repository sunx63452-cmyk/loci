package app.loci.model

/** What the learner is doing in the palace. */
enum class Mode {
    /** Cards show the words; walk the path and place them in memory. */
    LEARN,

    /** Cards are blank; recall each word from its place, then grade yourself. */
    RECALL,
}

/** How much of a station's card is visible during recall. */
enum class Visibility {
    HIDDEN,
    HINT,
    REVEALED,
}

/**
 * The state of one walk through the palace. Immutable: every action returns a new session.
 *
 * @param size Number of stations.
 * @param current Station the learner is at.
 * @param visibility Per-station card visibility during recall.
 * @param grades Per-station self-grades during recall: true = got it, false = again.
 */
data class Session(
    val size: Int,
    val mode: Mode = Mode.LEARN,
    val current: Int = 0,
    val visibility: List<Visibility> = List(size) { Visibility.HIDDEN },
    val grades: Map<Int, Boolean> = emptyMap(),
) {
    init {
        require(size > 0) { "a session needs at least one station" }
        require(current in 0 until size) { "current station out of range" }
        require(visibility.size == size) { "visibility must have one entry per station" }
    }

    val graded: Int
        get() = grades.size

    val correct: Int
        get() = grades.values.count { it }

    /** True when every station has been graded in recall mode. */
    val finished: Boolean
        get() = mode == Mode.RECALL && grades.size == size

    /** Whether the word at [i] is visible right now. Always true while learning. */
    fun showsWord(i: Int): Boolean = mode == Mode.LEARN || visibility[i] == Visibility.REVEALED

    /** Whether the hint (emoji) at [i] is visible right now. */
    fun showsHint(i: Int): Boolean = mode == Mode.LEARN || visibility[i] != Visibility.HIDDEN

    fun goTo(i: Int): Session = copy(current = i.coerceIn(0, size - 1))

    fun next(): Session = goTo((current + 1) % size)

    fun previous(): Session = goTo((current - 1 + size) % size)

    fun startLearning(): Session = Session(size = size, mode = Mode.LEARN, current = current)

    /** Starts a fresh recall walk from the first station. */
    fun startRecall(): Session = Session(size = size, mode = Mode.RECALL, current = 0)

    fun hint(i: Int): Session {
        if (mode != Mode.RECALL || visibility[i] != Visibility.HIDDEN) return goTo(i)
        return copy(current = i, visibility = visibility.replace(i, Visibility.HINT))
    }

    fun reveal(i: Int): Session {
        if (mode != Mode.RECALL) return goTo(i)
        return copy(current = i, visibility = visibility.replace(i, Visibility.REVEALED))
    }

    /**
     * Records a self-grade for station [i] and moves on to the next ungraded station. A word
     * must be revealed before it can be graded; grading a hidden word does nothing.
     */
    fun grade(i: Int, gotIt: Boolean): Session {
        if (mode != Mode.RECALL || visibility[i] != Visibility.REVEALED || i in grades) return this
        val newGrades = grades + (i to gotIt)
        val nextStation = nextUngraded(after = i, grades = newGrades) ?: i
        return copy(current = nextStation, grades = newGrades)
    }

    private fun nextUngraded(after: Int, grades: Map<Int, Boolean>): Int? =
        (1..size).map { (after + it) % size }.firstOrNull { it !in grades }
}

private fun <T> List<T>.replace(index: Int, value: T): List<T> =
    mapIndexed { i, old -> if (i == index) value else old }
