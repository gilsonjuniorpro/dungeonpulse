/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.gfx

import java.nio.ByteBuffer
import javax.microedition.khronos.opengles.GL10
import spacewar.ca.pulse.Disposable

/**
 * RGBA pixels plus an OpenGL ES 1.x texture name.
 *
 * Decode on the UI thread with [spacewar.ca.pulse.android.AndroidTextures], then call [upload]
 * on the GL thread (PulseView does this each frame until [isReady]). [forgetGpu] drops the name
 * after a context loss so the next [upload] recreates it from [rgba].
 *
 * Typical use:
 * ```
 * val gpu = GpuTexture(64, 64, 64, 64, rgbaBytes)
 * pulse.textures.track(gpu)
 * atlas.gpu = gpu
 * ```
 *
 * @param width uploaded width, power of two
 * @param height uploaded height, power of two
 * @param contentWidth original image width before padding
 * @param contentHeight original image height before padding
 * @param rgba tightly packed RGBA8888, or null after [dispose]
 */
class GpuTexture(
    val width: Int,
    val height: Int,
    val contentWidth: Int,
    val contentHeight: Int,
    rgba: ByteBuffer?,
) : Disposable {
    /** CPU copy kept so a lost EGL context can be rebuilt. */
    var rgba: ByteBuffer? = rgba
        private set

    /** GL texture name, or 0 before [upload]. */
    var name: Int = 0
        private set

    /** True after a successful [upload] in the current GL context. */
    val isReady: Boolean get() = name != 0

    /**
     * Allocates a GL texture and uploads [rgba] when needed.
     *
     * @param gl current GL interface
     */
    fun upload(gl: GL10) {
        if (name != 0) return
        val pixels = rgba ?: return
        val names = IntArray(1)
        gl.glGenTextures(1, names, 0)
        name = names[0]
        gl.glBindTexture(GL10.GL_TEXTURE_2D, name)
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MIN_FILTER, GL10.GL_LINEAR.toFloat())
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MAG_FILTER, GL10.GL_LINEAR.toFloat())
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_S, CLAMP_TO_EDGE)
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_T, CLAMP_TO_EDGE)
        pixels.position(0)
        gl.glPixelStorei(GL10.GL_UNPACK_ALIGNMENT, 1)
        gl.glTexImage2D(
            GL10.GL_TEXTURE_2D,
            0,
            GL10.GL_RGBA,
            width,
            height,
            0,
            GL10.GL_RGBA,
            GL10.GL_UNSIGNED_BYTE,
            pixels,
        )
    }

    /** Drops the GL name after a surface recreate. Pixels stay in [rgba]. */
    fun forgetGpu() {
        name = 0
    }

    override fun dispose() {
        name = 0
        rgba = null
    }

    companion object {
        /** OpenGL `GL_CLAMP_TO_EDGE` (0x812F), valid on ES 1.x. */
        const val CLAMP_TO_EDGE = 33071f
    }
}
