/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.android

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import java.nio.ByteBuffer
import java.nio.ByteOrder
import spacewar.ca.pulse.gfx.GpuTexture
import spacewar.ca.pulse.gfx.TextureAtlas
import spacewar.ca.pulse.gfx.TextureBank
import spacewar.ca.pulse.gfx.TextureRegion
import spacewar.ca.pulse.math.MathUtils

/**
 * Loads PNG assets into [TextureAtlas] instances padded to a power of two.
 *
 * Decode on the UI thread in [spacewar.ca.pulse.android.PulseActivity.onAssets]. GL upload
 * happens later on the render thread via [TextureBank].
 *
 * Typical use:
 * ```
 * val textures = AndroidTextures(this, pulse.textures)
 * val (atlas, frames) = textures.sheet("gfx/falcon.png", columns = 4, rows = 2)
 * ```
 *
 * @param context Android context used to open assets
 * @param bank Pulse texture bank that will upload on the GL thread
 */
class AndroidTextures(
    context: Context,
    private val bank: TextureBank,
) {
    private val assets = context.applicationContext.assets

    /**
     * Loads a whole image as one atlas. The GPU texture is padded to a power of two;
     * [TextureAtlas.contentWidth] keeps the original size.
     *
     * @param assetPath path under `assets/`
     */
    fun image(assetPath: String): TextureAtlas {
        val decoded = assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream)
                ?: error("Could not decode $assetPath")
        }
        val contentWidth = decoded.width
        val contentHeight = decoded.height
        val potWidth = MathUtils.nextPowerOfTwo(contentWidth)
        val potHeight = MathUtils.nextPowerOfTwo(contentHeight)
        val source = if (potWidth == contentWidth && potHeight == contentHeight) {
            decoded
        } else {
            val padded = Bitmap.createBitmap(potWidth, potHeight, Bitmap.Config.ARGB_8888)
            Canvas(padded).drawBitmap(decoded, 0f, 0f, null)
            decoded.recycle()
            padded
        }
        val rgba = rgba8888(source)
        source.recycle()
        val gpu = bank.track(
            GpuTexture(
                width = potWidth,
                height = potHeight,
                contentWidth = contentWidth,
                contentHeight = contentHeight,
                rgba = rgba,
            ),
        )
        val atlas = TextureAtlas(
            width = potWidth,
            height = potHeight,
            key = assetPath,
            contentWidth = contentWidth,
            contentHeight = contentHeight,
        )
        atlas.gpu = gpu
        return atlas
    }

    /**
     * Loads [assetPath] and slices it into a [columns]×[rows] grid of equal tiles.
     *
     * @param assetPath path under `assets/`
     * @param columns tiles per row
     * @param rows tile rows
     */
    fun sheet(assetPath: String, columns: Int, rows: Int): Pair<TextureAtlas, List<TextureRegion>> {
        val atlas = image(assetPath)
        val tileWidth = atlas.contentWidth / columns.coerceAtLeast(1)
        val tileHeight = atlas.contentHeight / rows.coerceAtLeast(1)
        return atlas to atlas.tiles(tileWidth, tileHeight, columns, rows)
    }

    /**
     * The full original image as one region (ignores POT padding).
     *
     * @param atlas loaded atlas
     */
    fun full(atlas: TextureAtlas): TextureRegion =
        atlas.region(0, 0, atlas.contentWidth, atlas.contentHeight)

    /**
     * Packs [bitmap] into a native-order RGBA8888 buffer for `glTexImage2D`.
     *
     * @param bitmap source pixels
     */
    private fun rgba8888(bitmap: Bitmap): ByteBuffer {
        val width = bitmap.width
        val height = bitmap.height
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)
        val buffer = ByteBuffer.allocateDirect(width * height * 4).order(ByteOrder.nativeOrder())
        for (pixel in argb) {
            buffer.put(((pixel ushr 16) and 0xFF).toByte())
            buffer.put(((pixel ushr 8) and 0xFF).toByte())
            buffer.put((pixel and 0xFF).toByte())
            buffer.put(((pixel ushr 24) and 0xFF).toByte())
        }
        buffer.position(0)
        return buffer
    }
}
