/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera

/**
 * OpenGL ES 2.0 [DrawContext] that transforms on the CPU and batches quads onto the GPU.
 *
 * [dungeonpulse.ca.pulse.android.PulseView] calls [beginFrame] / [endFrame] around [Pulse.render].
 * Games should draw through [Pulse.render], not by touching this class directly.
 */
class OpenGlDrawContext : DrawContext {
    private val transform = AffineMatrix()
    private val transformStack = ArrayDeque<AffineMatrix>()
    private val projection = FloatArray(16)
    private var color = RgbaColor.white()
    private var blend = BlendMode.Alpha
    private var boundTexture = 0
    private var program = 0
    private var whiteTexture = 0
    private var aPosition = 0
    private var aTexCoord = 0
    private var aColor = 0
    private var uProjection = 0
    private var uTexture = 0
    private val vertices = allocateNativeFloatBuffer(MAX_FLOATS)
    private var floatCount = 0
    private var quadCount = 0

    override fun beginFrame(camera: Camera) {
        ensureProgram()
        writeOrtho(camera.renderMinX, camera.renderMaxX, camera.renderMaxY, camera.renderMinY, projection)
        transform.identity()
        transformStack.clear()
        color = RgbaColor.white()
        blend = BlendMode.Alpha
        boundTexture = 0
        floatCount = 0
        quadCount = 0
        applyBlend(BlendMode.Alpha)
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uProjection, 1, false, projection, 0)
        GLES20.glUniform1i(uTexture, 0)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
    }

    override fun endFrame() {
        flush()
    }

    override fun setBlend(mode: BlendMode) {
        if (mode == blend) return
        flush()
        blend = mode
        applyBlend(mode)
    }

    override fun scissor(x: Int, y: Int, width: Int, height: Int) {
        flush()
        if (width <= 0 || height <= 0) {
            GLES20.glDisable(GLES20.GL_SCISSOR_TEST)
            return
        }
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST)
        GLES20.glScissor(x, y, width, height)
    }

    override fun clear(color: RgbaColor) {
        flush()
        GLES20.glClearColor(color.red, color.green, color.blue, color.alpha)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
    }

    override fun pushTransform() {
        transformStack.addLast(transform.copy())
    }

    override fun popTransform() {
        if (transformStack.isEmpty()) return
        transform.set(transformStack.removeLast())
    }

    override fun applyTransform(matrix: AffineMatrix) {
        transform.multiplyByLocal(matrix)
    }

    override fun setColor(color: RgbaColor) {
        this.color = color
    }

    override fun fillRectangle(x: Float, y: Float, width: Float, height: Float) {
        enqueueQuad(
            texture = whiteName(),
            x0 = x,
            y0 = y,
            x1 = x + width,
            y1 = y,
            x2 = x,
            y2 = y + height,
            x3 = x + width,
            y3 = y + height,
            u0 = 0f,
            v0 = 0f,
            u1 = 1f,
            v1 = 1f,
        )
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
        if (!texture.isReady) {
            fillRectangle(x, y, width, height)
            return
        }
        enqueueQuad(
            texture = texture.name,
            x0 = x,
            y0 = y,
            x1 = x + width,
            y1 = y,
            x2 = x,
            y2 = y + height,
            x3 = x + width,
            y3 = y + height,
            u0 = u0,
            v0 = v0,
            u1 = u1,
            v1 = v1,
        )
    }

    override fun strokeLine(startX: Float, startY: Float, endX: Float, endY: Float, thickness: Float) {
        val dx = endX - startX
        val dy = endY - startY
        val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (length <= 0.0001f) return
        val half = (thickness.coerceAtLeast(1f)) * 0.5f
        val nx = -dy / length * half
        val ny = dx / length * half
        enqueueQuad(
            texture = whiteName(),
            x0 = startX + nx,
            y0 = startY + ny,
            x1 = startX - nx,
            y1 = startY - ny,
            x2 = endX + nx,
            y2 = endY + ny,
            x3 = endX - nx,
            y3 = endY - ny,
            u0 = 0f,
            v0 = 0f,
            u1 = 1f,
            v1 = 1f,
        )
    }

    override fun fillCircle(centerX: Float, centerY: Float, radius: Float, segments: Int) {
        val count = segments.coerceIn(8, 64)
        var previousX = centerX + radius
        var previousY = centerY
        for (index in 1..count) {
            val angle = index * (Math.PI * 2.0 / count)
            val nextX = centerX + cos(angle).toFloat() * radius
            val nextY = centerY + sin(angle).toFloat() * radius
            enqueueTriangle(
                texture = whiteName(),
                x0 = centerX,
                y0 = centerY,
                x1 = previousX,
                y1 = previousY,
                x2 = nextX,
                y2 = nextY,
                u0 = 0.5f,
                v0 = 0.5f,
                u1 = 1f,
                v1 = 0.5f,
                u2 = 0.5f,
                v2 = 1f,
            )
            previousX = nextX
            previousY = nextY
        }
    }

    /**
     * Writes [source] as a column-major 4×4 matrix into [destination].
     *
     * @param source 2D affine transform
     * @param destination length-16 OpenGL matrix
     */
    fun writeProjection(source: AffineMatrix, destination: FloatArray) {
        writeColumnMajor4x4(source, destination)
    }

    private fun enqueueQuad(
        texture: Int,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x3: Float,
        y3: Float,
        u0: Float,
        v0: Float,
        u1: Float,
        v1: Float,
    ) {
        enqueueTriangle(texture, x0, y0, x1, y1, x2, y2, u0, v0, u1, v0, u0, v1)
        enqueueTriangle(texture, x1, y1, x3, y3, x2, y2, u1, v0, u1, v1, u0, v1)
        quadCount++
    }

    private fun enqueueTriangle(
        texture: Int,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        u0: Float,
        v0: Float,
        u1: Float,
        v1: Float,
        u2: Float,
        v2: Float,
    ) {
        if (texture != boundTexture && floatCount > 0) flush()
        if (floatCount + FLOATS_PER_TRIANGLE > MAX_FLOATS) flush()
        boundTexture = texture
        putVertex(x0, y0, u0, v0)
        putVertex(x1, y1, u1, v1)
        putVertex(x2, y2, u2, v2)
    }

    private fun putVertex(x: Float, y: Float, u: Float, v: Float) {
        val worldX = transform.xx * x + transform.yx * y + transform.translateX
        val worldY = transform.xy * x + transform.yy * y + transform.translateY
        vertices.put(floatCount++, worldX)
        vertices.put(floatCount++, worldY)
        vertices.put(floatCount++, u)
        vertices.put(floatCount++, v)
        vertices.put(floatCount++, color.red)
        vertices.put(floatCount++, color.green)
        vertices.put(floatCount++, color.blue)
        vertices.put(floatCount++, color.alpha)
    }

    private fun flush() {
        if (floatCount == 0 || program == 0) {
            floatCount = 0
            return
        }
        val vertexCount = floatCount / FLOATS_PER_VERTEX
        vertices.position(0)
        GLES20.glUseProgram(program)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, boundTexture)
        GLES20.glEnableVertexAttribArray(aPosition)
        GLES20.glEnableVertexAttribArray(aTexCoord)
        GLES20.glEnableVertexAttribArray(aColor)
        val stride = FLOATS_PER_VERTEX * 4
        val position = vertices.duplicate()
        position.position(0)
        GLES20.glVertexAttribPointer(aPosition, 2, GLES20.GL_FLOAT, false, stride, position)
        val texCoord = vertices.duplicate()
        texCoord.position(2)
        GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, stride, texCoord)
        val tint = vertices.duplicate()
        tint.position(4)
        GLES20.glVertexAttribPointer(aColor, 4, GLES20.GL_FLOAT, false, stride, tint)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(aPosition)
        GLES20.glDisableVertexAttribArray(aTexCoord)
        GLES20.glDisableVertexAttribArray(aColor)
        floatCount = 0
        vertices.position(0)
    }

    private fun whiteName(): Int {
        if (whiteTexture == 0) {
            val pixel = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
            pixel.put(0xFF.toByte()).put(0xFF.toByte()).put(0xFF.toByte()).put(0xFF.toByte())
            pixel.position(0)
            val names = IntArray(1)
            GLES20.glGenTextures(1, names, 0)
            whiteTexture = names[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, whiteTexture)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
            GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0,
                GLES20.GL_RGBA,
                1,
                1,
                0,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                pixel,
            )
        }
        return whiteTexture
    }

    private fun ensureProgram() {
        if (program != 0) return
        val vertex = compile(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fragment = compile(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertex)
        GLES20.glAttachShader(program, fragment)
        GLES20.glLinkProgram(program)
        aPosition = GLES20.glGetAttribLocation(program, "aPosition")
        aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
        aColor = GLES20.glGetAttribLocation(program, "aColor")
        uProjection = GLES20.glGetUniformLocation(program, "uProjection")
        uTexture = GLES20.glGetUniformLocation(program, "uTexture")
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun applyBlend(mode: BlendMode) {
        when (mode) {
            BlendMode.Off -> GLES20.glDisable(GLES20.GL_BLEND)
            BlendMode.Alpha -> {
                GLES20.glEnable(GLES20.GL_BLEND)
                GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            }
            BlendMode.Add -> {
                GLES20.glEnable(GLES20.GL_BLEND)
                GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
            }
            BlendMode.Multiply -> {
                GLES20.glEnable(GLES20.GL_BLEND)
                GLES20.glBlendFunc(GLES20.GL_DST_COLOR, GLES20.GL_ZERO)
            }
        }
    }

    companion object {
        private const val FLOATS_PER_VERTEX = 8
        private const val FLOATS_PER_TRIANGLE = FLOATS_PER_VERTEX * 3
        private const val MAX_QUADS = 2048
        private const val MAX_FLOATS = MAX_QUADS * 6 * FLOATS_PER_VERTEX

        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            attribute vec2 aTexCoord;
            attribute vec4 aColor;
            uniform mat4 uProjection;
            varying vec2 vTexCoord;
            varying vec4 vColor;
            void main() {
                gl_Position = uProjection * vec4(aPosition, 0.0, 1.0);
                vTexCoord = aTexCoord;
                vColor = aColor;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            varying vec2 vTexCoord;
            varying vec4 vColor;
            uniform sampler2D uTexture;
            void main() {
                gl_FragColor = texture2D(uTexture, vTexCoord) * vColor;
            }
        """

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

        /**
         * Writes a 2D orthographic projection (Y can be inverted by swapping [bottom]/[top]).
         *
         * @param left world left
         * @param right world right
         * @param bottom world bottom of the GL frustum
         * @param top world top of the GL frustum
         * @param destination length-16 column-major matrix
         */
        fun writeOrtho(left: Float, right: Float, bottom: Float, top: Float, destination: FloatArray) {
            val rl = right - left
            val tb = top - bottom
            destination[0] = 2f / rl
            destination[1] = 0f
            destination[2] = 0f
            destination[3] = 0f
            destination[4] = 0f
            destination[5] = 2f / tb
            destination[6] = 0f
            destination[7] = 0f
            destination[8] = 0f
            destination[9] = 0f
            destination[10] = -1f
            destination[11] = 0f
            destination[12] = -(right + left) / rl
            destination[13] = -(top + bottom) / tb
            destination[14] = 0f
            destination[15] = 1f
        }

        /**
         * Allocates a native-endian float buffer.
         *
         * @param size float count
         */
        private fun allocateNativeFloatBuffer(size: Int): FloatBuffer {
            val buffer = ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            buffer.position(0)
            return buffer
        }
    }
}
