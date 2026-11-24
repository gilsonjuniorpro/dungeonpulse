package dungeonpulse.ca.match

import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.gfx.TextureAtlas
import dungeonpulse.ca.pulse.gfx.TextureRegion

/**
 * Named sprite regions sliced from the 8x4 gothic-tech dungeon atlas (`1024x512`, `128x128` cells).
 *
 * All render nodes accept a nullable [DungeonArtSheet] so headless JVM tests run without Android
 * bitmaps while on-device GLES 2 builds render crisp anti-aliased 2D art.
 */
class DungeonArtSheet(
    val atlas: TextureAtlas,
    private val regions: List<TextureRegion>,
) {
    init {
        require(regions.size >= TOTAL_SLOTS) {
            "Expected at least $TOTAL_SLOTS atlas regions, got ${regions.size}"
        }
    }

    val floorA: TextureRegion get() = regions[SLOT_FLOOR_A]
    val floorB: TextureRegion get() = regions[SLOT_FLOOR_B]
    val floorRune: TextureRegion get() = regions[SLOT_FLOOR_RUNE]
    val wall: TextureRegion get() = regions[SLOT_WALL]
    val torchWall: TextureRegion get() = regions[SLOT_TORCH_WALL]
    val pillar: TextureRegion get() = regions[SLOT_PILLAR]
    val doorOpen: TextureRegion get() = regions[SLOT_DOOR_OPEN]
    val doorLockedCombat: TextureRegion get() = regions[SLOT_DOOR_LOCKED_COMBAT]

    val doorLockedKey: TextureRegion get() = regions[SLOT_DOOR_LOCKED_KEY]
    val exitPortal: TextureRegion get() = regions[SLOT_EXIT_PORTAL]
    val hazard: TextureRegion get() = regions[SLOT_HAZARD]
    val pit: TextureRegion get() = regions[SLOT_PIT]
    val keyIcon: TextureRegion get() = regions[SLOT_KEY_ICON]
    val projHero: TextureRegion get() = regions[SLOT_PROJ_HERO]
    val projEnemy: TextureRegion get() = regions[SLOT_PROJ_ENEMY]
    val slashArc: TextureRegion get() = regions[SLOT_SLASH_ARC]

    val iconAttack: TextureRegion get() = regions[SLOT_ICON_ATTACK]
    val iconDash: TextureRegion get() = regions[SLOT_ICON_DASH]
    val iconSpecial: TextureRegion get() = regions[SLOT_ICON_SPECIAL]
    val iconPause: TextureRegion get() = regions[SLOT_ICON_PAUSE]
    val iconHelp: TextureRegion get() = regions[SLOT_ICON_HELP]
    val joystickBase: TextureRegion get() = regions[SLOT_JOYSTICK_BASE]
    val joystickKnob: TextureRegion get() = regions[SLOT_JOYSTICK_KNOB]

    /** Returns the sprite region for a playable [heroId]. */
    fun hero(heroId: HeroId): TextureRegion = when (heroId) {
        HeroId.Vanguard -> regions[SLOT_HERO_VANGUARD]
        HeroId.Shadow -> regions[SLOT_HERO_SHADOW]
        HeroId.Arcane -> regions[SLOT_HERO_ARCANE]
    }

    /** Returns the sprite region for an [enemyKind]. */
    fun enemy(enemyKind: EnemyKind): TextureRegion = when (enemyKind) {
        EnemyKind.Bruiser -> regions[SLOT_ENEMY_BRUISER]
        EnemyKind.Cultist -> regions[SLOT_ENEMY_CULTIST]
        EnemyKind.Runner -> regions[SLOT_ENEMY_RUNNER]
        EnemyKind.Golem -> regions[SLOT_ENEMY_GOLEM]
        EnemyKind.Warden -> regions[SLOT_ENEMY_WARDEN]
        EnemyKind.Boss -> regions[SLOT_ENEMY_BOSS]
    }

    companion object {
        const val COLUMNS: Int = 8
        const val ROWS: Int = 4
        const val CELL_PX: Int = 128
        const val ATLAS_WIDTH: Int = COLUMNS * CELL_PX
        const val ATLAS_HEIGHT: Int = ROWS * CELL_PX
        const val TOTAL_SLOTS: Int = COLUMNS * ROWS

        const val SLOT_FLOOR_A = 0
        const val SLOT_FLOOR_B = 1
        const val SLOT_FLOOR_RUNE = 2
        const val SLOT_WALL = 3
        const val SLOT_TORCH_WALL = 4
        const val SLOT_PILLAR = 5
        const val SLOT_DOOR_OPEN = 6
        const val SLOT_DOOR_LOCKED_COMBAT = 7

        const val SLOT_DOOR_LOCKED_KEY = 8
        const val SLOT_EXIT_PORTAL = 9
        const val SLOT_HAZARD = 10
        const val SLOT_PIT = 11
        const val SLOT_KEY_ICON = 12
        const val SLOT_PROJ_HERO = 13
        const val SLOT_PROJ_ENEMY = 14
        const val SLOT_SLASH_ARC = 15

        const val SLOT_HERO_VANGUARD = 16
        const val SLOT_HERO_SHADOW = 17
        const val SLOT_HERO_ARCANE = 18
        const val SLOT_ENEMY_BRUISER = 19
        const val SLOT_ENEMY_CULTIST = 20
        const val SLOT_ENEMY_RUNNER = 21
        const val SLOT_ENEMY_GOLEM = 22
        const val SLOT_ENEMY_WARDEN = 23

        const val SLOT_ENEMY_BOSS = 24
        const val SLOT_ICON_ATTACK = 25
        const val SLOT_ICON_DASH = 26
        const val SLOT_ICON_SPECIAL = 27
        const val SLOT_ICON_PAUSE = 28
        const val SLOT_ICON_HELP = 29
        const val SLOT_JOYSTICK_BASE = 30
        const val SLOT_JOYSTICK_KNOB = 31

        /** Builds a synthetic [DungeonArtSheet] without Android bitmaps for JVM unit tests. */
        fun syntheticForTest(): DungeonArtSheet {
            val atlas = TextureAtlas(ATLAS_WIDTH, ATLAS_HEIGHT, key = "dungeon_test")
            val regions = atlas.tiles(CELL_PX, CELL_PX, COLUMNS, ROWS)
            return DungeonArtSheet(atlas, regions)
        }
    }
}
