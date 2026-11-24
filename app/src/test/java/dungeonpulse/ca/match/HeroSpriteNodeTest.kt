package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroSkinCatalog
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertNotEquals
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

    @Test
    fun equippedSkinTintAltersRenderedColorCommands() {
        val camera = Camera(0f, 0f, 960f, 540f)
        val hero = HeroState.create(HeroId.Vanguard, 200f, 200f)
        val defaultDraw = RecordingDrawContext()
        val bronzeDraw = RecordingDrawContext()

        HeroSpriteNode(hero, HeroAnimationState()).render(defaultDraw, camera)
        val bronzeSkin = HeroSkinCatalog.byId("vanguard_bronze")!!
        HeroSpriteNode(hero, HeroAnimationState(), skinTint = bronzeSkin.tint).render(bronzeDraw, camera)

        assertNotEquals(defaultDraw.commands, bronzeDraw.commands)
    }
}
