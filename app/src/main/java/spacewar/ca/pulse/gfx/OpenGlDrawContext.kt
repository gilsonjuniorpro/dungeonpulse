/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.gfx

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import spacewar.ca.pulse.math.AffineMatrix
import spacewar.ca.pulse.math.RgbaColor

/**
 * OpenGL ES 1.x [DrawContext]. Projection is set by the surface; this class applies node transforms.
 *
 * [spacewar.ca.pulse.android.PulseView] creates one and assigns [gl] each frame. Games should
 * draw through [Pulse.render], not by touching this class directly.
 */
class OpenGlDrawContext : DrawContext {
    /** Current GL interface, set by the surface before each frame. */
    var gl: GL10? = null

    private val columnMajorMatrix = FloatArray(16)
    private val unitQuad = allocateNativeFloatBuffer(
        0f, 0f,
        1f, 0f,
        0f, 1f,
        1f, 1f,
    )
    private val unitLine = allocateNativeFloatBuffer(0f, 0f, 1f, 0f)
    private val unitCircle = buildUnitCircle(24)
    private val texCoords = allocateNativeFloatBuffer(0f, 0f, 1f, 0f, 0f, 1f, 1f, 1f)

    override fun clear(color: RgbaColor) {
        val graphics = gl ?: return
        graphics.glClearColor(color.red, color.green, color.blue, color.alpha)
        graphics.glClear(GL10.GL_COLOR_BUFFER_BIT)
    }

    override fun pushTransform() {
        gl?.glPushMatrix()
    }

    override fun popTransform() {
        gl?.glPopMatrix()
    }

    override fun applyTransform(matrix: AffineMatrix) {
        val graphics = gl ?: return
        writeColumnMajor4x4(matrix, columnMajorMatrix)
        graphics.glMultMatrixf(columnMajorMatrix, 0)
    }

    override fun setColor(color: RgbaColor) {
        gl?.glColor4f(color.red, color.green, color.blue, color.alpha)
    }

    override fun fillRectangle(x: Float, y: Float, width: Float, height: Float) {
        val graphics = gl ?: return
        graphics.glDisable(GL10.GL_TEXTURE_2D)
        graphics.glPushMatrix()
        graphics.glTranslatef(x, y, 0f)
        graphics.glScalef(width, height, 1f)
        graphics.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        unitQuad.position(0)
        graphics.glVertexPointer(2, GL10.GL_FLOAT, 0, unitQuad)
        graphics.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, 4)
        graphics.glPopMatrix()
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
        val graphics = gl ?: return
        if (!texture.isReady) return
        texCoords.put(0, u0)
        texCoords.put(1, v0)
        texCoords.put(2, u1)
        texCoords.put(3, v0)
        texCoords.put(4, u0)
        texCoords.put(5, v1)
        texCoords.put(6, u1)
        texCoords.put(7, v1)
        graphics.glEnable(GL10.GL_TEXTURE_2D)
        graphics.glTexEnvf(GL10.GL_TEXTURE_ENV, GL10.GL_TEXTURE_ENV_MODE, GL10.GL_MODULATE.toFloat())
        graphics.glBindTexture(GL10.GL_TEXTURE_2D, texture.name)
        graphics.glPushMatrix()
        graphics.glTranslatef(x, y, 0f)
        graphics.glScalef(width, height, 1f)
        graphics.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        graphics.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY)
        unitQuad.position(0)
        texCoords.position(0)
        graphics.glVertexPointer(2, GL10.GL_FLOAT, 0, unitQuad)
        graphics.glTexCoordPointer(2, GL10.GL_FLOAT, 0, texCoords)
        graphics.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, 4)
        graphics.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY)
        graphics.glDisable(GL10.GL_TEXTURE_2D)
        graphics.glPopMatrix()
    }

    override fun strokeLine(startX: Float, startY: Float, endX: Float, endY: Float, thickness: Float) {
        val graphics = gl ?: return
        graphics.glPushMatrix()
        graphics.glTranslatef(startX, startY, 0f)
        graphics.glScalef(endX - startX, endY - startY, 1f)
        graphics.glLineWidth(thickness)
        graphics.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        unitLine.position(0)
        graphics.glVertexPointer(2, GL10.GL_FLOAT, 0, unitLine)
        graphics.glDrawArrays(GL10.GL_LINES, 0, 2)
        graphics.glPopMatrix()
    }

    override fun fillCircle(centerX: Float, centerY: Float, radius: Float, segments: Int) {
        val graphics = gl ?: return
        graphics.glDisable(GL10.GL_TEXTURE_2D)
        graphics.glPushMatrix()
        graphics.glTranslatef(centerX, centerY, 0f)
        graphics.glScalef(radius, radius, 1f)
        graphics.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        unitCircle.position(0)
        graphics.glVertexPointer(2, GL10.GL_FLOAT, 0, unitCircle)
        graphics.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, CIRCLE_VERTEX_COUNT)
        graphics.glPopMatrix()
    }

    companion object {
        /**
         * Writes [source] as a column-major 4×4 matrix into [destination].
         *
         * @param source 2D affine transform
         * @param destination length-16 OpenGL matrix
         */
        fun writeColumnMajor4x4(source: AffineMatrix, destination: FloatArray) {
            destination[0] = source.xx
            destination[1] = source.xy
            destination[2] = 0f
            destination[3] = 0f
            destination[4] = source.yx
            destination[5] = source.yy
            destination[6] = 0f
            destination[7] = 0f
            destination[8] = 0f
            destination[9] = 0f
            destination[10] = 1f
            destination[11] = 0f
            destination[12] = source.translateX
            destination[13] = source.translateY
            destination[14] = 0f
            destination[15] = 1f
        }

        /** Center, rim, and closing vertex used by [fillCircle]. */
        private const val CIRCLE_VERTEX_COUNT = 26

        /**
         * Allocates a native-endian float buffer for vertex arrays.
         *
         * @param values interleaved floats
         */
        private fun allocateNativeFloatBuffer(vararg values: Float): FloatBuffer {
            val buffer = ByteBuffer.allocateDirect(values.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            buffer.put(values)
            buffer.position(0)
            return buffer
        }

        /**
         * Builds a unit circle triangle-fan: center at (0,0), then [segments] rim points,
         * then the first rim point again so the fan closes.
         *
         * @param segments rim vertex count
         */
        private fun buildUnitCircle(segments: Int): FloatBuffer {
            val values = FloatArray((segments + 2) * 2)
            values[0] = 0f
            values[1] = 0f
            for (index in 0..segments) {
                val angle = index * (Math.PI * 2.0 / segments)
                values[(index + 1) * 2] = cos(angle).toFloat()
                values[(index + 1) * 2 + 1] = sin(angle).toFloat()
            }
            return allocateNativeFloatBuffer(*values)
        }
    }
}
