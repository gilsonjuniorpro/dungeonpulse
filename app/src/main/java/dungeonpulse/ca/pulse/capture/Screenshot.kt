/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.capture

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * RGBA8888 screenshot of the current GL framebuffer. Call on the GL thread after [Pulse.render].
 *
 * @param width surface width
 * @param height surface height
 */
object Screenshot {
    /**
     * Reads the color buffer. Rows are flipped to y-down (top row first).
     *
     * @param width pixels
     * @param height pixels
     * @return tightly packed RGBA, length `width * height * 4`
     */
    fun captureRgba(width: Int, height: Int): ByteArray {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val buffer = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
        GLES20.glReadPixels(0, 0, w, h, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buffer)
        val flipped = ByteArray(w * h * 4)
        val row = w * 4
        for (y in 0 until h) {
            val source = (h - 1 - y) * row
            buffer.position(source)
            buffer.get(flipped, y * row, row)
        }
        return flipped
    }
}
