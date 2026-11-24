package dungeonpulse.ca.match

import dungeonpulse.ca.gameplay.ChestEntity
import dungeonpulse.ca.gameplay.ChestTier
import dungeonpulse.ca.gameplay.ExitPortalEntity
import dungeonpulse.ca.gameplay.LootKind
import dungeonpulse.ca.gameplay.LootPool
import dungeonpulse.ca.gameplay.RestShrineEntity
import dungeonpulse.ca.pulse.gfx.RecordingDrawContext
import dungeonpulse.ca.pulse.view.Camera
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultPropsNodeTest {
    @Test
    fun rendersChestsShrinesLootAndUnlockedPortal() {
        val loot = LootPool(8).apply { spawn(LootKind.Credits, 25, 120f, 120f) }
        val portal = ExitPortalEntity(200f, 200f).apply { unlock() }
        val node = VaultPropsNode(
            chests = { listOf(ChestEntity(1, ChestTier.Bronze, 80f, 80f)) },
            shrines = { listOf(RestShrineEntity(160f, 80f)) },
            lootPool = loot,
            exitPortal = { portal },
        )
        val ctx = RecordingDrawContext()
        node.render(ctx, Camera(0f, 0f, 960f, 540f))
        assertTrue(ctx.commands.size >= 4)
    }
}
