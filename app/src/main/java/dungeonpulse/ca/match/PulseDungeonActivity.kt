package dungeonpulse.ca.match

import android.content.Context
import android.content.Intent
import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.android.PulseActivity
import dungeonpulse.ca.pulse.config.Layout
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.loop.FixedStep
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
    private lateinit var session: PlayableVaultSession
    private var launchConfig: DungeonLaunchConfig = DungeonLaunchConfig()

    override fun onBoot(): Pulse {
        launchConfig = DungeonLaunchConfig(
            levelId = intent.getIntExtra(EXTRA_LEVEL_ID, 1),
            heroId = intent.getStringExtra(EXTRA_HERO_ID) ?: "vanguard",
            seed = intent.getLongExtra(EXTRA_SEED, 1001L),
        ).normalized()

        session = PlayableVaultSession(launchConfig)
        overlay = Overlay()
        session.cameraRig.camera.overlay = overlay
        return Pulse(
            PulseSettings(
                camera = session.cameraRig.camera,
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
        val stage = session.buildStage(overlay)
        pulse.addSystem(session.loop)
        pulse.input.add(DungeonKeyInput(session))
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
