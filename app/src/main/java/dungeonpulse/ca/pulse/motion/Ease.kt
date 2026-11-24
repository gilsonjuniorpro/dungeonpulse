/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.motion

import kotlin.math.pow

/**
 * Easing curve that maps a linear 0..1 fraction to a possibly non-linear 0..1 value.
 *
 * Pass a built-in (`Ease.QuadOut`, `Ease.BounceOut`, …) into any [SpanMotion]. Write a lambda
 * for a custom curve: `Ease { t -> t * t }`.
 *
 * Typical use:
 * ```
 * node.startMotion(MoveTo(0.5f, 0f, 0f, 100f, 0f, Ease.QuadOut))
 * ```
 */
fun interface Ease {
    /**
     * Evaluates the curve at [fraction].
     *
     * @param fraction progress from 0 (start) to 1 (end)
     * @return eased progress, typically also 0..1
     */
    fun interpolate(fraction: Float): Float

    companion object {
        /** Constant speed. */
        val Linear = Ease { fraction -> fraction.coerceIn(0f, 1f) }

        /** Starts slow and accelerates. */
        val QuadIn = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            t * t
        }

        /** Starts fast and decelerates. */
        val QuadOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            1f - (1f - t) * (1f - t)
        }

        /** Accelerates then decelerates. */
        val QuadInOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            if (t < 0.5f) 2f * t * t else 1f - (-2f * t + 2f).let { it * it } / 2f
        }

        /** Cubic ease-in. */
        val CubicIn = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            t * t * t
        }

        /** Cubic ease-out. */
        val CubicOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            val shifted = t - 1f
            1f + shifted * shifted * shifted
        }

        /** Cubic ease-in-out. */
        val CubicInOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).let { it * it * it } / 2f
        }

        /** Sinusoidal ease-in. */
        val SineIn = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            1f - kotlin.math.cos((t * Math.PI / 2.0)).toFloat()
        }

        /** Sinusoidal ease-out. */
        val SineOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            kotlin.math.sin((t * Math.PI / 2.0)).toFloat()
        }

        /** Exponential ease-out. */
        val ExpoOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            if (t >= 1f) 1f else 1f - kotlin.math.exp((-10f * t).toDouble()).toFloat()
        }

        /** Overshoots slightly then settles. */
        val BackOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            val overshoot = 1.70158f
            val shifted = t - 1f
            1f + (overshoot + 1f) * shifted * shifted * shifted + overshoot * shifted * shifted
        }

        /** Overshoots then settles; alias of [BackOut] using the classic swing name. */
        val Swing = BackOut

        /** Drops past the end and bounces to rest. */
        val BounceOut = Ease { fraction ->
            bounceOut(fraction.coerceIn(0f, 1f))
        }

        /** Bounces into the start, then reaches the end. */
        val BounceIn = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            1f - bounceOut(1f - t)
        }

        /** Oscillates with decaying amplitude into the end. */
        val ElasticOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            if (t == 0f || t == 1f) t
            else {
                val p = 0.3f
                2.0.pow((-10f * t).toDouble()).toFloat() *
                    kotlin.math.sin(((t - p / 4f) * (2.0 * Math.PI) / p)).toFloat() + 1f
            }
        }

        /** Elastic ease-in. */
        val ElasticIn = Ease { fraction ->
            1f - ElasticOut.interpolate(1f - fraction.coerceIn(0f, 1f))
        }

        /** Circular ease-in. */
        val CircIn = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            1f - kotlin.math.sqrt((1f - t * t).toDouble()).toFloat()
        }

        /** Circular ease-out. */
        val CircOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            kotlin.math.sqrt((1f - (t - 1f) * (t - 1f)).toDouble()).toFloat()
        }

        /** Circular ease-in-out. */
        val CircInOut = Ease { fraction ->
            val t = fraction.coerceIn(0f, 1f)
            if (t < 0.5f) CircIn.interpolate(t * 2f) / 2f else 0.5f + CircOut.interpolate(t * 2f - 1f) / 2f
        }

        /**
         * Piecewise bounce curve used by [BounceOut] and [BounceIn].
         *
         * @param t progress from 0 to 1
         */
        private fun bounceOut(t: Float): Float {
            val n1 = 7.5625f
            val d1 = 2.75f
            return when {
                t < 1f / d1 -> n1 * t * t
                t < 2f / d1 -> {
                    val shifted = t - 1.5f / d1
                    n1 * shifted * shifted + 0.75f
                }
                t < 2.5f / d1 -> {
                    val shifted = t - 2.25f / d1
                    n1 * shifted * shifted + 0.9375f
                }
                else -> {
                    val shifted = t - 2.625f / d1
                    n1 * shifted * shifted + 0.984375f
                }
            }
        }
    }
}
