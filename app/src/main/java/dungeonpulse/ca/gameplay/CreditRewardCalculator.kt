package dungeonpulse.ca.gameplay

import dungeonpulse.ca.model.LevelSpec
import kotlin.math.roundToInt

/** Pure credit reward calculator for victory/defeat runs. */
object CreditRewardCalculator {
    fun calculate(
        spec: LevelSpec,
        victory: Boolean,
        stars: Int,
        lootCreditsPickedUp: Int,
        isFirstClear: Boolean,
        difficultyCreditMultiplier: Float = 1.0f,
    ): Int {
        val base = if (victory) {
            spec.baseCreditReward + stars * 25 + (if (isFirstClear) 60 else 0)
        } else {
            (spec.baseCreditReward * 0.25f).roundToInt()
        }
        return ((base + lootCreditsPickedUp) * difficultyCreditMultiplier.coerceAtLeast(0.5f)).roundToInt()
    }
}
