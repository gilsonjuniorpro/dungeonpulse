/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.RgbaColor

/**
 * [DrawContext] that records drawing commands as strings.
 *
 * Use this in unit tests instead of OpenGL. After [render], assert on [commands].
 *
 * Typical use:
 * ```
 * val draw = RecordingDrawContext()
 * pulse.render(draw)
 * assertTrue(draw.commands.any { it.startsWith("rectangle") })
 * ```
 */
class RecordingDrawContext : DrawContext {
    /** Commands recorded since the last [reset], in draw order. */
    val commands = mutableListOf<String>()

    private val transformStack = ArrayDeque<AffineMatrix>()

    /** Current transform, starting at identity. */
    var matrix: AffineMatrix = AffineMatrix()
        private set

    /** Current draw color. */
    var color: RgbaColor = RgbaColor.white()
        private set

    override fun clear(color: RgbaColor) {
        commands += "clear(${color.red},${color.green},${color.blue},${color.alpha})"
    }

    override fun pushTransform() {
        transformStack.addLast(matrix.copy())
        commands += "push"
    }

    override fun popTransform() {
        matrix = transformStack.removeLast()
        commands += "pop"
    }

    override fun applyTransform(matrix: AffineMatrix) {
        this.matrix.multiplyByLocal(matrix)
        commands += "apply"
    }

    override fun setColor(color: RgbaColor) {
        this.color = color.copy()
        commands += "color(${color.red},${color.green},${color.blue},${color.alpha})"
    }

    override fun fillRectangle(x: Float, y: Float, width: Float, height: Float) {
        commands += "rectangle($x,$y,$width,$height)"
    }

    override fun strokeLine(startX: Float, startY: Float, endX: Float, endY: Float, thickness: Float) {
        commands += "line($startX,$startY,$endX,$endY,$thickness)"
    }

    override fun strokeRectangle(x: Float, y: Float, width: Float, height: Float, thickness: Float) {
        commands += "strokeRect($x,$y,$width,$height,$thickness)"
    }

    override fun fillCircle(centerX: Float, centerY: Float, radius: Float, segments: Int) {
        commands += "circle($centerX,$centerY,$radius,$segments)"
    }

    override fun drawTexture(
        texture: GpuTexture,
        u0: Float,
        v0: Float,
        u1: Float,
        v1: Float,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    ) {
        commands += "texture($u0,$v0,$u1,$v1,$x,$y,$width,$height)"
    }

    /** Clears recorded commands and restores identity transform and white color. */
    fun reset() {
        commands.clear()
        transformStack.clear()
        matrix = AffineMatrix()
        color = RgbaColor.white()
    }
}
