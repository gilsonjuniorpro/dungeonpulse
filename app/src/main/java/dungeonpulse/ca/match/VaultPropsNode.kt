package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.ChestEntity
import dungeonpulse.ca.gameplay.ChestTier
import dungeonpulse.ca.gameplay.ExitPortalEntity
import dungeonpulse.ca.gameplay.LootKind
import dungeonpulse.ca.gameplay.LootPool
import dungeonpulse.ca.gameplay.RestShrineEntity
import dungeonpulse.ca.gameplay.SecretWallTracker
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Renders live dungeon chests, magnetic loot drops, rest shrines, secret cracked-wall alcoves,
 * and the boss exit portal.
 */
class VaultPropsNode(
    private val chests: () -> List<ChestEntity>,
    private val shrines: () -> List<RestShrineEntity>,
    private val lootPool: LootPool,
    private val exitPortal: () -> ExitPortalEntity?,
    private val secretWalls: () -> SecretWallTracker? = { null },
    private val art: DungeonArtSheet? = null,
) : Node() {
    private val bronze = RgbaColor(0.76f, 0.56f, 0.28f, 1f)
    private val wood = RgbaColor(0.45f, 0.30f, 0.18f, 1f)
    private val runed = RgbaColor(0.22f, 0.91f, 0.84f, 1f)
    private val openTint = RgbaColor(0.24f, 0.28f, 0.32f, 0.85f)
    private val shrineActive = RgbaColor(0.28f, 0.94f, 0.72f, 0.92f)
    private val shrineUsed = RgbaColor(0.25f, 0.32f, 0.38f, 0.70f)
    private val creditGold = RgbaColor(0.96f, 0.78f, 0.30f, 1f)
    private val healthRed = RgbaColor(0.92f, 0.32f, 0.38f, 1f)
    private val keyGold = RgbaColor(0.98f, 0.85f, 0.40f, 1f)
    private val crackGlow = RgbaColor(0.95f, 0.68f, 0.32f, 0.65f)
    private val alcoveOpen = RgbaColor(0.10f, 0.26f, 0.30f, 0.92f)

    init {
        zIndex = 6
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val sheet = art
        val useAtlas = sheet != null && sheet.atlas.gpu?.isReady == true

        // Secret wall cracked-stone clues & revealed alcoves
        val secrets = secretWalls()
        if (secrets != null) {
            for (spot in secrets.allSpots) {
                if (secrets.isDiscovered(spot.id)) {
                    drawContext.setColor(alcoveOpen)
                    drawContext.fillRectangle(spot.x - 16f, spot.y - 12f, 32f, 24f)
                    drawContext.setColor(runed)
                    drawContext.strokeRectangle(spot.x - 16f, spot.y - 12f, 32f, 24f, 2f)
                } else {
                    drawContext.setColor(crackGlow)
                    drawContext.strokeLine(spot.x - 10f, spot.y - 8f, spot.x + 2f, spot.y + 1f, 2f)
                    drawContext.strokeLine(spot.x + 2f, spot.y + 1f, spot.x + 11f, spot.y - 5f, 2f)
                    drawContext.strokeLine(spot.x + 2f, spot.y + 1f, spot.x - 4f, spot.y + 10f, 2f)
                }
            }
        }

        // Rest shrines
        for (shrine in shrines()) {
            drawContext.setColor(if (shrine.isUsed) shrineUsed else shrineActive)
            drawContext.fillCircle(shrine.x, shrine.y, 18f)
            drawContext.setColor(RgbaColor.white())
            drawContext.strokeRectangle(shrine.x - 10f, shrine.y - 10f, 20f, 20f, 2f)
        }

        // Treasure chests
        for (chest in chests()) {
            val color = if (chest.isOpened) {
                openTint
            } else {
                when (chest.tier) {
                    ChestTier.Wooden -> wood
                    ChestTier.Bronze -> bronze
                    ChestTier.Runed -> runed
                }
            }
            drawContext.setColor(color)
            drawContext.fillRectangle(chest.x - 16f, chest.y - 12f, 32f, 24f)
            drawContext.setColor(bronze)
            drawContext.strokeRectangle(chest.x - 16f, chest.y - 12f, 32f, 24f, 2.5f)
            if (!chest.isOpened) {
                drawContext.setColor(runed)
                drawContext.fillCircle(chest.x, chest.y, 4f)
            }
        }

        // Exit portal once unlocked
        val portal = exitPortal()
        if (portal != null && portal.isUnlocked) {
            if (useAtlas && sheet != null) {
                drawContext.setColor(RgbaColor.white())
                drawContext.drawAtlas(sheet.atlas, sheet.exitPortal, portal.x - 28f, portal.y - 28f, 56f, 56f)
            } else {
                drawContext.setColor(runed)
                drawContext.fillCircle(portal.x, portal.y, 24f)
            }
        }

        // Pooled loot drops
        for (item in lootPool.activeLoot) {
            if (!item.active) continue
            val col = when (item.kind) {
                LootKind.Credits, LootKind.Relic -> creditGold
                LootKind.HealthOrb -> healthRed
                LootKind.EnergyOrb -> runed
                LootKind.VaultKey, LootKind.BossKey -> keyGold
            }
            drawContext.setColor(col)
            drawContext.fillCircle(item.x, item.y, if (item.kind == LootKind.VaultKey) 9f else 6.5f)
        }
    }
}
