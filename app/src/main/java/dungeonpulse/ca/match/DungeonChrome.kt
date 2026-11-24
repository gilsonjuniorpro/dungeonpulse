package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.collide.Collision
import dungeonpulse.ca.pulse.input.Joystick
import dungeonpulse.ca.pulse.input.TouchButton
import dungeonpulse.ca.pulse.math.BoundingBox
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
 * Placing all hotspots inside [DungeonPlayfield.hudSafeBounds] ensures letterbox bars and screen
 * cutouts never clip controls.
 */
class DungeonChrome(
    val overlay: Overlay,
    private val listener: DungeonChromeListener = object : DungeonChromeListener {},
) {
    private val safe = DungeonPlayfield.hudSafeBounds()

    val stickRadius: Float = 62f
    val stickCenterX: Float = safe.left + stickRadius + 16f
    val stickCenterY: Float = safe.bottom - stickRadius - 12f

    val attackBox: BoundingBox = BoundingBox(safe.right - 92f, safe.bottom - 92f, 84f, 84f)
    val dashBox: BoundingBox = BoundingBox(safe.right - 188f, safe.bottom - 76f, 72f, 72f)
    val specialBox: BoundingBox = BoundingBox(safe.right - 98f, safe.bottom - 188f, 72f, 72f)
    val pauseBox: BoundingBox = BoundingBox(safe.right - 56f, safe.top + 4f, 48f, 48f)

    val joystick: Joystick = Joystick(
        centerX = stickCenterX,
        centerY = stickCenterY,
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

    /** Returns true when no two action button rectangles overlap. */
    fun hasNonOverlappingButtons(): Boolean {
        val boxes = listOf(attackBox, dashBox, specialBox, pauseBox)
        for (i in boxes.indices) {
            for (j in i + 1 until boxes.size) {
                if (Collision.overlaps(boxes[i], boxes[j])) return false
            }
        }
        return true
    }
}
