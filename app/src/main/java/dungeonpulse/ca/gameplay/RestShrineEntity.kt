package dungeonpulse.ca.gameplay

import kotlin.math.hypot

/** Single-use healing shrine placed in [dungeonpulse.ca.model.RoomKind.Rest] sanctuaries. */
class RestShrineEntity(
    val x: Float,
    val y: Float,
    private val healFraction: Float = 0.45f,
) {
    var isUsed: Boolean = false
        private set

    fun isInReach(heroX: Float, heroY: Float, radius: Float = 52f): Boolean =
        hypot((heroX - x).toDouble(), (heroY - y).toDouble()) <= radius

    /** Activates the shrine once, returning total HP + shield restored. */
    fun activate(hero: HeroState): Int {
        if (isUsed || !hero.isAlive) return 0
        isUsed = true
        val hpRestored = hero.vitals.heal((hero.vitals.maxHp * healFraction).toInt())
        val shieldRestored = hero.vitals.addShield(hero.vitals.maxShield)
        return hpRestored + shieldRestored
    }
}
