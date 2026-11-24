package dungeonpulse.ca.match

import android.content.Context
import android.content.Intent
import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.android.PulseActivity
import dungeonpulse.ca.pulse.config.Layout
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.ColorBackground
import dungeonpulse.ca.pulse.world.Overlay
import dungeonpulse.ca.pulse.world.Stage

/**
 * Launch parameters extracted from [PulseDungeonActivity] intent extras.
 */
data class DungeonLaunchConfig(
    val levelId: Int = 1,
    val heroId: String = "vanguard",
    val seed: Long = 1001L,
) {
    /** Clamps level ID to the 1..15 campaign range and normalizes blank hero IDs. */
    fun normalized(): DungeonLaunchConfig = copy(
        levelId = levelId.coerceIn(1, 15),
        heroId = heroId.trim().lowercase().ifEmpty { "vanguard" },
    )
}

/**
 * Android Activity hosting the Pulse OpenGL ES 2.0 dungeon runtime.
 *
 * Simulation runs exclusively on the GL thread; Compose menus launch this activity via [createIntent].
 */
class PulseDungeonActivity : PulseActivity() {
    private lateinit var overlay: Overlay
    private lateinit var loop: DungeonLoop
    private var launchConfig: DungeonLaunchConfig = DungeonLaunchConfig()

    override fun onBoot(): Pulse {
        launchConfig = DungeonLaunchConfig(
            levelId = intent.getIntExtra(EXTRA_LEVEL_ID, 1),
            heroId = intent.getStringExtra(EXTRA_HERO_ID) ?: "vanguard",
            seed = intent.getLongExtra(EXTRA_SEED, 1001L),
        ).normalized()

        val camera = Camera(0f, 0f, DungeonPlayfield.WIDTH, DungeonPlayfield.HEIGHT)
        overlay = Overlay()
        camera.overlay = overlay
        return Pulse(
            PulseSettings(
                camera = camera,
                resolutionFit = ResolutionFit.Letterbox(
                    DungeonPlayfield.WIDTH,
                    DungeonPlayfield.HEIGHT,
                ),
                stepper = FixedStep(DungeonPlayfield.TICKS_PER_SECOND),
                layout = Layout.Landscape,
            ),
        )
    }

    override fun onStage(): Stage {
        loop = DungeonLoop(launchConfig)
        pulse.addSystem(loop)
        val stage = Stage()
        stage.background = ColorBackground(RgbaColor(0.051f, 0.067f, 0.090f, 1f))
        return stage
    }

    companion object {
        const val EXTRA_LEVEL_ID: String = "dungeonpulse.extra.LEVEL_ID"
        const val EXTRA_HERO_ID: String = "dungeonpulse.extra.HERO_ID"
        const val EXTRA_SEED: String = "dungeonpulse.extra.SEED"

        /** Builds an Intent configured to boot a specific dungeon level and hero. */
        fun createIntent(
            context: Context,
            levelId: Int = 1,
            heroId: String = "vanguard",
            seed: Long = 1001L + levelId,
        ): Intent = Intent(context, PulseDungeonActivity::class.java).apply {
            putExtra(EXTRA_LEVEL_ID, levelId)
            putExtra(EXTRA_HERO_ID, heroId)
            putExtra(EXTRA_SEED, seed)
        }
    }
}
