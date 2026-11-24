/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

/**
 * Red, green, blue, and alpha color in the 0..1 range.
 *
 * Used for node tinting, backgrounds, and brush drawing. Mutate in place with [set] or [mix].
 *
 * Typical use:
 * ```
 * node.color.set(1f, 0.2f, 0.2f, alpha = 0.8f)
 * val gray = RgbaColor.black().mix(RgbaColor.white(), 0.5f)
 * ```
 */
class RgbaColor(
    /** Red channel, 0 is none and 1 is full. */
    var red: Float = 1f,
    /** Green channel, 0 is none and 1 is full. */
    var green: Float = 1f,
    /** Blue channel, 0 is none and 1 is full. */
    var blue: Float = 1f,
    /** Opacity, 0 is invisible and 1 is opaque. */
    var alpha: Float = 1f,
) {
    /**
     * Overwrites every channel.
     *
     * @param red red channel
     * @param green green channel
     * @param blue blue channel
     * @param alpha opacity; defaults to the current alpha
     */
    fun set(red: Float, green: Float, blue: Float, alpha: Float = this.alpha): RgbaColor {
        this.red = red
        this.green = green
        this.blue = blue
        this.alpha = alpha
        return this
    }

    /**
     * Copies every channel from [other].
     *
     * @param other source color
     */
    fun set(other: RgbaColor): RgbaColor = set(other.red, other.green, other.blue, other.alpha)

    /**
     * Linearly blends this color toward [other] by [fraction] into [out].
     *
     * @param other target color
     * @param fraction blend factor, clamped to 0..1
     * @param out destination color
     */
    fun mix(other: RgbaColor, fraction: Float, out: RgbaColor = RgbaColor()): RgbaColor {
        val t = fraction.coerceIn(0f, 1f)
        return out.set(
            red + (other.red - red) * t,
            green + (other.green - green) * t,
            blue + (other.blue - blue) * t,
            alpha + (other.alpha - alpha) * t,
        )
    }

    /** Returns a new color with the same channels. */
    fun copy(): RgbaColor = RgbaColor(red, green, blue, alpha)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RgbaColor) return false
        return red == other.red && green == other.green && blue == other.blue && alpha == other.alpha
    }

    override fun hashCode(): Int {
        var result = red.hashCode()
        result = 31 * result + green.hashCode()
        result = 31 * result + blue.hashCode()
        result = 31 * result + alpha.hashCode()
        return result
    }

    companion object {
        /** Opaque white. */
        fun white(): RgbaColor = RgbaColor(1f, 1f, 1f, 1f)

        /** Opaque black. */
        fun black(): RgbaColor = RgbaColor(0f, 0f, 0f, 1f)

        /** Fully transparent black. */
        fun transparent(): RgbaColor = RgbaColor(0f, 0f, 0f, 0f)

        /**
         * Opaque color from RGB channels.
         *
         * @param red red channel
         * @param green green channel
         * @param blue blue channel
         */
        fun rgb(red: Float, green: Float, blue: Float): RgbaColor = RgbaColor(red, green, blue, 1f)
    }
}
