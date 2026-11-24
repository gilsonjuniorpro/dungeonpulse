package dungeonpulse.ca.gameplay

/** Combat phase for a floor boss encounter. */
enum class BossPhase {
    Phase1,
    Phase2,
}

/**
 * Tracks boss phase transition at 50% HP and attack cycle scheduling.
 */
class BossPhaseController(
    val spec: BossSpec,
    private val phase2Threshold: Float = 0.50f,
    private val onEnterPhase2: () -> Unit = {},
) {
    var phase: BossPhase = BossPhase.Phase1
        private set

    var cooldownRemaining: Float = 0.85f
        private set

    var patternCycleIndex: Int = 0
        private set

    /** Evaluates current [hpFraction] (`0..1`) and returns true on ticks when a new attack pattern triggers. */
    fun update(hpFraction: Float, deltaSeconds: Float): Boolean {
        if (phase == BossPhase.Phase1 && hpFraction <= phase2Threshold && hpFraction > 0f) {
            phase = BossPhase.Phase2
            cooldownRemaining = minOf(cooldownRemaining, 0.35f)
            onEnterPhase2()
        }
        cooldownRemaining -= deltaSeconds.coerceAtLeast(0f)
        if (cooldownRemaining <= 0f) {
            cooldownRemaining = if (phase == BossPhase.Phase1) {
                spec.attackCooldownPhase1
            } else {
                spec.attackCooldownPhase2
            }
            patternCycleIndex++
            return true
        }
        return false
    }
}
