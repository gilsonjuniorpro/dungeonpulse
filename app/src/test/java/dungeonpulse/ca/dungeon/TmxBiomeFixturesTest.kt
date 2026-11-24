package dungeonpulse.ca.dungeon

import dungeonpulse.ca.model.TileKind
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TmxBiomeFixturesTest {
    @Test
    fun allBundledTmxFixturesParseViaPulseTmxLoader() {
        val dir = File("src/main/assets/maps")
        val files = listOf("crypt_fixture.tmx", "fungal_fixture.tmx", "forge_fixture.tmx")
        for (name in files) {
            val file = File(dir, name)
            assertTrue("Missing fixture $name", file.exists())
            val bp = TmxRoomAdapter.fromXml(file.readText())
            assertTrue("Unexpected width in $name", bp.columns >= 9)
            assertTrue("Unexpected height in $name", bp.rows >= 7)
            assertTrue("Expected torches in $name", bp.findTiles(TileKind.Torch).isNotEmpty())
            assertTrue("Expected doors in $name", bp.findTiles(TileKind.Door).isNotEmpty())
        }
    }
}
