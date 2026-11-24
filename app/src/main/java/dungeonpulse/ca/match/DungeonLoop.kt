package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.Updatable

/** Lifecycle phase of an active dungeon run. */
enum class DungeonRunPhase {
    Running,
    Paused,
    Victory,
    Defeat,
}

/**
 * Core GL-thread simulation loop registered with `Pulse.addSystem`.
 *
 * Advances only while [phase] is [DungeonRunPhase.Running], keeping combat deterministic under
 * `FixedStep(60)`.
 */
class DungeonLoop(
    val config: DungeonLaunchConfig = DungeonLaunchConfig(),
    private val onStep: (deltaSeconds: Float, tick: Long) -> Unit = { _, _ -> },
    private val onPhaseChanged: (DungeonRunPhase) -> Unit = {},
) : Updatable {
    /** Current run phase. */
    var phase: DungeonRunPhase = DungeonRunPhase.Running
        private set

    /** Total simulation ticks processed while running. */
    var tickCount: Long = 0L
        private set

    /** Total active gameplay seconds accumulated while running. */
    var elapsedSeconds: Float = 0f
        private set

    /** True while paused. */
    val isPaused: Boolean get() = phase == DungeonRunPhase.Paused

    /** True once victory or defeat has been reached. */
    val isFinished: Boolean get() = phase == DungeonRunPhase.Victory || phase == DungeonRunPhase.Defeat

    override fun update(deltaSeconds: Float) {
        if (phase != DungeonRunPhase.Running) return
        val dt = deltaSeconds.coerceAtLeast(0f)
        tickCount++
        elapsedSeconds += dt
        onStep(dt, tickCount)
    }

    /** Freezes or resumes simulation without resetting run state. */
    fun setPaused(paused: Boolean) {
        if (isFinished) return
        val next = if (paused) DungeonRunPhase.Paused else DungeonRunPhase.Running
        if (next != phase) {
            phase = next
            onPhaseChanged(next)
        }
    }

    /** Marks the run finished as either victory or defeat (no-op if already finished). */
    fun finish(victory: Boolean) {
        if (isFinished) return
        phase = if (victory) DungeonRunPhase.Victory else DungeonRunPhase.Defeat
        onPhaseChanged(phase)
    }
}
