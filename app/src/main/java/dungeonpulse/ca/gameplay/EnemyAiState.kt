package dungeonpulse.ca.gameplay

/** High-level behavioral state for an enemy actor. */
enum class EnemyAiPhase {
    Idle,
    Chase,
    Windup,
    Attack,
    Recover,
    Leash,
    Dead,
}

/**
 * Shared finite state machine driving attack windups, strike frames, and recovery pauses.
 */
class EnemyAiBrain {
    var phase: EnemyAiPhase = EnemyAiPhase.Idle
        private set

    /** Normalized 0..1 progress through an active [EnemyAiPhase.Windup] telegraph. */
    var windupProgress: Float = 0f
        private set

    /** True on the exact tick [EnemyAiPhase.Attack] fires. */
    var justFiredAttack: Boolean = false
        private set

    /** Transitions to [next] cleanly. */
    fun transitionTo(next: EnemyAiPhase) {
        phase = next
        if (next != EnemyAiPhase.Windup) {
            windupProgress = 0f
        }
    }

    /**
     * Advances timers and returns whether the enemy fired its attack on this tick.
     */
    fun tickTimers(enemy: EnemyEntity, deltaSeconds: Float, recoverDuration: Float = 0.25f): Boolean {
        justFiredAttack = false
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (!enemy.isAlive) {
            phase = EnemyAiPhase.Dead
            return false
        }
        if (enemy.attackCooldown > 0f) {
            enemy.attackCooldown = (enemy.attackCooldown - dt).coerceAtLeast(0f)
        }
        when (phase) {
            EnemyAiPhase.Windup -> {
                enemy.windupRemaining = (enemy.windupRemaining - dt).coerceAtLeast(0f)
                val total = enemy.spec.windupSeconds.coerceAtLeast(0.01f)
                windupProgress = (1f - enemy.windupRemaining / total).coerceIn(0f, 1f)
                if (enemy.windupRemaining <= 0f) {
                    phase = EnemyAiPhase.Attack
                    justFiredAttack = true
                    enemy.attackCooldown = enemy.spec.attackCooldownSeconds
                    enemy.recoverRemaining = recoverDuration
                    return true
                }
            }
            EnemyAiPhase.Attack -> {
                phase = EnemyAiPhase.Recover
            }
            EnemyAiPhase.Recover -> {
                enemy.recoverRemaining = (enemy.recoverRemaining - dt).coerceAtLeast(0f)
                if (enemy.recoverRemaining <= 0f) {
                    phase = EnemyAiPhase.Chase
                }
            }
            else -> Unit
        }
        return false
    }

    /** Begins an attack windup if cooldown is ready. */
    fun startWindup(enemy: EnemyEntity): Boolean {
        if (!enemy.isAlive || enemy.attackCooldown > 0f) return false
        enemy.windupRemaining = enemy.spec.windupSeconds
        windupProgress = 0f
        phase = EnemyAiPhase.Windup
        return true
    }
}
