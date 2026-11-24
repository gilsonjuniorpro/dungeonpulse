/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.view

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Vector2
import dungeonpulse.ca.pulse.world.Node
import dungeonpulse.ca.pulse.world.Overlay

/**
 * A window into the world: maps a visible rectangle onto a pixel rectangle on the surface.
 *
 * Put this in [PulseSettings.camera]. Follow a ship with [followedNode], zoom with [zoom], and
 * convert touches with [surfaceToWorld]. HUD lives on [overlay] and is drawn after the stage.
 *
 * Typical use:
 * ```
 * val camera = Camera(0f, 0f, 800f, 480f)
 * camera.followedNode = player
 * camera.overlay = Overlay()
 * ```
 *
 * @param x left of the visible world rectangle
 * @param y top of the visible world rectangle
 * @param width unzoomed visible width
 * @param height unzoomed visible height
 */
open class Camera(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
) : Updatable {
    private val unzoomedWidth = width
    private val unzoomedHeight = height
    private val followPoint = Vector2()

    /** Visible world rectangle after zoom. */
    protected val visibleBounds = BoundingBox(x, y, width, height)

    /**
     * Magnification. Values above 1 show a smaller slice of the world, centered on the current center.
     */
    var zoom: Float = 1f
        set(value) {
            field = value.coerceAtLeast(0.01f)
            applyZoom()
        }

    /** HUD stage drawn after the world, in camera world units. */
    var overlay: Overlay? = null

    /** When set, the camera center tracks this node's world position each update. */
    var followedNode: Node? = null

    /** Left of the letterboxed viewport on the surface, in pixels. */
    var surfaceX: Int = 0

    /** Top of the letterboxed viewport on the surface, in pixels. */
    var surfaceY: Int = 0

    /** Viewport width on the surface, in pixels. */
    var surfaceWidth: Int = 0

    /** Viewport height on the surface, in pixels. */
    var surfaceHeight: Int = 0

    /**
     * Visual-only world offset applied to the GL projection.
     *
     * [CameraShake] writes this. [surfaceToWorld] and [followedNode] keep using the unshaken
     * rectangle so HUD hits and follow-cams do not drift.
     */
    var shakeX: Float = 0f

    /** Visual-only world offset applied to the GL projection. See [shakeX]. */
    var shakeY: Float = 0f

    /** Left of the visible world rectangle. */
    val minX: Float get() = visibleBounds.left

    /** Right of the visible world rectangle. */
    val maxX: Float get() = visibleBounds.right

    /** Top of the visible world rectangle. */
    val minY: Float get() = visibleBounds.top

    /** Bottom of the visible world rectangle. */
    val maxY: Float get() = visibleBounds.bottom

    /** Visible world width (already divided by [zoom]). */
    val width: Float get() = visibleBounds.width

    /** Visible world height (already divided by [zoom]). */
    val height: Float get() = visibleBounds.height

    /** Horizontal center of the visible world rectangle. */
    val centerX: Float get() = visibleBounds.centerX

    /** Vertical center of the visible world rectangle. */
    val centerY: Float get() = visibleBounds.centerY

    /** Left of the shaken projection rectangle. */
    val renderMinX: Float get() = minX + shakeX

    /** Right of the shaken projection rectangle. */
    val renderMaxX: Float get() = maxX + shakeX

    /** Top of the shaken projection rectangle. */
    val renderMinY: Float get() = minY + shakeY

    /** Bottom of the shaken projection rectangle. */
    val renderMaxY: Float get() = maxY + shakeY

    /**
     * Moves the camera so its center sits at ([centerX], [centerY]).
     *
     * @param centerX world X
     * @param centerY world Y
     */
    fun setCenter(centerX: Float, centerY: Float) {
        visibleBounds.setCenter(centerX, centerY)
        onBoundsChanged()
    }

    /**
     * Replaces the visible world rectangle.
     *
     * @param x left
     * @param y top
     * @param width width
     * @param height height
     */
    fun setBounds(x: Float, y: Float, width: Float, height: Float) {
        visibleBounds.set(x, y, width, height)
        onBoundsChanged()
    }

    /**
     * Returns true when [node]'s origin lies inside the visible rectangle.
     *
     * @param node node to test
     */
    fun containsNode(node: Node): Boolean = visibleBounds.contains(node.worldPoint())

    /**
     * Converts a surface pixel to world coordinates.
     *
     * @param surfaceX pixel X on the GL surface
     * @param surfaceY pixel Y on the GL surface
     * @param out destination vector
     */
    fun surfaceToWorld(surfaceX: Float, surfaceY: Float, out: Vector2 = Vector2()): Vector2 {
        val widthPx = surfaceWidth.coerceAtLeast(1)
        val heightPx = surfaceHeight.coerceAtLeast(1)
        val normalizedX = (surfaceX - this.surfaceX) / widthPx
        val normalizedY = (surfaceY - this.surfaceY) / heightPx
        return out.set(minX + normalizedX * width, minY + normalizedY * height)
    }

    /**
     * Converts a world point to surface pixels.
     *
     * @param worldX world X
     * @param worldY world Y
     * @param out destination vector
     */
    fun worldToSurface(worldX: Float, worldY: Float, out: Vector2 = Vector2()): Vector2 {
        val widthPx = surfaceWidth.coerceAtLeast(1)
        val heightPx = surfaceHeight.coerceAtLeast(1)
        val normalizedX = (worldX - minX) / width
        val normalizedY = (worldY - minY) / height
        return out.set(this.surfaceX + normalizedX * widthPx, this.surfaceY + normalizedY * heightPx)
    }

    override fun update(deltaSeconds: Float) {
        val target = followedNode
        if (target != null) {
            target.worldPoint(out = followPoint)
            setCenter(followPoint.x, followPoint.y)
        }
        overlay?.update(deltaSeconds)
    }

    /** Called after the visible rectangle changes so subclasses can clamp or react. */
    protected open fun onBoundsChanged() {}

    /** Rebuilds visible size from [unzoomedWidth] / [zoom], keeping the current center. */
    private fun applyZoom() {
        val currentCenterX = centerX
        val currentCenterY = centerY
        visibleBounds.width = unzoomedWidth / zoom
        visibleBounds.height = unzoomedHeight / zoom
        visibleBounds.setCenter(currentCenterX, currentCenterY)
        onBoundsChanged()
    }
}

/**
 * Camera that cannot pan outside [worldBounds].
 *
 * Use this on a large map so the player never sees empty space past the level edges.
 * Zoom still works; if the view is larger than the world, the camera stays centered.
 *
 * Typical use:
 * ```
 * val camera = BoundCamera(0f, 0f, 800f, 480f, BoundingBox(0f, 0f, 2400f, 480f))
 * ```
 *
 * @param x initial left
 * @param y initial top
 * @param width unzoomed width
 * @param height unzoomed height
 * @param worldBounds rectangle the camera must stay inside
 */
open class BoundCamera(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    var worldBounds: BoundingBox,
) : Camera(x, y, width, height) {
    override fun onBoundsChanged() {
        if (visibleBounds.width > worldBounds.width) {
            visibleBounds.x = worldBounds.centerX - visibleBounds.width * 0.5f
        } else {
            if (visibleBounds.left < worldBounds.left) visibleBounds.x = worldBounds.left
            if (visibleBounds.right > worldBounds.right) visibleBounds.x = worldBounds.right - visibleBounds.width
        }
        if (visibleBounds.height > worldBounds.height) {
            visibleBounds.y = worldBounds.centerY - visibleBounds.height * 0.5f
        } else {
            if (visibleBounds.top < worldBounds.top) visibleBounds.y = worldBounds.top
            if (visibleBounds.bottom > worldBounds.bottom) {
                visibleBounds.y = worldBounds.bottom - visibleBounds.height
            }
        }
    }
}

/**
 * [BoundCamera] that eases toward a target center and zoom instead of snapping.
 *
 * Set [followedNode] or write [targetX]/[targetY]/[targetZoom] each frame. [panSpeed] and
 * [zoomSpeed] are catch-up rates (higher is snappier).
 *
 * Typical use:
 * ```
 * val camera = SmoothCamera(0f, 0f, 800f, 480f, worldBounds, panSpeed = 6f)
 * camera.followedNode = player
 * camera.targetZoom = 1.2f
 * ```
 *
 * @param panSpeed how quickly the center catches up (higher is snappier)
 * @param zoomSpeed how quickly zoom catches up
 */
class SmoothCamera(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    worldBounds: BoundingBox,
    var panSpeed: Float = 4f,
    var zoomSpeed: Float = 4f,
) : BoundCamera(x, y, width, height, worldBounds) {
    /** World X the camera is easing toward. */
    var targetX: Float = centerX

    /** World Y the camera is easing toward. */
    var targetY: Float = centerY

    /** Zoom the camera is easing toward. */
    var targetZoom: Float = zoom

    private val followPoint = Vector2()

    override fun update(deltaSeconds: Float) {
        val target = followedNode
        if (target != null) {
            target.worldPoint(out = followPoint)
            targetX = followPoint.x
            targetY = followPoint.y
        }
        val nextX = centerX + (targetX - centerX) * (panSpeed * deltaSeconds).coerceIn(0f, 1f)
        val nextY = centerY + (targetY - centerY) * (panSpeed * deltaSeconds).coerceIn(0f, 1f)
        setCenter(nextX, nextY)
        val nextZoom = zoom + (targetZoom - zoom) * (zoomSpeed * deltaSeconds).coerceIn(0f, 1f)
        if (nextZoom != zoom) zoom = nextZoom
        overlay?.update(deltaSeconds)
    }
}
