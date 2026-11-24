package dungeonpulse.ca.match

/**
 * Coordinates pause/resume transitions between UI chrome, Android lifecycle, and [DungeonLoop].
 */
class PauseController(
    private val loop: DungeonLoop,
    private val onPauseStateChanged: (Boolean) -> Unit = {},
) {
    /** True while the run is paused. */
    val isPaused: Boolean get() = loop.isPaused

    /** Toggles pause state when the run has not finished. */
    fun toggle(): Boolean {
        if (loop.isFinished) return false
        val next = !loop.isPaused
        loop.setPaused(next)
        onPauseStateChanged(loop.isPaused)
        return loop.isPaused
    }

    /** Forces pause (e.g. Android Activity `onPause`). */
    fun pause() {
        if (!loop.isFinished && !loop.isPaused) {
            loop.setPaused(true)
            onPauseStateChanged(true)
        }
    }

    /** Resumes simulation when paused. */
    fun resume() {
        if (!loop.isFinished && loop.isPaused) {
            loop.setPaused(false)
            onPauseStateChanged(false)
        }
    }
}
