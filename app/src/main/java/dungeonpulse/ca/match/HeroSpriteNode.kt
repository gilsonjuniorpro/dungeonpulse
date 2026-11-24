package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroPose
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.sin

/**
 * Visual Pulse [Node] rendering the hero's 2D sprite (when [art] is available), equipped Armory
 * [skinTint], bobbing walk cycle, i-frame flicker, and aiming chevron.
 */
class HeroSpriteNode(
    private val hero: HeroState,
    private val animation: HeroAnimationState,
    private val art: DungeonArtSheet? = null,
    private val skinTint: RgbaColor = RgbaColor.white(),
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
        val bobY = if (animation.pose == HeroPose.Walk) {
            sin(animation.stateElapsed * 16.0).toFloat() * 3f
        } else {
            0f
        }

        val sheet = art
        if (sheet != null && sheet.atlas.gpu?.isReady == true) {
            val accent = hero.spec.accentColor
            drawContext.setColor(RgbaColor(accent.red, accent.green, accent.blue, 0.85f * flickerAlpha))
            drawContext.fillCircle(hero.aimX * 26f, hero.aimY * 26f, 4.5f)

            val tint = if (animation.pose == HeroPose.Hurt) {
                RgbaColor(1f, 0.45f, 0.48f, flickerAlpha)
            } else {
                RgbaColor(skinTint.red, skinTint.green, skinTint.blue, flickerAlpha * skinTint.alpha)
            }
            drawContext.setColor(tint)
            val size = 56f
            drawContext.drawAtlas(
                sheet.atlas,
                sheet.hero(hero.spec.id),
                -size * 0.5f,
                -size * 0.56f + bobY,
                size,
                size,
            )
            return
        }

        // Geometric fallback for JVM tests (incorporates equipped skin tint)
        drawContext.setColor(shadowColor)
        drawContext.fillCircle(0f, 12f, 15f)
        val bodyTint = if (animation.pose == HeroPose.Hurt) {
            hurtFlash
        } else {
            RgbaColor(
                (armorDark.red * skinTint.red).coerceIn(0f, 1f),
                (armorDark.green * skinTint.green).coerceIn(0f, 1f),
                (armorDark.blue * skinTint.blue).coerceIn(0f, 1f),
                flickerAlpha,
            )
        }
        drawContext.setColor(bodyTint)
        when (hero.spec.id) {
            HeroId.Vanguard -> drawContext.fillRectangle(-15f, -15f + bobY, 30f, 30f)
            HeroId.Shadow -> drawContext.fillCircle(0f, bobY, 13f)
            HeroId.Arcane -> drawContext.fillRectangle(-12f, -16f + bobY, 24f, 32f)
        }
        val accent = hero.spec.accentColor
        drawContext.setColor(
            RgbaColor(
                (accent.red * skinTint.red).coerceIn(0f, 1f),
                (accent.green * skinTint.green).coerceIn(0f, 1f),
                (accent.blue * skinTint.blue).coerceIn(0f, 1f),
                flickerAlpha,
            ),
        )
        drawContext.fillCircle(hero.aimX * 14f, hero.aimY * 14f, 5.5f)
    }
}
