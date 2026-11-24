package dungeonpulse.ca.match

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import dungeonpulse.ca.audio.BiomeAmbientTrack
import dungeonpulse.ca.audio.DungeonAudioBank
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.gameplay.HeroSkinCatalog
import dungeonpulse.ca.gameplay.HeroStatsCalculator
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.pulse.Pulse
import dungeonpulse.ca.pulse.android.PulseActivity
import dungeonpulse.ca.pulse.android.PulseView
import dungeonpulse.ca.pulse.config.Layout
import dungeonpulse.ca.pulse.config.PulseSettings
import dungeonpulse.ca.pulse.config.ResolutionFit
import dungeonpulse.ca.pulse.loop.FixedStep
import dungeonpulse.ca.pulse.world.Overlay
import dungeonpulse.ca.pulse.world.Stage
import dungeonpulse.ca.repository.DungeonDatabase
import dungeonpulse.ca.repository.DungeonRepository
import dungeonpulse.ca.repository.ProgressAwardService
import dungeonpulse.ca.util.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Launch parameters extracted from [PulseDungeonActivity] intent extras.
 */
data class DungeonLaunchConfig(
    val levelId: Int = 1,
    val heroId: String = "vanguard",
    val seed: Long = 1001L,
    val difficultyId: String = "normal",
    val dailyDateKey: String? = null,
    val mutatorId: String? = null,
) {
    /** Clamps level ID to the 1..15 campaign range and normalizes blank hero IDs. */
    fun normalized(): DungeonLaunchConfig = copy(
        levelId = levelId.coerceIn(1, 15),
        heroId = heroId.trim().lowercase().ifEmpty { "vanguard" },
        difficultyId = difficultyId.trim().lowercase().ifEmpty { "normal" },
    )
}

/**
 * Android Activity hosting the Pulse OpenGL ES 2.0 dungeon runtime with Room progression persistence,
 * Armory hero upgrades, procedural Pulse Mixer audio, gothic-tech 2D atlas art, and localized HUD chrome.
 */
class PulseDungeonActivity : PulseActivity() {
    private lateinit var overlay: Overlay
    private lateinit var session: PlayableVaultSession
    private lateinit var hudOverlay: DungeonHudOverlay
    private var artSheet: DungeonArtSheet? = null
    private var audioBank: DungeonAudioBank? = null
    private var ambientTrack: BiomeAmbientTrack? = null
    private var launchConfig: DungeonLaunchConfig = DungeonLaunchConfig()
    private var showingQuickHelp: Boolean = false
    private var persistedResult: Boolean = false
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val uiHandler = Handler(Looper.getMainLooper())
    private val hudRefresh = object : Runnable {
        override fun run() {
            if (::session.isInitialized && ::hudOverlay.isInitialized) {
                val snap = session.hudSnapshot()
                hudOverlay.alignControlLabels(session)
                hudOverlay.render(snap, showingQuickHelp)
                if (!persistedResult && (snap.phase == DungeonRunPhase.Victory || snap.phase == DungeonRunPhase.Defeat)) {
                    persistedResult = true
                    persistCompletedRun()
                }
            }
            uiHandler.postDelayed(this, 100L)
        }
    }

    override fun onBoot(): Pulse {
        launchConfig = DungeonLaunchConfig(
            levelId = intent.getIntExtra(EXTRA_LEVEL_ID, 1),
            heroId = intent.getStringExtra(EXTRA_HERO_ID) ?: "vanguard",
            seed = intent.getLongExtra(EXTRA_SEED, 1001L),
            difficultyId = intent.getStringExtra(EXTRA_DIFFICULTY_ID) ?: "normal",
            dailyDateKey = intent.getStringExtra(EXTRA_DAILY_DATE_KEY),
            mutatorId = intent.getStringExtra(EXTRA_MUTATOR_ID),
        ).normalized()

        val settings = SettingsStore(this).read()
        val heroId = HeroId.fromWireId(launchConfig.heroId)
        val (upgradedSpec, equippedTint) = runCatching {
            val repo = DungeonRepository(DungeonDatabase.getInstance(this).dungeonDao())
            runBlocking(Dispatchers.IO) {
                val profile = repo.getProfile()
                val ranks = repo.getUpgradeRanks(heroId)
                val skinId = when (heroId) {
                    HeroId.Vanguard -> profile.vanguardSkinId
                    HeroId.Shadow -> profile.shadowSkinId
                    HeroId.Arcane -> profile.arcaneSkinId
                }
                val tint = HeroSkinCatalog.byId(skinId)?.tint ?: RgbaColor.white()
                HeroStatsCalculator.effectiveSpec(heroId, ranks) to tint
            }
        }.getOrElse { null to RgbaColor.white() }

        session = PlayableVaultSession(
            config = launchConfig,
            heroSpecOverride = upgradedSpec,
            showMinimap = settings.showMinimap,
            skinTint = equippedTint,
        )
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

    override fun onAssets() {
        artSheet = DungeonAtlasFactory.build(pulse.textures)
        session.art = artSheet

        val settings = SettingsStore(this).read()
        val bank = DungeonAudioBank(pulse.mixer).apply {
            applySettings(settings)
            runCatching { loadIntoAndroid(this@PulseDungeonActivity) }
        }
        audioBank = bank
        session.audio = bank
        ambientTrack = pulse.mixer.own(BiomeAmbientTrack(session.levelSpec.biome, pulse.mixer)).apply {
            runCatching { loadIntoAndroid(this@PulseDungeonActivity) }
            play(loop = true)
        }
    }

    override fun wrapContent(surface: PulseView): View {
        hudOverlay = DungeonHudOverlay(this).apply {
            onResume = {
                showingQuickHelp = false
                if (::session.isInitialized) session.pauseController.resume()
            }
            onOpenHelp = {
                showingQuickHelp = true
                if (::session.isInitialized) session.pauseController.pause()
            }
            onDismissHelp = {
                showingQuickHelp = false
                if (::session.isInitialized) session.pauseController.resume()
            }
            onToggleMute = {
                val bank = audioBank
                if (bank != null) {
                    val nextMuted = !bank.isMuted
                    bank.setMuted(nextMuted)
                    ambientTrack?.syncVolume()
                    updateMuteLabel(nextMuted)
                }
            }
            onNextVault = {
                val nextId = (launchConfig.levelId + 1).coerceAtMost(CampaignCatalog.TOTAL_LEVELS)
                val nextSpec = CampaignCatalog.level(nextId)
                startActivity(
                    createIntent(
                        context = this@PulseDungeonActivity,
                        levelId = nextId,
                        heroId = launchConfig.heroId,
                        seed = nextSpec.seed,
                        difficultyId = launchConfig.difficultyId,
                    ),
                )
                finish()
            }
            onRestart = {
                startActivity(
                    createIntent(
                        context = this@PulseDungeonActivity,
                        levelId = launchConfig.levelId,
                        heroId = launchConfig.heroId,
                        seed = launchConfig.seed + 1L,
                        difficultyId = launchConfig.difficultyId,
                        dailyDateKey = launchConfig.dailyDateKey,
                        mutatorId = launchConfig.mutatorId,
                    ),
                )
                finish()
            }
            onQuitToMenu = { finish() }
        }
        val root = FrameLayout(this)
        root.addView(surface, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        root.addView(hudOverlay.root, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        return root
    }

    override fun onStage(): Stage {
        val stage = session.buildStage(overlay)
        pulse.addSystem(session.loop)
        pulse.input.add(DungeonKeyInput(session))
        return stage
    }

    override fun onResume() {
        super.onResume()
        ambientTrack?.play(loop = true)
        uiHandler.post(hudRefresh)
    }

    override fun onPause() {
        uiHandler.removeCallbacks(hudRefresh)
        ambientTrack?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        ioScope.cancel()
        super.onDestroy()
    }

    private fun persistCompletedRun() {
        val appContext = applicationContext
        val dailyKey = launchConfig.dailyDateKey
        ioScope.launch {
            runCatching {
                val repo = DungeonRepository(DungeonDatabase.getInstance(appContext).dungeonDao())
                val existing = repo.getLevel(launchConfig.levelId)
                val firstClear = existing == null || !existing.cleared
                val result = session.buildRunResult(isFirstClear = firstClear)
                ProgressAwardService(repo).applyRun(result, dailyDateKey = dailyKey)
            }
        }
    }

    companion object {
        const val EXTRA_LEVEL_ID: String = "dungeonpulse.extra.LEVEL_ID"
        const val EXTRA_HERO_ID: String = "dungeonpulse.extra.HERO_ID"
        const val EXTRA_SEED: String = "dungeonpulse.extra.SEED"
        const val EXTRA_DIFFICULTY_ID: String = "dungeonpulse.extra.DIFFICULTY_ID"
        const val EXTRA_DAILY_DATE_KEY: String = "dungeonpulse.extra.DAILY_DATE_KEY"
        const val EXTRA_MUTATOR_ID: String = "dungeonpulse.extra.MUTATOR_ID"

        fun createIntent(
            context: Context,
            levelId: Int = 1,
            heroId: String = "vanguard",
            seed: Long = 1001L + levelId,
            difficultyId: String = "normal",
            dailyDateKey: String? = null,
            mutatorId: String? = null,
        ): Intent = Intent(context, PulseDungeonActivity::class.java).apply {
            putExtra(EXTRA_LEVEL_ID, levelId)
            putExtra(EXTRA_HERO_ID, heroId)
            putExtra(EXTRA_SEED, seed)
            putExtra(EXTRA_DIFFICULTY_ID, difficultyId)
            if (dailyDateKey != null) putExtra(EXTRA_DAILY_DATE_KEY, dailyDateKey)
            if (mutatorId != null) putExtra(EXTRA_MUTATOR_ID, mutatorId)
        }
    }
}
