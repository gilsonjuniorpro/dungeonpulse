package dungeonpulse.ca.gameplay

import dungeonpulse.ca.dungeon.RoomBlueprint
import dungeonpulse.ca.match.DungeonPlayfield
import dungeonpulse.ca.model.TileKind

/**
 * Applies periodic floor-hazard damage when the hero stands on [TileKind.Hazard] tiles.
 *
 * Dashing grants full hazard immunity so skillful movement crosses molten grates and spore pools safely.
 */
class HazardTileSystem(
    private val tickIntervalSeconds: Float = 0.65f,
    private val damagePerTick: Int = 8,
) {
    private var cooldown: Float = 0f

    /** Checks hero position on [blueprint] and returns hazard damage applied this tick. */
    fun update(
        hero: HeroState,
        blueprint: RoomBlueprint,
        isDashing: Boolean,
        deltaSeconds: Float,
        tileSize: Float = DungeonPlayfield.TILE_SIZE,
    ): Int {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (cooldown > 0f) {
            cooldown = (cooldown - dt).coerceAtLeast(0f)
        }
        if (!hero.isAlive || isDashing) return 0
        val col = DungeonPlayfield.worldToColumn(hero.x * (DungeonPlayfield.TILE_SIZE / tileSize))
        val row = DungeonPlayfield.worldToRow(hero.y * (DungeonPlayfield.TILE_SIZE / tileSize))
        if (blueprint.tileAt(col, row) != TileKind.Hazard) return 0
        if (cooldown > 0f) return 0

        cooldown = tickIntervalSeconds
        return hero.vitals.takeDamage(damagePerTick, grantIFrames = false)
    }
}
