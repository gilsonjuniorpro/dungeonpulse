/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.Disposable

/**
 * Tracks every [GpuTexture] loaded into a [dungeonpulse.ca.pulse.Pulse] runtime.
 *
 * [upload] is called from [dungeonpulse.ca.pulse.android.PulseView] on the GL thread.
 * [forgetGpu] is called from `onSurfaceCreated` so names are rebuilt after a context loss.
 */
class TextureBank : Disposable {
    private val textures = ArrayList<GpuTexture>()

    /** How many textures are tracked. */
    val size: Int
        get() = synchronized(textures) { textures.size }

    /**
     * Registers [texture] for upload and disposal.
     *
     * @param texture GPU image
     * @return [texture]
     */
    fun track(texture: GpuTexture): GpuTexture {
        synchronized(textures) {
            textures += texture
        }
        return texture
    }

    /** Uploads any texture that does not yet have a GL name. */
    fun upload() {
        synchronized(textures) {
            for (texture in textures) {
                texture.upload()
            }
        }
    }

    /** Invalidates GL names after the EGL context is recreated. */
    fun forgetGpu() {
        synchronized(textures) {
            for (texture in textures) {
                texture.forgetGpu()
            }
        }
    }

    override fun dispose() {
        synchronized(textures) {
            for (texture in textures) {
                texture.dispose()
            }
            textures.clear()
        }
    }
}
