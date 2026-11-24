package dungeonpulse.ca.match

import dungeonpulse.ca.pulse.input.InputAdapter
import dungeonpulse.ca.pulse.input.Keys

/**
 * Hardware keyboard and gamepad bridge registered on `Pulse.input`.
 */
class DungeonKeyInput(
    private val listener: DungeonChromeListener,
) : InputAdapter() {
    private val heldDirections = HashSet<Int>()

    /** Current horizontal movement axis (`-1f`, `0f`, `1f`). */
    val axisX: Float
        get() {
            val left = Keys.A in heldDirections || Keys.DPAD_LEFT in heldDirections
            val right = Keys.D in heldDirections || Keys.DPAD_RIGHT in heldDirections
            return (if (right) 1f else 0f) - (if (left) 1f else 0f)
        }

    /** Current vertical movement axis (`-1f`, `0f`, `1f`). */
    val axisY: Float
        get() {
            val up = Keys.W in heldDirections || Keys.DPAD_UP in heldDirections
            val down = Keys.S in heldDirections || Keys.DPAD_DOWN in heldDirections
            return (if (down) 1f else 0f) - (if (up) 1f else 0f)
        }

    override fun keyDown(keyCode: Int): Boolean {
        return when (keyCode) {
            Keys.W, Keys.A, Keys.S, Keys.D,
            Keys.DPAD_UP, Keys.DPAD_DOWN, Keys.DPAD_LEFT, Keys.DPAD_RIGHT -> {
                heldDirections += keyCode
                emitMove()
                true
            }
            Keys.SPACE, Keys.J, Keys.BUTTON_A -> {
                listener.onAttackDown()
                true
            }
            Keys.SHIFT_LEFT, Keys.K, Keys.BUTTON_B -> {
                listener.onDashPress()
                true
            }
            Keys.E, Keys.L, Keys.BUTTON_X -> {
                listener.onSpecialPress()
                true
            }
            Keys.ESCAPE, Keys.P, Keys.BUTTON_START -> {
                listener.onPausePress()
                true
            }
            else -> false
        }
    }

    override fun keyUp(keyCode: Int): Boolean {
        return when (keyCode) {
            Keys.W, Keys.A, Keys.S, Keys.D,
            Keys.DPAD_UP, Keys.DPAD_DOWN, Keys.DPAD_LEFT, Keys.DPAD_RIGHT -> {
                heldDirections -= keyCode
                emitMove()
                true
            }
            Keys.SPACE, Keys.J, Keys.BUTTON_A -> {
                listener.onAttackUp()
                true
            }
            else -> false
        }
    }

    private fun emitMove() {
        val ax = axisX
        val ay = axisY
        if (ax == 0f && ay == 0f) {
            listener.onMoveRelease()
        } else {
            listener.onMoveStick(ax, ay)
        }
    }
}
