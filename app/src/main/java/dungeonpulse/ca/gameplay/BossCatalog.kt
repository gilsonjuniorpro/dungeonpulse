package dungeonpulse.ca.gameplay

/** Unique boss identifier for each of the 5 campaign biomes. */
enum class BossId {
    CryptLord,
    SporeMatriarch,
    ForgeColossus,
    FrostLich,
    VoidArchon,
}

/** Pure stat and pattern spec for one biome boss. */
data class BossSpec(
    val id: BossId,
    val biomeIndex: Int,
    val maxHp: Int,
    val maxShield: Int,
    val moveSpeed: Float,
    val baseDamage: Int,
    val attackCooldownPhase1: Float,
    val attackCooldownPhase2: Float,
    val scoreReward: Int,
    val creditReward: Int,
)

/** Pure catalog of all 5 campaign biome bosses. */
object BossCatalog {
    private val specs: Map<BossId, BossSpec> = listOf(
        BossSpec(BossId.CryptLord, 0, maxHp = 460, maxShield = 70, moveSpeed = 118f, baseDamage = 22, attackCooldownPhase1 = 1.65f, attackCooldownPhase2 = 1.15f, scoreReward = 1200, creditReward = 120),
        BossSpec(BossId.SporeMatriarch, 1, maxHp = 560, maxShield = 90, moveSpeed = 108f, baseDamage = 25, attackCooldownPhase1 = 1.55f, attackCooldownPhase2 = 1.05f, scoreReward = 1500, creditReward = 160),
        BossSpec(BossId.ForgeColossus, 2, maxHp = 700, maxShield = 120, moveSpeed = 96f, baseDamage = 30, attackCooldownPhase1 = 1.70f, attackCooldownPhase2 = 1.20f, scoreReward = 1850, creditReward = 210),
        BossSpec(BossId.FrostLich, 3, maxHp = 780, maxShield = 160, moveSpeed = 126f, baseDamage = 32, attackCooldownPhase1 = 1.45f, attackCooldownPhase2 = 0.98f, scoreReward = 2200, creditReward = 260),
        BossSpec(BossId.VoidArchon, 4, maxHp = 940, maxShield = 220, moveSpeed = 136f, baseDamage = 36, attackCooldownPhase1 = 1.35f, attackCooldownPhase2 = 0.90f, scoreReward = 3000, creditReward = 350),
    ).associateBy { it.id }

    fun spec(id: BossId): BossSpec = specs.getValue(id)

    fun forBiomeIndex(index: Int): BossSpec =
        specs.values.first { it.biomeIndex == index.coerceIn(0, 4) }
}
