package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroSpriteNodeTest {
    @Test
    fun rendersSilhouetteShadowAndAimCueForEachHeroArchetype() {
        val camera = Camera(0f, 0f, 960f, 540f)
        for (heroId in HeroId.entries) {
            val hero = HeroState.create(heroId, 200f, 200f)
            val node = HeroSpriteNode(hero, HeroAnimationState())
            val draw = RecordingDrawContext()
            node.render(draw, camera)
            assertTrue("Expected draw primitives for $heroId", draw.commands.size >= 4)
        }
    }
}
