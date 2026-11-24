/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import android.opengl.GLES20
import java.nio.ByteBuffer
import dungeonpulse.ca.pulse.Disposable

/** Min/mag filter used when sampling a [GpuTexture]. */
enum class TextureFilter {
    /** Sharp pixels. */
    Nearest,

    /** Smooth interpolation. */
    Linear,
}

/** Edge behavior when UVs leave 0..1. */
enum class TextureWrap {
    /** Clamp to the edge texel. */
    Clamp,

    /** Repeat the image. */
    Repeat,
}

/**
 * RGBA or compressed pixels plus an OpenGL ES 2.0 texture name.
 *
 * Decode on the UI thread with [dungeonpulse.ca.pulse.android.AndroidTextures], then call [upload]
 * on the GL thread (PulseView does this each frame until [isReady]). [forgetGpu] drops the name
 * after a context loss so the next [upload] recreates it from [rgba].
 *
 * @param width uploaded width, power of two when padded
 * @param height uploaded height, power of two when padded
 * @param contentWidth original image width before padding
 * @param contentHeight original image height before padding
 * @param rgba tightly packed RGBA8888, or null after [dispose] or for compressed uploads
 * @param filter sampling filter
 * @param wrap S/T wrap
 */
class GpuTexture(
    val width: Int,
    val height: Int,
    val contentWidth: Int,
    val contentHeight: Int,
    rgba: ByteBuffer?,
    val filter: TextureFilter = TextureFilter.Linear,
    val wrap: TextureWrap = TextureWrap.Clamp,
) : Disposable {
    /** CPU copy kept so a lost EGL context can be rebuilt. */
    var rgba: ByteBuffer? = rgba
        private set

    /** Compressed ETC2/EAC payload, or null when using [rgba]. */
    var compressed: ByteArray? = null
        private set

    /** GLES compressed-internal-format constant, or 0 when uncompressed. */
    var compressedFormat: Int = 0
        private set

    /** GL texture name, or 0 before [upload]. */
    var name: Int = 0
        private set

    /** True after a successful [upload] in the current GL context. */
    val isReady: Boolean get() = name != 0

    /**
     * Marks this texture as ETC2 RGB8 instead of RGBA8888.
     *
     * @param payload compressed bytes
     * @param format GLES compressed format (for example `0x9274` ETC2_RGB8)
     */
    fun setCompressed(payload: ByteArray, format: Int) {
        compressed = payload
        compressedFormat = format
        rgba = null
    }

    /** Allocates a GL texture and uploads pixels when needed. */
    fun upload() {
        if (name != 0) return
        val names = IntArray(1)
        GLES20.glGenTextures(1, names, 0)
        name = names[0]
        if (name == 0) return
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, name)
        val minMag = if (filter == TextureFilter.Nearest) GLES20.GL_NEAREST else GLES20.GL_LINEAR
        val wrapMode = if (wrap == TextureWrap.Repeat) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, minMag)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, minMag)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrapMode)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrapMode)
        val compressedBytes = compressed
        if (compressedBytes != null && compressedFormat != 0) {
            val buffer = ByteBuffer.allocateDirect(compressedBytes.size).put(compressedBytes)
            buffer.position(0)
            GLES20.glCompressedTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0,
                compressedFormat,
                width,
                height,
                0,
                compressedBytes.size,
                buffer,
            )
            return
        }
        val pixels = rgba ?: return
        pixels.position(0)
        GLES20.glPixelStorei(GLES20.GL_UNPACK_ALIGNMENT, 1)
        GLES20.glTexImage2D(
            GLES20.GL_TEXTURE_2D,
            0,
            GLES20.GL_RGBA,
            width,
            height,
            0,
            GLES20.GL_RGBA,
            GLES20.GL_UNSIGNED_BYTE,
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
        compressed = null
    }
}
