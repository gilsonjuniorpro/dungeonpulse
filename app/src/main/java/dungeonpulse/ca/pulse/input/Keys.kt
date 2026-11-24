/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.input

/**
 * Named key codes used by [InputProcessor].
 *
 * Values match Android `KeyEvent` constants so [dungeonpulse.ca.pulse.android.PulseView] can forward
 * hardware keys without a translation table. Compare against [Keys.A], [Keys.SPACE], [Keys.BUTTON_A], …
 *
 * Typical use:
 * ```
 * if (keyCode == Keys.BACK) { pause(); return true }
 * ```
 */
object Keys {
    /** Unknown or unsupported key. */
    const val UNKNOWN = 0

    /** Soft left key. */
    const val SOFT_LEFT = 1

    /** Soft right key. */
    const val SOFT_RIGHT = 2

    /** Home. */
    const val HOME = 3

    /** Back. */
    const val BACK = 4

    /** D-pad up. */
    const val DPAD_UP = 19

    /** D-pad down. */
    const val DPAD_DOWN = 20

    /** D-pad left. */
    const val DPAD_LEFT = 21

    /** D-pad right. */
    const val DPAD_RIGHT = 22

    /** D-pad center / select. */
    const val DPAD_CENTER = 23

    /** Volume up. */
    const val VOLUME_UP = 24

    /** Volume down. */
    const val VOLUME_DOWN = 25

    /** Power. */
    const val POWER = 26

    /** Camera shutter. */
    const val CAMERA = 27

    /** Clear. */
    const val CLEAR = 28

    /** Letter A. */
    const val A = 29

    /** Letter B. */
    const val B = 30

    /** Letter C. */
    const val C = 31

    /** Letter D. */
    const val D = 32

    /** Letter E. */
    const val E = 33

    /** Letter F. */
    const val F = 34

    /** Letter G. */
    const val G = 35

    /** Letter H. */
    const val H = 36

    /** Letter I. */
    const val I = 37

    /** Letter J. */
    const val J = 38

    /** Letter K. */
    const val K = 39

    /** Letter L. */
    const val L = 40

    /** Letter M. */
    const val M = 41

    /** Letter N. */
    const val N = 42

    /** Letter O. */
    const val O = 43

    /** Letter P. */
    const val P = 44

    /** Letter Q. */
    const val Q = 45

    /** Letter R. */
    const val R = 46

    /** Letter S. */
    const val S = 47

    /** Letter T. */
    const val T = 48

    /** Letter U. */
    const val U = 49

    /** Letter V. */
    const val V = 50

    /** Letter W. */
    const val W = 51

    /** Letter X. */
    const val X = 52

    /** Letter Y. */
    const val Y = 53

    /** Letter Z. */
    const val Z = 54

    /** Digit 0. */
    const val NUM_0 = 7

    /** Digit 1. */
    const val NUM_1 = 8

    /** Digit 2. */
    const val NUM_2 = 9

    /** Digit 3. */
    const val NUM_3 = 10

    /** Digit 4. */
    const val NUM_4 = 11

    /** Digit 5. */
    const val NUM_5 = 12

    /** Digit 6. */
    const val NUM_6 = 13

    /** Digit 7. */
    const val NUM_7 = 14

    /** Digit 8. */
    const val NUM_8 = 15

    /** Digit 9. */
    const val NUM_9 = 16

    /** Enter / keyboard OK. */
    const val ENTER = 66

    /** Space. */
    const val SPACE = 62

    /** Shift left. */
    const val SHIFT_LEFT = 59

    /** Shift right. */
    const val SHIFT_RIGHT = 60

    /** Tab. */
    const val TAB = 61

    /** Escape. */
    const val ESCAPE = 111

    /** Delete / backspace. */
    const val DEL = 67

    /** Forward delete. */
    const val FORWARD_DEL = 112

    /** Menu. */
    const val MENU = 82

    /** Search. */
    const val SEARCH = 84

    /** Media play/pause. */
    const val MEDIA_PLAY_PAUSE = 85

    /** Gamepad A (Android BUTTON_A). */
    const val BUTTON_A = 96

    /** Gamepad B. */
    const val BUTTON_B = 97

    /** Gamepad X. */
    const val BUTTON_X = 99

    /** Gamepad Y. */
    const val BUTTON_Y = 100

    /** Gamepad start. */
    const val BUTTON_START = 108

    /** Gamepad select. */
    const val BUTTON_SELECT = 109

    /** Left trigger. */
    const val BUTTON_L1 = 102

    /** Right trigger. */
    const val BUTTON_R1 = 103

    /**
     * Returns a short name for [keyCode], used in debug overlays.
     *
     * @param keyCode Android / Pulse key code
     */
    fun name(keyCode: Int): String = when (keyCode) {
        BACK -> "BACK"
        DPAD_UP -> "UP"
        DPAD_DOWN -> "DOWN"
        DPAD_LEFT -> "LEFT"
        DPAD_RIGHT -> "RIGHT"
        DPAD_CENTER -> "CENTER"
        ENTER -> "ENTER"
        SPACE -> "SPACE"
        ESCAPE -> "ESCAPE"
        BUTTON_A -> "A"
        BUTTON_B -> "B"
        BUTTON_X -> "X"
        BUTTON_Y -> "Y"
        in A..Z -> ('A' + (keyCode - A)).toString()
        in NUM_0..NUM_9 -> ('0' + (keyCode - NUM_0)).toString()
        else -> "KEY_$keyCode"
    }
}

/**
 * One keyboard event.
 *
 * Optional helper if you queue keys yourself. [Pulse.handleKey] already talks to [InputProcessor]
 * without allocating this type.
 *
 * @property keyCode [Keys] constant
 * @property isDown true on press, false on release
 * @property character typed character, or `0` when none
 */
data class KeyStroke(
    val keyCode: Int,
    val isDown: Boolean,
    val character: Char = 0.toChar(),
)
