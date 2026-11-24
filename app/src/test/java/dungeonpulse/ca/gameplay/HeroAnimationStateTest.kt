package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.HeroId
import org.junit.Assert.assertEquals
import org.junit.Test

class HeroAnimationStateTest {
    @Test
    fun resolvesPosePriorityAndCyclesWalkFrames() {
        val hero = HeroState.create(HeroId.Vanguard)
        val anim = HeroAnimationState()

        anim.update(hero, isDashing = false, deltaSeconds = 0.05f)
        assertEquals(HeroPose.Idle, anim.pose)

        hero.vx = 120f
        anim.update(hero, isDashing = false, deltaSeconds = 0.12f)
        assertEquals(HeroPose.Walk, anim.pose)

        anim.triggerAttack(0.15f)
        anim.update(hero, isDashing = false, deltaSeconds = 0.05f)
        assertEquals(HeroPose.Attack, anim.pose)

        anim.update(hero, isDashing = true, deltaSeconds = 0.05f)
        assertEquals(HeroPose.Dash, anim.pose)

        anim.triggerHurt(0.2f)
        anim.update(hero, isDashing = true, deltaSeconds = 0.05f)
        assertEquals(HeroPose.Hurt, anim.pose)

        hero.vitals.takeDamage(500, grantIFrames = false)
        anim.update(hero, isDashing = false, deltaSeconds = 0.05f)
        assertEquals(HeroPose.Dead, anim.pose)
    }
}
