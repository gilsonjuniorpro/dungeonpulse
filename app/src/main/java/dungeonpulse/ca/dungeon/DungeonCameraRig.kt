package dungeonpulse.ca.dungeon

import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.view.SmoothCamera
import dungeonpulse.ca.pulse.world.Node

/**
 * Smooth hero-following camera rig built directly on Pulse [SmoothCamera].
 */
class DungeonCameraRig(
    worldBounds: BoundingBox,
    viewportWidth: Float = DungeonPlayfield.WIDTH,
    viewportHeight: Float = DungeonPlayfield.HEIGHT,
    panSpeed: Float = 8f,
) : Updatable {
    /** Underlying Pulse [SmoothCamera] attached to `PulseSettings`. */
    val camera: SmoothCamera = SmoothCamera(
        x = worldBounds.left,
        y = worldBounds.top,
        width = viewportWidth,
        height = viewportHeight,
        worldBounds = worldBounds,
        panSpeed = panSpeed,
    )

    /** Sets the hero [Node] that the camera smoothly follows. */
    fun follow(target: Node?) {
        camera.followedNode = target
    }

    /** Updates world clamping bounds (e.g., when transitioning floors or locking into a boss room). */
    fun setWorldBounds(bounds: BoundingBox) {
        camera.worldBounds = bounds
        camera.setCenter(camera.centerX, camera.centerY)
    }

    /** Immediately centers the camera on ([worldX], [worldY]) within world bounds. */
    fun snapTo(worldX: Float, worldY: Float) {
        camera.targetX = worldX
        camera.targetY = worldY
        camera.setCenter(worldX, worldY)
    }

    override fun update(deltaSeconds: Float) {
        camera.update(deltaSeconds)
    }
}
