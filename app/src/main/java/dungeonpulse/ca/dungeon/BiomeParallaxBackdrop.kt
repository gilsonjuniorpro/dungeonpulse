package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import kotlin.math.floor

/**
 * Multi-layer subterranean parallax backdrop drawn behind room geometry (zIndex = -10).
 */
class BiomeParallaxBackdrop(
    var abyssColor: RgbaColor = RgbaColor(0.039f, 0.055f, 0.075f, 1f),
    var farRibColor: RgbaColor = RgbaColor(0.075f, 0.105f, 0.145f, 0.65f),
    var runeEchoColor: RgbaColor = RgbaColor(0.110f, 0.360f, 0.380f, 0.25f),
) : Node() {
    init {
        zIndex = -10
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.setColor(abyssColor)
        drawContext.fillRectangle(camera.minX, camera.minY, camera.width, camera.height)

        // Far vaulted ribs scrolling at 0.25x camera speed.
        val ribSpacing = 192f
        val offsetX = (camera.minX * 0.25f) % ribSpacing
        val firstRib = floor((camera.minX - offsetX) / ribSpacing).toInt() * ribSpacing - ribSpacing
        drawContext.setColor(farRibColor)
        var x = firstRib + offsetX
        while (x < camera.maxX + ribSpacing) {
            drawContext.fillRectangle(x, camera.minY, 24f, camera.height)
            x += ribSpacing
        }

        // Subtle mid-depth horizontal rune seams scrolling at 0.45x camera speed.
        val seamSpacing = 144f
        val offsetY = (camera.minY * 0.45f) % seamSpacing
        val firstSeam = floor((camera.minY - offsetY) / seamSpacing).toInt() * seamSpacing - seamSpacing
        drawContext.setColor(runeEchoColor)
        var y = firstSeam + offsetY
        while (y < camera.maxY + seamSpacing) {
            drawContext.fillRectangle(camera.minX, y, camera.width, 3f)
            y += seamSpacing
        }
    }
}
