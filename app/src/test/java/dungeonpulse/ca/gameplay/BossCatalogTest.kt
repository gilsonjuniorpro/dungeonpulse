package dungeonpulse.ca.gameplay

import org.junit.Assert.assertTrue
import org.junit.Test

class BossCatalogTest {
    @Test
    fun bossHpAndRewardsScaleMonotonicallyAcrossFiveBiomes() {
        val ordered = (0..4).map { BossCatalog.forBiomeIndex(it) }
        for (i in 0 until ordered.lastIndex) {
            assertTrue(ordered[i + 1].maxHp > ordered[i].maxHp)
            assertTrue(ordered[i + 1].creditReward > ordered[i].creditReward)
            assertTrue(ordered[i].attackCooldownPhase2 < ordered[i].attackCooldownPhase1)
        }
    }
}
