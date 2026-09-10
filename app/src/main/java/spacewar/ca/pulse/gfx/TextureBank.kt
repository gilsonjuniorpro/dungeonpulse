/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.gfx

import javax.microedition.khronos.opengles.GL10
import spacewar.ca.pulse.Disposable

/**
 * Tracks every [GpuTexture] loaded into a [spacewar.ca.pulse.Pulse] runtime.
 *
 * [upload] is called from [spacewar.ca.pulse.android.PulseView] on the GL thread.
 * [forgetGpu] is called from `onSurfaceCreated` so names are rebuilt after a context loss.
 *
 * Typical use:
 * ```
 * pulse.textures.track(gpu)
 * atlas.gpu = gpu
 * ```
 */
class TextureBank : Disposable {
    private val textures = ArrayList<GpuTexture>()

    /** How many textures are tracked. */
    val size: Int get() = textures.size

    /**
     * Registers [texture] for upload and disposal.
     *
     * @param texture GPU image
     * @return [texture]
     */
    fun track(texture: GpuTexture): GpuTexture {
        textures += texture
        return texture
    }

    /**
     * Uploads any texture that does not yet have a GL name.
     *
     * @param gl current GL interface
     */
    fun upload(gl: GL10) {
        for (texture in textures) {
            texture.upload(gl)
        }
    }

    /** Invalidates GL names after the EGL context is recreated. */
    fun forgetGpu() {
        for (texture in textures) {
            texture.forgetGpu()
        }
    }

    override fun dispose() {
        for (texture in textures) {
            texture.dispose()
        }
        textures.clear()
    }
}
