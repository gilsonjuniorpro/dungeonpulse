package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Test

class EnemyProjectileResolverTest {
    @Test
    fun enemyShotDamagesHeroAndRecyclesWhileDashIFramesEvade() {
        val hero = HeroState.create(HeroId.Shadow, 200f, 200f)
        val pool = ProjectilePool(8)

        // Hero's own shot must not self-damage.
        pool.spawn(ProjectileOwner.Hero, 200f, 200f, 1f, 0f, 200f, 30)
        assertEquals(0, EnemyProjectileResolver.resolveHits(hero, pool))
        assertEquals(1, pool.activeProjectiles.size)

        // Enemy shot hits and recycles.
        pool.spawn(ProjectileOwner.Enemy, 205f, 200f, -1f, 0f, 200f, 15)
        assertEquals(15, EnemyProjectileResolver.resolveHits(hero, pool))
        assertEquals(1, pool.activeProjectiles.size)

        // While invulnerable, subsequent shot deals zero damage.
        pool.spawn(ProjectileOwner.Enemy, 200f, 200f, -1f, 0f, 200f, 15)
        assertEquals(0, EnemyProjectileResolver.resolveHits(hero, pool))
    }
}
