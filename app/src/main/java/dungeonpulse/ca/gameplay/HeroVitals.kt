package dungeonpulse.ca.gameplay

/**
 * Mutable runtime vitals for the active hero.
 */
class HeroVitals(
    val maxHp: Int,
    val maxShield: Int,
    val maxEnergy: Float,
    private val energyRegenPerSecond: Float,
    private val defaultHitIFrames: Float = 0.55f,
) {
    /** Current health points. */
    var hp: Int = maxHp
        private set

    /** Current energy shield points absorbed before HP. */
    var shield: Int = maxShield
        private set

    /** Current stamina/rune energy for dashes. */
    var energy: Float = maxEnergy
        private set

    /** Remaining invulnerability seconds. */
    var invulnerableSeconds: Float = 0f
        private set

    /** Cumulative HP+shield damage suffered during this run (for result card & star rating). */
    var totalDamageTaken: Int = 0
        private set

    val isAlive: Boolean get() = hp > 0
    val isInvulnerable: Boolean get() = invulnerableSeconds > 0f
    val hpFraction: Float get() = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val shieldFraction: Float get() = if (maxShield <= 0) 0f else (shield.toFloat() / maxShield).coerceIn(0f, 1f)
    val energyFraction: Float get() = (energy / maxEnergy.coerceAtLeast(1f)).coerceIn(0f, 1f)

    /**
     * Applies [amount] damage unless dead or invulnerable. Shield absorbs first, overflow hits HP.
     * Returns actual total damage applied.
     */
    fun takeDamage(amount: Int, grantIFrames: Boolean = true): Int {
        if (!isAlive || isInvulnerable || amount <= 0) return 0
        var remaining = amount
        val absorbed = minOf(shield, remaining)
        shield -= absorbed
        remaining -= absorbed
        val hpLost = minOf(hp, remaining)
        hp -= hpLost
        val applied = absorbed + hpLost
        totalDamageTaken += applied
        if (applied > 0 && grantIFrames && isAlive) {
            invulnerableSeconds = maxOf(invulnerableSeconds, defaultHitIFrames)
        }
        return applied
    }

    /** Restores up to [amount] HP without exceeding [maxHp]. */
    fun heal(amount: Int): Int {
        if (!isAlive || amount <= 0) return 0
        val before = hp
        hp = (hp + amount).coerceAtMost(maxHp)
        return hp - before
    }

    /** Restores up to [amount] shield points without exceeding [maxShield]. */
    fun addShield(amount: Int): Int {
        if (!isAlive || amount <= 0) return 0
        val before = shield
        shield = (shield + amount).coerceAtMost(maxShield)
        return shield - before
    }

    /** Attempts to consume [cost] energy; returns true when sufficient energy was available. */
    fun spendEnergy(cost: Float): Boolean {
        if (cost <= 0f) return true
        if (energy + 0.001f < cost) return false
        energy = (energy - cost).coerceAtLeast(0f)
        return true
    }

    /** Grants temporary invulnerability frames (e.g. during a dash). */
    fun grantInvulnerability(seconds: Float) {
        if (seconds > 0f) {
            invulnerableSeconds = maxOf(invulnerableSeconds, seconds)
        }
    }

    /** Advances timers and passive energy regeneration. */
    fun update(deltaSeconds: Float) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (invulnerableSeconds > 0f) {
            invulnerableSeconds = (invulnerableSeconds - dt).coerceAtLeast(0f)
        }
        if (isAlive && energy < maxEnergy) {
            energy = (energy + energyRegenPerSecond * dt).coerceAtMost(maxEnergy)
        }
    }

    companion object {
        fun fromSpec(spec: HeroSpec): HeroVitals = HeroVitals(
            maxHp = spec.maxHp,
            maxShield = spec.maxShield,
            maxEnergy = spec.maxEnergy,
            energyRegenPerSecond = spec.energyRegenPerSecond,
        )
    }
}
