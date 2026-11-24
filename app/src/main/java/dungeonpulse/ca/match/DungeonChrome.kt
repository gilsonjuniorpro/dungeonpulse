package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.collide.Collision
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.input.TouchButton
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Overlay

/** Callback sink for on-screen dungeon HUD controls. */
interface DungeonChromeListener {
    fun onMoveStick(axisX: Float, axisY: Float) = Unit
    fun onMoveRelease() = Unit
    fun onAttackDown() = Unit
    fun onAttackUp() = Unit
    fun onDashPress() = Unit
    fun onSpecialPress() = Unit
    fun onPausePress() = Unit
}

/**
 * Builds and mounts touch controls on Pulse [Overlay] in virtual camera world units.
 *
 * Because Pulse renders [Camera.overlay] with the active follow-camera projection, call
 * [syncToCamera] whenever the camera pans so both visual nodes (via `overlay.setPosition`) and
 * world-space touch hotspots stay pinned to the visible viewport.
 */
class DungeonChrome(
    val overlay: Overlay,
    private val listener: DungeonChromeListener = object : DungeonChromeListener {},
) {
    private val safe = DungeonPlayfield.hudSafeBounds()

    val stickRadius: Float = 58f
    val localStickX: Float = safe.left + stickRadius + 24f
    val localStickY: Float = safe.bottom - stickRadius - 24f

    val localAttackBox: BoundingBox = BoundingBox(safe.right - 96f, safe.bottom - 104f, 84f, 84f)
    val localDashBox: BoundingBox = BoundingBox(safe.right - 196f, safe.bottom - 88f, 72f, 72f)
    val localSpecialBox: BoundingBox = BoundingBox(safe.right - 102f, safe.bottom - 202f, 72f, 72f)
    val localPauseBox: BoundingBox = BoundingBox(safe.right - 56f, safe.top + 4f, 48f, 48f)

    /** World-space stick origin (updated by [syncToCamera]). */
    val stickCenterX: Float get() = joystick.centerX
    val stickCenterY: Float get() = joystick.centerY

    /** Live world-space button boxes (updated by [syncToCamera]). */
    val attackBox: BoundingBox = BoundingBox(localAttackBox.x, localAttackBox.y, localAttackBox.width, localAttackBox.height)
    val dashBox: BoundingBox = BoundingBox(localDashBox.x, localDashBox.y, localDashBox.width, localDashBox.height)
    val specialBox: BoundingBox = BoundingBox(localSpecialBox.x, localSpecialBox.y, localSpecialBox.width, localSpecialBox.height)
    val pauseBox: BoundingBox = BoundingBox(localPauseBox.x, localPauseBox.y, localPauseBox.width, localPauseBox.height)

    val joystick: Joystick = Joystick(
        centerX = localStickX,
        centerY = localStickY,
        radius = stickRadius,
        onMove = { ax, ay -> listener.onMoveStick(ax, ay) },
        onRelease = { listener.onMoveRelease() },
    )

    val attackButton: TouchButton = TouchButton(
        box = attackBox,
        onPress = { listener.onAttackDown() },
        onRelease = { listener.onAttackUp() },
    )

    val dashButton: TouchButton = TouchButton(
        box = dashBox,
        onPress = { listener.onDashPress() },
    )

    val specialButton: TouchButton = TouchButton(
        box = specialBox,
        onPress = { listener.onSpecialPress() },
    )

    val pauseButton: TouchButton = TouchButton(
        box = pauseBox,
        onPress = { listener.onPausePress() },
    )

    init {
        overlay.addHotspot(joystick)
        overlay.addHotspot(attackButton)
        overlay.addHotspot(dashButton)
        overlay.addHotspot(specialButton)
        overlay.addHotspot(pauseButton)
    }

    /**
     * Pins the [overlay] origin and every touch hotspot to [camera]'s current visible rectangle.
     */
    fun syncToCamera(camera: Camera) {
        val ox = camera.minX
        val oy = camera.minY
        overlay.setPosition(ox, oy)
        joystick.centerX = ox + localStickX
        joystick.centerY = oy + localStickY
        attackBox.set(ox + localAttackBox.x, oy + localAttackBox.y, localAttackBox.width, localAttackBox.height)
        dashBox.set(ox + localDashBox.x, oy + localDashBox.y, localDashBox.width, localDashBox.height)
        specialBox.set(ox + localSpecialBox.x, oy + localSpecialBox.y, localSpecialBox.width, localSpecialBox.height)
        pauseBox.set(ox + localPauseBox.x, oy + localPauseBox.y, localPauseBox.width, localPauseBox.height)
    }

    /** Returns true when no two action button rectangles overlap. */
    fun hasNonOverlappingButtons(): Boolean {
        val boxes = listOf(localAttackBox, localDashBox, localSpecialBox, localPauseBox)
        for (i in boxes.indices) {
            for (j in i + 1 until boxes.size) {
                if (Collision.overlaps(boxes[i], boxes[j])) return false
            }
        }
        return true
    }
}
