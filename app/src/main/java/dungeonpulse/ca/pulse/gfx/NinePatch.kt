/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

/**
 * Nine-slice patch that stretches the center and sides of a [TextureRegion]
 * while keeping the corners at their original size.
 *
 * Use this for panels, health bars, and speech balloons that must grow without
 * distorting the corners. Draw inside a [SpriteBatch] begin/end pair.
 *
 * Typical use:
 * ```
 * val panel = NinePatch(atlas.region(0, 0, 32, 32), left = 6, right = 6, top = 6, bottom = 6)
 * batch.begin()
 * panel.draw(batch, 16f, 16f, 200f, 80f)
 * batch.end(drawContext)
 * ```
 *
 * @param region source slice
 * @param left unstretched left border in pixels
 * @param right unstretched right border in pixels
 * @param top unstretched top border in pixels
 * @param bottom unstretched bottom border in pixels
 */
class NinePatch(
    val region: TextureRegion,
    val left: Int,
    val right: Int,
    val top: Int,
    val bottom: Int,
) {
    /**
     * Draws this patch into [batch] at ([x], [y]) sized [width] by [height].
     *
     * @param batch open sprite batch
     * @param x left
     * @param y top
     * @param width destination width
     * @param height destination height
     */
    fun draw(batch: SpriteBatch, x: Float, y: Float, width: Float, height: Float) {
        val leftW = left.toFloat().coerceAtMost(width)
        val rightW = right.toFloat().coerceAtMost((width - leftW).coerceAtLeast(0f))
        val topH = top.toFloat().coerceAtMost(height)
        val bottomH = bottom.toFloat().coerceAtMost((height - topH).coerceAtLeast(0f))
        val centerW = (width - leftW - rightW).coerceAtLeast(0f)
        val centerH = (height - topH - bottomH).coerceAtLeast(0f)
        val xCenter = x + leftW
        val xRight = x + leftW + centerW
        val yCenter = y + topH
        val yBottom = y + topH + centerH
        if (leftW > 0f && topH > 0f) batch.draw(region, x, y, leftW, topH)
        if (centerW > 0f && topH > 0f) batch.draw(region, xCenter, y, centerW, topH)
        if (rightW > 0f && topH > 0f) batch.draw(region, xRight, y, rightW, topH)
        if (leftW > 0f && centerH > 0f) batch.draw(region, x, yCenter, leftW, centerH)
        if (centerW > 0f && centerH > 0f) batch.draw(region, xCenter, yCenter, centerW, centerH)
        if (rightW > 0f && centerH > 0f) batch.draw(region, xRight, yCenter, rightW, centerH)
        if (leftW > 0f && bottomH > 0f) batch.draw(region, x, yBottom, leftW, bottomH)
        if (centerW > 0f && bottomH > 0f) batch.draw(region, xCenter, yBottom, centerW, bottomH)
        if (rightW > 0f && bottomH > 0f) batch.draw(region, xRight, yBottom, rightW, bottomH)
    }
}
