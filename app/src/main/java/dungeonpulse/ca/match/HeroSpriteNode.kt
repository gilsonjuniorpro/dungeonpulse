package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroPose
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Visual Pulse [Node] rendering the active hero's silhouette, ground shadow, and weapon facing cue.
 */
class HeroSpriteNode(
    private val hero: HeroState,
    private val animation: HeroAnimationState,
) : Node() {
    private val shadowColor = RgbaColor(0.02f, 0.03f, 0.05f, 0.55f)
    private val armorDark = RgbaColor(0.14f, 0.18f, 0.24f, 1f)
    private val hurtFlash = RgbaColor(0.95f, 0.35f, 0.40f, 1f)

    init {
        zIndex = 10
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        if (!hero.isAlive) return
        val flickerAlpha = if (hero.vitals.isInvulnerable && ((animation.stateElapsed * 20f).toInt() and 1) == 1) {
            0.45f
        } else {
            1f
        }

        // Ground contact shadow
        drawContext.setColor(shadowColor)
        drawContext.fillCircle(0f, 12f, 15f)

        // Outer mantle / body silhouette
        val bodyTint = if (animation.pose == HeroPose.Hurt) {
            hurtFlash
        } else {
            RgbaColor(armorDark.red, armorDark.green, armorDark.blue, flickerAlpha)
        }
        drawContext.setColor(bodyTint)
        when (hero.spec.id) {
            HeroId.Vanguard -> drawContext.fillRectangle(-15f, -15f, 30f, 30f)
            HeroId.Shadow -> drawContext.fillCircle(0f, 0f, 13f)
            HeroId.Arcane -> drawContext.fillRectangle(-12f, -16f, 24f, 32f)
        }

        // Class accent trim & weapon cue pointing along aim vector
        val accent = hero.spec.accentColor
        drawContext.setColor(RgbaColor(accent.red, accent.green, accent.blue, flickerAlpha))
        drawContext.fillCircle(hero.aimX * 14f, hero.aimY * 14f, 5.5f)
    }
}
