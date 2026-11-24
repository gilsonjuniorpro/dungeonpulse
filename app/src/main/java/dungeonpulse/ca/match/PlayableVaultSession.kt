package dungeonpulse.ca.match

import dungeonpulse.ca.audio.AudioSink
import dungeonpulse.ca.audio.DungeonSfx
import dungeonpulse.ca.audio.SilentAudioSink
import dungeonpulse.ca.dungeon.BiomeAtlasPalette
import dungeonpulse.ca.dungeon.BiomeParallaxBackdrop
import dungeonpulse.ca.dungeon.CombatCameraShake
import dungeonpulse.ca.dungeon.CorridorStitcher
import dungeonpulse.ca.dungeon.DoorController
import dungeonpulse.ca.dungeon.DoorState
import dungeonpulse.ca.dungeon.DoorTriggerOutcome
import dungeonpulse.ca.dungeon.DoorTriggerSystem
import dungeonpulse.ca.dungeon.DungeonCameraRig
import dungeonpulse.ca.dungeon.DungeonFloorBuilder
import dungeonpulse.ca.dungeon.ExitPortalLight
import dungeonpulse.ca.dungeon.MinimapModel
import dungeonpulse.ca.dungeon.RoomGraph
import dungeonpulse.ca.dungeon.RoomTransitionController
import dungeonpulse.ca.dungeon.RoomVisibilityMap
import dungeonpulse.ca.dungeon.ShakeProfile
import dungeonpulse.ca.dungeon.StitchedFloor
import dungeonpulse.ca.dungeon.TileCollider
import dungeonpulse.ca.dungeon.TileMapRenderer
import dungeonpulse.ca.dungeon.TorchLightRig
import dungeonpulse.ca.gameplay.ArcaneCombat
import dungeonpulse.ca.gameplay.ArcaneSpecial
import dungeonpulse.ca.gameplay.BossCatalog
import dungeonpulse.ca.gameplay.BossId
import dungeonpulse.ca.gameplay.BossPatternsA
import dungeonpulse.ca.gameplay.BossPatternsB
import dungeonpulse.ca.gameplay.BossPhaseController
import dungeonpulse.ca.gameplay.BruiserAi
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.gameplay.ChestEntity
import dungeonpulse.ca.gameplay.ChestTier
import dungeonpulse.ca.gameplay.ComboTracker
import dungeonpulse.ca.gameplay.CreditRewardCalculator
import dungeonpulse.ca.gameplay.CultistAi
import dungeonpulse.ca.gameplay.DailyMutator
import dungeonpulse.ca.gameplay.DashController
import dungeonpulse.ca.gameplay.EnemyAiPhase
import dungeonpulse.ca.gameplay.EnemyEntity
import dungeonpulse.ca.gameplay.EnemyHitFeedback
import dungeonpulse.ca.gameplay.EnemyPool
import dungeonpulse.ca.gameplay.EnemyProjectileResolver
import dungeonpulse.ca.gameplay.EnemySeparation
import dungeonpulse.ca.gameplay.ExitPortalEntity
import dungeonpulse.ca.gameplay.GolemAi
import dungeonpulse.ca.gameplay.HazardTileSystem
import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroCatalog
import dungeonpulse.ca.gameplay.HeroMovementController
import dungeonpulse.ca.gameplay.HeroSpec
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.gameplay.KnockbackPhysics
import dungeonpulse.ca.gameplay.LevelDifficultyScaler
import dungeonpulse.ca.gameplay.LootKind
import dungeonpulse.ca.gameplay.LootPool
import dungeonpulse.ca.gameplay.LootTable
import dungeonpulse.ca.gameplay.MeleeHitbox
import dungeonpulse.ca.gameplay.ProjectileOwner
import dungeonpulse.ca.gameplay.ProjectilePool
import dungeonpulse.ca.gameplay.RestShrineEntity
import dungeonpulse.ca.gameplay.SecretWallSpot
import dungeonpulse.ca.gameplay.SecretWallTracker
import dungeonpulse.ca.gameplay.RunnerAi
import dungeonpulse.ca.gameplay.ScoreCalculator
import dungeonpulse.ca.gameplay.ShadowCombat
import dungeonpulse.ca.gameplay.ShadowSpecial
import dungeonpulse.ca.gameplay.SpawnTable
import dungeonpulse.ca.gameplay.SpecialCooldownTracker
import dungeonpulse.ca.gameplay.StarRatingCalculator
import dungeonpulse.ca.gameplay.VanguardCombat
import dungeonpulse.ca.gameplay.VanguardSpecial
import dungeonpulse.ca.gameplay.WardenAi
import dungeonpulse.ca.model.DifficultyMode
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.LevelSpec
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.model.RunResult
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import dungeonpulse.ca.pulse.world.Overlay
import dungeonpulse.ca.pulse.world.Stage
import dungeonpulse.ca.util.DungeonSeed
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Renders live pooled enemies, enemy HP bars, projectiles, and melee slash arcs on the Pulse stage.
 */
class VaultEntitiesNode(
    private val enemies: EnemyPool,
    private val projectiles: ProjectilePool,
    private val activeSwings: () -> List<Pair<MeleeHitbox, Float>>,
    private val art: DungeonArtSheet? = null,
) : Node() {
    private val shadow = RgbaColor(0.02f, 0.03f, 0.05f, 0.50f)
    private val bruiserColor = RgbaColor(0.68f, 0.34f, 0.30f, 1f)
    private val cultistColor = RgbaColor(0.45f, 0.28f, 0.62f, 1f)
    private val runnerColor = RgbaColor(0.84f, 0.56f, 0.26f, 1f)
    private val golemColor = RgbaColor(0.46f, 0.52f, 0.58f, 1f)
    private val wardenColor = RgbaColor(0.22f, 0.91f, 0.84f, 1f)
    private val bossColor = RgbaColor(0.88f, 0.25f, 0.35f, 1f)
    private val hitFlashColor = RgbaColor(0.98f, 0.96f, 0.90f, 1f)
    private val heroShotColor = RgbaColor(0.22f, 0.91f, 0.84f, 1f)
    private val enemyShotColor = RgbaColor(0.92f, 0.34f, 0.38f, 1f)
    private val slashColor = RgbaColor(0.22f, 0.91f, 0.84f, 0.48f)
    private val hpBarBg = RgbaColor(0.05f, 0.07f, 0.09f, 0.85f)
    private val hpBarFill = RgbaColor(0.88f, 0.31f, 0.37f, 0.95f)
    private val white = RgbaColor.white()
    private val hurtRed = RgbaColor(1f, 0.45f, 0.45f, 1f)

    init {
        zIndex = 9
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val sheet = art
        val useAtlas = sheet != null && sheet.atlas.gpu?.isReady == true

        for ((swing, alpha) in activeSwings()) {
            if (useAtlas && sheet != null) {
                val sz = swing.radius * 1.6f
                drawContext.setColor(RgbaColor(1f, 1f, 1f, alpha.coerceIn(0f, 1f)))
                drawContext.drawAtlas(sheet.atlas, sheet.slashArc, swing.originX - sz * 0.5f, swing.originY - sz * 0.5f, sz, sz)
            } else {
                drawContext.setColor(RgbaColor(slashColor.red, slashColor.green, slashColor.blue, alpha * 0.45f))
                drawContext.fillCircle(swing.originX, swing.originY, swing.radius * 0.72f)
            }
        }

        for (enemy in enemies.activeEnemies) {
            if (!enemy.isAlive) continue
            val r = enemy.spec.radius
            if (useAtlas && sheet != null) {
                val size = r * 3.1f
                drawContext.setColor(if (enemy.hitFlashRemaining > 0f) hurtRed else white)
                drawContext.drawAtlas(
                    sheet.atlas,
                    sheet.enemy(enemy.kind),
                    enemy.x - size * 0.5f,
                    enemy.y - size * 0.56f,
                    size,
                    size,
                )
            } else {
                drawContext.setColor(shadow)
                drawContext.fillCircle(enemy.x, enemy.y + r * 0.6f, r)
                val tint = if (enemy.hitFlashRemaining > 0f) {
                    hitFlashColor
                } else {
                    when (enemy.kind) {
                        EnemyKind.Bruiser -> bruiserColor
                        EnemyKind.Cultist -> cultistColor
                        EnemyKind.Runner -> runnerColor
                        EnemyKind.Golem -> golemColor
                        EnemyKind.Warden -> wardenColor
                        EnemyKind.Boss -> bossColor
                    }
                }
                drawContext.setColor(tint)
                if (enemy.kind == EnemyKind.Golem || enemy.kind == EnemyKind.Boss) {
                    drawContext.fillRectangle(enemy.x - r, enemy.y - r, r * 2f, r * 2f)
                } else {
                    drawContext.fillCircle(enemy.x, enemy.y, r)
                }
            }

            if (enemy.kind != EnemyKind.Boss) {
                val maxHp = enemy.spec.maxHp.coerceAtLeast(1)
                val frac = (enemy.hp.toFloat() / maxHp).coerceIn(0f, 1f)
                val barW = r * 2.1f
                val barX = enemy.x - barW * 0.5f
                val barY = enemy.y - r * 1.45f
                drawContext.setColor(hpBarBg)
                drawContext.fillRectangle(barX, barY, barW, 4.5f)
                drawContext.setColor(hpBarFill)
                drawContext.fillRectangle(barX, barY, barW * frac, 4.5f)
            }
        }

        for (shot in projectiles.activeProjectiles) {
            if (!shot.active) continue
            if (useAtlas && sheet != null) {
                val sz = shot.radius * 3.2f
                drawContext.setColor(white)
                drawContext.drawAtlas(
                    sheet.atlas,
                    if (shot.owner == ProjectileOwner.Hero) sheet.projHero else sheet.projEnemy,
                    shot.x - sz * 0.5f,
                    shot.y - sz * 0.5f,
                    sz,
                    sz,
                )
            } else {
                drawContext.setColor(if (shot.owner == ProjectileOwner.Hero) heroShotColor else enemyShotColor)
                drawContext.fillCircle(shot.x, shot.y, shot.radius)
            }
        }
    }
}

/**
 * Complete v1.0 GL-thread dungeon session wiring 15-level campaign specs, 5 biomes, 5 multi-phase bosses,
 * A* enemy AI, chests, magnetic loot drops, rest shrines, hazard tiles, Pulse Emitter FX, Pulse Mixer audio,
 * smooth follow-cam, and Room-ready [RunResult] calculation.
 */
class PlayableVaultSession(
    val config: DungeonLaunchConfig,
    var art: DungeonArtSheet? = null,
    heroSpecOverride: HeroSpec? = null,
    var audio: AudioSink = SilentAudioSink(),
    val showMinimap: Boolean = true,
    val skinTint: RgbaColor = RgbaColor.white(),
) : DungeonChromeListener {
    val levelSpec: LevelSpec = CampaignCatalog.level(config.levelId)
    val difficulty: DifficultyMode = DifficultyMode.fromWireId(config.difficultyId)
    val mutator: DailyMutator? = DailyMutator.fromWireId(config.mutatorId)
    val biomePreset = BiomeAtlasPalette.forLevel(config.levelId, mutator)

    val graph: RoomGraph = DungeonFloorBuilder.build(
        seed = config.seed,
        roomCount = levelSpec.roomCount,
    )
    val floor: StitchedFloor = CorridorStitcher.stitch(graph)
    val doors: DoorController = DoorController(graph)
    val visibility: RoomVisibilityMap = RoomVisibilityMap(graph)
    val triggers: DoorTriggerSystem = DoorTriggerSystem(graph, floor, doors)
    val floorWorldBounds: BoundingBox = BoundingBox(
        0f,
        0f,
        floor.blueprint.columns * DungeonPlayfield.TILE_SIZE,
        floor.blueprint.rows * DungeonPlayfield.TILE_SIZE,
    )
    val cameraRig: DungeonCameraRig = DungeonCameraRig(
        worldBounds = floorWorldBounds,
        viewportWidth = DungeonPlayfield.WIDTH,
        viewportHeight = DungeonPlayfield.HEIGHT,
        panSpeed = 9f,
    )
    val shake: CombatCameraShake = CombatCameraShake(cameraRig.camera)

    private val effectiveHeroSpec: HeroSpec = run {
        val base = heroSpecOverride ?: HeroCatalog.spec(HeroId.fromWireId(config.heroId))
        val m = mutator
        if (m == null) {
            base
        } else {
            base.copy(
                maxHp = (base.maxHp * m.heroHpMultiplier).roundToInt().coerceAtLeast(30),
                attackDamage = (base.attackDamage * m.heroDamageMultiplier).roundToInt().coerceAtLeast(5),
            )
        }
    }

    private val startCell = floor.roomCenterCell(graph.startRoom!!.id)
    val hero: HeroState = HeroState(effectiveHeroSpec).apply {
        setPosition(
            (startCell.column + 0.5f) * DungeonPlayfield.TILE_SIZE,
            (startCell.row + 0.5f) * DungeonPlayfield.TILE_SIZE,
        )
    }
    val heroAnim: HeroAnimationState = HeroAnimationState()
    val movement: HeroMovementController = HeroMovementController()
    val dash: DashController = DashController()
    val attackInput: AttackInputController = AttackInputController()
    val specialCooldown: SpecialCooldownTracker = SpecialCooldownTracker(hero.spec.specialCooldownSeconds)
    val combo: ComboTracker = ComboTracker()
    val toasts: HudToastQueue = HudToastQueue()
    val projectiles: ProjectilePool = ProjectilePool(96)
    val enemies: EnemyPool = EnemyPool(36)
    val lootPool: LootPool = LootPool(40)
    val hazardSystem: HazardTileSystem = HazardTileSystem()
    val fxSystem: CombatFxSystem = CombatFxSystem()
    val physics: KnockbackPhysics = KnockbackPhysics(roomBounds = floorWorldBounds)

    val chests: MutableList<ChestEntity> = ArrayList()
    val shrines: MutableList<RestShrineEntity> = ArrayList()
    var secretWalls: SecretWallTracker = SecretWallTracker(emptyList())
        private set
    var exitPortal: ExitPortalEntity? = null
        private set

    private var activeBoss: EnemyEntity? = null
    private var bossMaxHp: Int = 1
    private var bossMaxShield: Int = 1
    private var bossPhaseController: BossPhaseController? = null
    private var exitPortalLight: ExitPortalLight? = null

    private val rng = DungeonSeed(config.seed xor 0x55AA1234L)
    private val vanguardCombat = VanguardCombat()
    private val shadowCombat = ShadowCombat()
    private val arcaneCombat = ArcaneCombat()
    private val walkGrid = floor.blueprint.toBooleanGrid(doorsOpen = true)
    private val collider = TileCollider(
        blueprint = floor.blueprint,
        tileSize = DungeonPlayfield.TILE_SIZE,
        isDoorPassable = { _, _ -> !currentRoomLocked },
    )
    private val clearedRooms = HashSet<Int>()
    private val spawnedRooms = HashSet<Int>()
    private val bruiserAis = HashMap<Int, BruiserAi>()
    private val cultistAis = HashMap<Int, CultistAi>()
    private val runnerAis = HashMap<Int, RunnerAi>()
    private val golemAis = HashMap<Int, GolemAi>()
    private val wardenAis = HashMap<Int, WardenAi>()
    private val swingFlashes = ArrayList<Pair<MeleeHitbox, Float>>()

    private var stickX: Float = 0f
    private var stickY: Float = 0f
    var vaultKeys: Int = 0
        private set
    var lootCreditsCollected: Int = 0
        private set
    var enemiesDefeated: Int = 0
        private set
    var secretsFound: Int = 0
        private set
    private var currentRoomLocked: Boolean = false
    private var hitStopRemaining: Float = 0f
    private var playerInteracted: Boolean = false

    val transitions: RoomTransitionController = RoomTransitionController(
        graph = graph,
        floor = floor,
        onEnterRoom = { room -> onEnteredRoom(room.id) },
    )

    lateinit var loop: DungeonLoop
        private set
    lateinit var pauseController: PauseController
        private set
    lateinit var chrome: DungeonChrome
        private set

    init {
        clearedRooms += graph.startRoom!!.id
        spawnedRooms += graph.startRoom!!.id
        populateStaticRoomProps()
        cameraRig.follow(hero.node)
        cameraRig.snapTo(hero.x, hero.y)
    }

    private fun populateStaticRoomProps() {
        var chestId = 1
        val secretSpots = ArrayList<SecretWallSpot>()
        var secretId = 1
        for (room in graph.rooms) {
            val center = floor.roomCenterCell(room.id)
            val cx = (center.column + 0.5f) * DungeonPlayfield.TILE_SIZE
            val cy = (center.row + 0.5f) * DungeonPlayfield.TILE_SIZE
            when (room.kind) {
                RoomKind.Treasure -> {
                    val tier = when {
                        config.levelId >= 10 -> ChestTier.Runed
                        config.levelId >= 4 -> ChestTier.Bronze
                        else -> ChestTier.Wooden
                    }
                    chests += ChestEntity(chestId++, tier, cx, cy, containsVaultKey = room.grantsVaultKey)
                }
                RoomKind.Rest -> {
                    shrines += RestShrineEntity(cx, cy)
                }
                RoomKind.Boss -> {
                    exitPortal = ExitPortalEntity(cx, cy - 48f)
                }
                else -> Unit
            }
            if (room.kind != RoomKind.Start && room.kind != RoomKind.Boss && secretSpots.size < levelSpec.secretCount) {
                val roomBounds = transitions.roomWorldBounds(room.id)
                val sx = roomBounds.left + DungeonPlayfield.TILE_SIZE * 1.5f
                val sy = roomBounds.top + DungeonPlayfield.TILE_SIZE * 0.9f
                secretSpots += SecretWallSpot(id = secretId++, x = sx, y = sy, bonusCredits = 45 + config.levelId * 5)
            }
        }
        secretWalls = SecretWallTracker(secretSpots)
    }

    /** Produces a thread-safe snapshot for [DungeonHudOverlay]. */
    fun hudSnapshot(): DungeonHudState {
        val activeRoom = graph.room(transitions.activeRoomId)
        val aliveCount = enemies.activeEnemies.count { it.isAlive }
        val objective = when {
            activeRoom?.kind == RoomKind.Boss && aliveCount > 0 -> VaultObjective.DefeatBoss
            currentRoomLocked && aliveCount > 0 -> VaultObjective.DefeatRoomEnemies
            vaultKeys > 0 -> VaultObjective.UnlockBossDoor
            else -> VaultObjective.ExploreRooms
        }
        return DungeonHudState(
            heroId = hero.spec.id,
            levelId = config.levelId,
            hp = hero.vitals.hp,
            maxHp = hero.vitals.maxHp,
            shield = hero.vitals.shield,
            maxShield = hero.vitals.maxShield,
            vaultKeys = vaultKeys,
            activeRoomNumber = transitions.activeRoomId + 1,
            totalRooms = graph.rooms.size,
            activeRoomKind = activeRoom?.kind ?: RoomKind.Start,
            aliveEnemies = aliveCount,
            clearedRooms = clearedRooms.size,
            comboCount = combo.count,
            peakCombo = combo.peakCount,
            damageTaken = hero.vitals.totalDamageTaken,
            objective = objective,
            activeToast = toasts.active,
            isPaused = if (::loop.isInitialized) loop.isPaused else false,
            phase = if (::loop.isInitialized) loop.phase else DungeonRunPhase.Running,
            showOnboardingHint = !playerInteracted,
        )
    }

    /** Builds a canonical [RunResult] for result cards and Room persistence. */
    fun buildRunResult(isFirstClear: Boolean = true): RunResult {
        val victory = if (::loop.isInitialized) loop.phase == DungeonRunPhase.Victory else false
        val elapsed = if (::loop.isInitialized) loop.elapsedSeconds else 0f
        val stars = StarRatingCalculator.calculate(
            spec = levelSpec,
            victory = victory,
            elapsedSeconds = elapsed,
            damageTaken = hero.vitals.totalDamageTaken,
            clearedRooms = clearedRooms.size,
            totalRooms = graph.rooms.size,
            secretsFound = secretsFound,
        )
        val score = ScoreCalculator.calculate(
            spec = levelSpec,
            victory = victory,
            clearedRooms = clearedRooms.size,
            enemiesDefeated = enemiesDefeated,
            peakCombo = combo.peakCount,
            elapsedSeconds = elapsed,
            damageTaken = hero.vitals.totalDamageTaken,
            secretsFound = secretsFound,
        )
        val credits = CreditRewardCalculator.calculate(
            spec = levelSpec,
            victory = victory,
            stars = stars,
            lootCreditsPickedUp = lootCreditsCollected,
            isFirstClear = isFirstClear,
            difficultyCreditMultiplier = difficulty.creditMultiplier * (mutator?.lootMultiplier ?: 1f),
        )
        return RunResult(
            levelId = config.levelId,
            heroId = hero.spec.id,
            victory = victory,
            elapsedSeconds = elapsed,
            clearedRooms = clearedRooms.size,
            totalRooms = graph.rooms.size,
            enemiesDefeated = enemiesDefeated,
            damageTaken = hero.vitals.totalDamageTaken,
            peakCombo = combo.peakCount,
            secretsFound = secretsFound,
            score = score,
            creditsEarned = credits,
            stars = stars,
            isDailyChallenge = config.dailyDateKey != null,
            difficultyId = difficulty.wireId,
        )
    }

    /** Attaches stage visuals, lights, FX, overlay controls, and returns the playable [Stage]. */
    fun buildStage(overlay: Overlay): Stage {
        loop = DungeonLoop(
            config = config,
            onStep = { dt, _ -> step(dt) },
        )
        pauseController = PauseController(loop)
        chrome = DungeonChrome(overlay, listener = this)
        overlay += JoystickHudNode(chrome.joystick, art = art, localCenterX = chrome.localStickX, localCenterY = chrome.localStickY)
        overlay += ActionButtonsHudNode(
            chrome = chrome,
            dashReadyFraction = {
                val cd = hero.spec.dashCooldownSeconds.coerceAtLeast(0.01f)
                (1f - dash.cooldownSeconds / cd).coerceIn(0f, 1f)
            },
            specialReadyFraction = { specialCooldown.readyFraction },
            art = art,
        )
        overlay += VitalsHudNode(hero.vitals)
        overlay += KeyCounterHudNode(readVaultKeys = { vaultKeys })
        if (showMinimap) {
            overlay += MinimapHudNode {
                MinimapModel.buildSnapshot(graph, visibility, doors, clearedRooms)
            }
        }
        overlay += BossHealthBarNode {
            val boss = activeBoss
            if (boss != null && boss.isAlive) {
                BossBarSnapshot(
                    visible = true,
                    hpFraction = boss.hp.toFloat() / bossMaxHp.coerceAtLeast(1),
                    shieldFraction = boss.shield.toFloat() / bossMaxShield.coerceAtLeast(1),
                )
            } else {
                BossBarSnapshot(visible = false, hpFraction = 0f, shieldFraction = 0f)
            }
        }

        val stage = Stage()
        stage += BiomeParallaxBackdrop(abyssColor = biomePreset.visualTheme.abyssColor)
        stage += TileMapRenderer(
            blueprint = floor.blueprint,
            tileSize = DungeonPlayfield.TILE_SIZE,
            palette = biomePreset.visualTheme.tilePalette,
            isDoorOpen = { _, _ -> !currentRoomLocked },
            art = art,
            doorStateAt = { col, row -> resolveDoorTileState(col, row) },
        )
        stage += VaultPropsNode(
            chests = { chests },
            shrines = { shrines },
            lootPool = lootPool,
            exitPortal = { exitPortal },
            secretWalls = { secretWalls },
            art = art,
        )
        stage += TelegraphIndicatorNode { collectTelegraphs() }
        stage += VaultEntitiesNode(enemies, projectiles, { swingFlashes }, art = art)
        stage += fxSystem
        hero.node += HeroSpriteNode(hero, heroAnim, art = art, skinTint = skinTint)
        stage += hero.node
        stage += TorchLightRig(
            blueprint = floor.blueprint,
            tileSize = DungeonPlayfield.TILE_SIZE,
            baseRadius = biomePreset.torchRadius,
            tint = biomePreset.torchTint,
        )
        exitPortal?.let { p ->
            val light = ExitPortalLight(p.x, p.y)
            exitPortalLight = light
            stage += light
        }
        stage.sortByZIndex()
        chrome.syncToCamera(cameraRig.camera)
        return stage
    }

    private fun resolveDoorTileState(col: Int, row: Int): DoorState {
        if (currentRoomLocked) return DoorState.LockedCombat
        val wx = (col + 0.5f) * DungeonPlayfield.TILE_SIZE
        val wy = (row + 0.5f) * DungeonPlayfield.TILE_SIZE
        val zones = triggers.zonesByRoom[transitions.activeRoomId].orEmpty()
        for (z in zones) {
            if (z.bounds.contains(wx, wy)) {
                return doors.state(z.fromRoomId, z.toRoomId)
            }
        }
        return DoorState.Open
    }

    fun step(deltaSeconds: Float) {
        val dt = deltaSeconds.coerceAtLeast(0f)
        if (hitStopRemaining > 0f) {
            hitStopRemaining = (hitStopRemaining - dt).coerceAtLeast(0f)
            shake.update(dt)
            return
        }

        hero.vitals.update(dt)
        vanguardCombat.update(dt)
        shadowCombat.update(dt)
        arcaneCombat.update(dt)
        specialCooldown.update(dt)
        attackInput.update(dt)
        combo.update(dt)
        toasts.update(dt)
        transitions.update(dt)
        shake.update(dt)
        physics.update(dt)
        fxSystem.update(dt)
        exitPortalLight?.update(dt)

        for (i in swingFlashes.size - 1 downTo 0) {
            val (box, remaining) = swingFlashes[i]
            val next = remaining - dt * 5f
            if (next <= 0f) swingFlashes.removeAt(i) else swingFlashes[i] = box to next
        }

        val dashMove = dash.update(hero, collider, dt)
        if (dashMove == null) {
            movement.step(hero, stickX, stickY, collider, dt)
        }
        heroAnim.update(hero, dash.isDashing, dt)

        val hazardDmg = hazardSystem.update(hero, floor.blueprint, dash.isDashing, dt)
        if (hazardDmg > 0) {
            onHeroDamagedAlreadyApplied()
        }

        if (attackInput.shouldFireAndConsumeBuffer()) {
            performPrimaryAttack()
        }

        projectiles.update(dt, floor.blueprint, DungeonPlayfield.TILE_SIZE)
        resolveHeroProjectiles()
        val heroShotDamage = EnemyProjectileResolver.resolveHits(hero, projectiles)
        if (heroShotDamage > 0) {
            onHeroDamagedAlreadyApplied()
        }

        updateEnemies(dt)
        EnemySeparation.resolve(enemies.activeEnemies, collider, dt)
        updatePropsAndLoot(dt)

        checkRoomClear()
        checkDoorCrossing()
        cameraRig.update(dt)
        if (::chrome.isInitialized) {
            chrome.syncToCamera(cameraRig.camera)
        }
    }

    private fun updatePropsAndLoot(dt: Float) {
        for (chest in chests) {
            if (!chest.isOpened && chest.isInReach(hero.x, hero.y)) {
                val drops = chest.open(rng)
                audio.play(DungeonSfx.ChestOpen)
                fxSystem.spawnChestBurst(chest.x, chest.y)
                for (drop in drops) {
                    val ox = rng.nextFloat() * 36f - 18f
                    val oy = rng.nextFloat() * 36f - 18f
                    lootPool.spawn(drop.kind, drop.amount, chest.x + ox, chest.y + oy)
                }
            }
        }
        for (shrine in shrines) {
            if (!shrine.isUsed && shrine.isInReach(hero.x, hero.y)) {
                val restored = shrine.activate(hero)
                if (restored > 0) {
                    audio.play(DungeonSfx.RoomClear)
                    fxSystem.spawnRoomClearWave(shrine.x, shrine.y)
                }
            }
        }
        lootPool.update(hero.x, hero.y, dt) { kind, amount ->
            when (kind) {
                LootKind.Credits, LootKind.Relic -> {
                    val scaled = (amount * (mutator?.lootMultiplier ?: 1f)).roundToInt().coerceAtLeast(1)
                    lootCreditsCollected += scaled
                    PickupToastFormatter.toToast(kind, scaled)?.let { toasts.push(it) }
                }
                LootKind.HealthOrb -> hero.vitals.heal(amount)
                LootKind.EnergyOrb -> hero.vitals.addShield(amount)
                LootKind.VaultKey, LootKind.BossKey -> {
                    vaultKeys += amount.coerceAtLeast(1)
                    audio.play(DungeonSfx.KeyPickup)
                    PickupToastFormatter.toToast(kind, amount)?.let { toasts.push(it) }
                }
            }
        }
        val portal = exitPortal
        if (portal != null && portal.isEnteredBy(hero.x, hero.y) && ::loop.isInitialized) {
            loop.finish(victory = true)
        }
    }

    override fun onMoveStick(axisX: Float, axisY: Float) {
        if (hypot(axisX.toDouble(), axisY.toDouble()) > 0.25) playerInteracted = true
        stickX = axisX
        stickY = axisY
    }

    override fun onMoveRelease() {
        stickX = 0f
        stickY = 0f
    }

    override fun onAttackDown() {
        playerInteracted = true
        attackInput.onPress()
    }

    override fun onAttackUp() {
        attackInput.onRelease()
    }

    override fun onDashPress() {
        playerInteracted = true
        if (dash.tryDash(hero, stickX, stickY)) {
            audio.play(DungeonSfx.Dash)
            shake.trigger(ShakeProfile.LightHit)
        }
    }

    override fun onSpecialPress() {
        playerInteracted = true
        if (!hero.isAlive || !specialCooldown.consume()) return
        heroAnim.triggerAttack(0.28f)
        audio.play(DungeonSfx.SpecialCast)
        fxSystem.spawnSpecialAura(hero.x, hero.y, hero.spec.accentColor)
        shake.trigger(ShakeProfile.SpecialCast)
        when (hero.spec.id) {
            HeroId.Vanguard -> {
                val res = VanguardSpecial.cast(hero)
                swingFlashes += res.shockwave to 1f
                applyMeleeArc(res.shockwave, res.damage, res.knockbackForce)
            }
            HeroId.Shadow -> {
                val res = ShadowSpecial.cast(hero, collider)
                probeSecretWallAt(hero.x, hero.y, 44f)
                for (enemy in enemies.activeEnemies.toList()) {
                    if (enemy.isAlive && res.hitsCircle(enemy.x, enemy.y, enemy.spec.radius)) {
                        damageEnemy(enemy, res.damage, hero.aimX, hero.aimY, 220f)
                    }
                }
            }
            HeroId.Arcane -> {
                ArcaneSpecial.cast(hero, projectiles)
            }
        }
    }

    override fun onPausePress() {
        if (::pauseController.isInitialized) pauseController.toggle()
    }

    private fun performPrimaryAttack() {
        when (hero.spec.id) {
            HeroId.Vanguard -> {
                val swing = vanguardCombat.tryAttack(hero) ?: return
                heroAnim.triggerAttack()
                audio.play(DungeonSfx.AttackSlash)
                swingFlashes += swing.hitbox to 1f
                applyMeleeArc(swing.hitbox, swing.damage, swing.knockbackForce)
            }
            HeroId.Shadow -> {
                val shots = shadowCombat.tryAttack(hero, projectiles)
                if (shots.isNotEmpty()) {
                    heroAnim.triggerAttack(0.14f)
                    audio.play(DungeonSfx.DaggerThrow)
                }
            }
            HeroId.Arcane -> {
                if (arcaneCombat.tryAttack(hero, projectiles) != null) {
                    heroAnim.triggerAttack(0.18f)
                    audio.play(DungeonSfx.RuneBolt)
                }
            }
        }
    }

    private fun applyMeleeArc(hitbox: MeleeHitbox, damage: Int, knockbackForce: Float) {
        probeSecretWallAt(hitbox.originX, hitbox.originY, hitbox.radius)
        for (enemy in enemies.activeEnemies.toList()) {
            if (!enemy.isAlive) continue
            if (hitbox.overlapsCircle(enemy.x, enemy.y, enemy.spec.radius)) {
                damageEnemy(enemy, damage, enemy.x - hero.x, enemy.y - hero.y, knockbackForce)
            }
        }
    }

    private fun probeSecretWallAt(x: Float, y: Float, radius: Float) {
        val spot = secretWalls.probeStrike(x, y, radius) ?: return
        secretsFound = secretWalls.discoveredCount
        audio.play(DungeonSfx.ChestOpen)
        fxSystem.spawnChestBurst(spot.x, spot.y)
        shake.trigger(ShakeProfile.LightHit)
        lootPool.spawn(LootKind.Relic, spot.bonusCredits, spot.x, spot.y + 18f)
        toasts.push(HudToast(HudToastKind.LootPickup, amount = spot.bonusCredits, durationSeconds = 2.2f))
    }

    private fun resolveHeroProjectiles() {
        val shots = projectiles.activeProjectiles.toList()
        val liveEnemies = enemies.activeEnemies.toList()
        for (shot in shots) {
            if (!shot.active || shot.owner != ProjectileOwner.Hero) continue
            probeSecretWallAt(shot.x, shot.y, shot.radius + 14f)
            for (enemy in liveEnemies) {
                if (!enemy.isAlive || enemy.id in shot.hitEntityIds) continue
                val dist = hypot((shot.x - enemy.x).toDouble(), (shot.y - enemy.y).toDouble()).toFloat()
                if (dist <= shot.radius + enemy.spec.radius) {
                    shot.hitEntityIds += enemy.id
                    damageEnemy(enemy, shot.damage, shot.vx, shot.vy, shot.knockbackForce)
                    if (shot.remainingPierces > 0) {
                        shot.remainingPierces--
                    } else {
                        projectiles.recycle(shot)
                        break
                    }
                }
            }
        }
    }

    private fun damageEnemy(enemy: EnemyEntity, rawDamage: Int, dirX: Float, dirY: Float, knockback: Float) {
        val report = EnemyHitFeedback.applyHit(
            enemy = enemy,
            rawDamage = rawDamage,
            knockbackDirX = dirX,
            knockbackDirY = dirY,
            knockbackForce = knockback,
            physics = physics,
            rng = rng,
        )
        if (report.damageApplied > 0) {
            audio.play(DungeonSfx.EnemyHit)
            fxSystem.spawnHitSparks(enemy.x, enemy.y, report.isCritical)
            hitStopRemaining = maxOf(hitStopRemaining, report.hitStopSeconds)
            if (report.isCritical) shake.trigger(ShakeProfile.HeavyHit)
        }
        if (report.killed) {
            enemiesDefeated++
            combo.registerKill()
            specialCooldown.onEnemyKilled()
            val drops = LootTable.rollEnemyDrops(enemy.kind, config.levelId, rng)
            for (drop in drops) {
                lootPool.spawn(drop.kind, drop.amount, enemy.x, enemy.y)
            }
            if (enemy === activeBoss) {
                activeBoss = null
                bossPhaseController = null
                exitPortal?.unlock()
                exitPortalLight?.setUnlocked(true)
            }
            physics.unregisterActor(enemy.id)
            bruiserAis.remove(enemy.id)
            cultistAis.remove(enemy.id)
            runnerAis.remove(enemy.id)
            golemAis.remove(enemy.id)
            wardenAis.remove(enemy.id)
            enemies.recycle(enemy)
        }
    }

    private fun updateEnemies(dt: Float) {
        val speedScale = difficulty.enemySpeedMultiplier * (mutator?.enemySpeedMultiplier ?: 1f)
        val enemyDt = dt * speedScale
        val dmgScale = difficulty.enemyDamageMultiplier

        for (enemy in enemies.activeEnemies.toList()) {
            if (!enemy.isAlive) continue
            if (enemy.hitFlashRemaining > 0f) {
                enemy.hitFlashRemaining = (enemy.hitFlashRemaining - dt).coerceAtLeast(0f)
            }
            enemy.setPosition(enemy.node.x, enemy.node.y)
            when (enemy.kind) {
                EnemyKind.Bruiser -> {
                    val ai = bruiserAis.getOrPut(enemy.id) { BruiserAi() }
                    val dmg = ai.update(enemy, hero, walkGrid, collider, enemyDt)
                    if (dmg > 0) onHeroDamaged((dmg * dmgScale).roundToInt())
                }
                EnemyKind.Cultist -> {
                    val ai = cultistAis.getOrPut(enemy.id) { CultistAi() }
                    ai.update(enemy, hero, floor.blueprint, walkGrid, collider, projectiles, enemyDt)
                }
                EnemyKind.Runner -> {
                    val ai = runnerAis.getOrPut(enemy.id) { RunnerAi() }
                    val dmg = ai.update(enemy, hero, walkGrid, collider, enemyDt)
                    if (dmg > 0) onHeroDamaged((dmg * dmgScale).roundToInt())
                }
                EnemyKind.Golem -> {
                    val ai = golemAis.getOrPut(enemy.id) { GolemAi() }
                    val slam = ai.update(enemy, hero, walkGrid, collider, enemyDt)
                    if (slam != null) {
                        shake.trigger(ShakeProfile.BossSlam)
                        val d = hypot((hero.x - slam.centerX).toDouble(), (hero.y - slam.centerY).toDouble()).toFloat()
                        if (d <= slam.radius + hero.radius) onHeroDamaged((slam.damage * dmgScale).roundToInt())
                    }
                }
                EnemyKind.Warden -> {
                    val ai = wardenAis.getOrPut(enemy.id) { WardenAi() }
                    ai.update(enemy, hero, floor.blueprint, walkGrid, collider, projectiles, enemyDt)
                }
                EnemyKind.Boss -> {
                    updateBossEnemy(enemy, enemyDt)
                }
            }
        }
    }

    private fun updateBossEnemy(boss: EnemyEntity, dt: Float) {
        val ai = wardenAis.getOrPut(boss.id) { WardenAi() }
        ai.update(boss, hero, floor.blueprint, walkGrid, collider, projectiles, dt * 0.55f)
        val controller = bossPhaseController ?: return
        val hpFrac = boss.hp.toFloat() / bossMaxHp.coerceAtLeast(1)
        if (!controller.update(hpFrac, dt)) return

        val roomBounds = transitions.roomWorldBounds(transitions.activeRoomId)
        val result = when (controller.spec.id) {
            BossId.CryptLord -> BossPatternsA.executeCryptLord(boss, hero, controller.phase, controller.patternCycleIndex, projectiles)
            BossId.SporeMatriarch -> BossPatternsA.executeSporeMatriarch(boss, hero, controller.phase, controller.patternCycleIndex, projectiles)
            BossId.ForgeColossus -> BossPatternsA.executeForgeColossus(boss, controller.phase, controller.patternCycleIndex, projectiles)
            BossId.FrostLich -> BossPatternsB.executeFrostLich(boss, hero, controller.phase, controller.patternCycleIndex, projectiles)
            BossId.VoidArchon -> BossPatternsB.executeVoidArchon(boss, hero, roomBounds, controller.phase, controller.patternCycleIndex, projectiles)
        }
        if (result.shockwaveRadius > 0f) {
            shake.trigger(ShakeProfile.BossSlam)
            val d = hypot((hero.x - boss.x).toDouble(), (hero.y - boss.y).toDouble()).toFloat()
            if (d <= result.shockwaveRadius + hero.radius) {
                onHeroDamaged((result.shockwaveDamage * difficulty.enemyDamageMultiplier).roundToInt())
            }
        }
        for (summonKind in result.summonsRequested) {
            if (enemies.activeEnemies.size < 12) {
                val sx = (boss.x + (rng.nextFloat() * 120f - 60f)).coerceIn(roomBounds.left + 48f, roomBounds.right - 48f)
                val sy = (boss.y + (rng.nextFloat() * 120f - 60f)).coerceIn(roomBounds.top + 48f, roomBounds.bottom - 48f)
                val minion = enemies.spawn(summonKind, sx, sy, LevelDifficultyScaler.forLevel(config.levelId).hpMultiplier)
                physics.registerActor(minion.id, minion.node, minion.spec.radius * 2f, minion.spec.mass)
            }
        }
    }

    private fun onHeroDamaged(amount: Int) {
        if (hero.vitals.takeDamage(amount) > 0) {
            onHeroDamagedAlreadyApplied()
        }
    }

    private fun onHeroDamagedAlreadyApplied() {
        heroAnim.triggerHurt()
        audio.play(DungeonSfx.HeroHurt)
        shake.trigger(ShakeProfile.HeavyHit)
        if (!hero.isAlive && ::loop.isInitialized) {
            loop.finish(victory = false)
        }
    }

    private fun checkRoomClear() {
        val roomId = transitions.activeRoomId
        if (!currentRoomLocked) return
        if (enemies.activeEnemies.none { it.isAlive }) {
            currentRoomLocked = false
            clearedRooms += roomId
            doors.releaseCombatSeal(roomId)
            audio.play(DungeonSfx.RoomClear)
            fxSystem.spawnRoomClearWave(hero.x, hero.y)
            toasts.push(HudToast(HudToastKind.RoomClear))
            val room = graph.room(roomId)
            if (room?.grantsVaultKey == true) {
                vaultKeys++
                audio.play(DungeonSfx.KeyPickup)
                toasts.push(HudToast(HudToastKind.KeyFound, amount = 1))
            }
            if (room?.kind == RoomKind.Boss && ::loop.isInitialized) {
                loop.finish(victory = true)
            }
        }
    }

    private fun checkDoorCrossing() {
        val outcome = triggers.evaluate(transitions.activeRoomId, hero.x, hero.y)
        when (outcome) {
            is DoorTriggerOutcome.Crossed -> {
                val entry = transitions.entryPoint(outcome.targetRoomId, outcome.direction)
                hero.setPosition(entry.x, entry.y)
                transitions.enterRoom(outcome.targetRoomId)
            }
            is DoorTriggerOutcome.BlockedByKey -> {
                if (vaultKeys > 0 && doors.unlockWithKey(transitions.activeRoomId, outcome.targetRoomId)) {
                    vaultKeys--
                    audio.play(DungeonSfx.DoorUnlock)
                    toasts.push(HudToast(HudToastKind.RoomClear))
                } else {
                    toasts.push(HudToast(HudToastKind.DoorLocked))
                }
            }
            else -> Unit
        }
    }

    private fun onEnteredRoom(roomId: Int) {
        visibility.visitRoom(roomId)
        val room = graph.room(roomId) ?: return
        if (room.grantsVaultKey && !room.kind.isHostile && roomId !in clearedRooms && room.kind != RoomKind.Treasure) {
            vaultKeys++
            clearedRooms += roomId
            audio.play(DungeonSfx.KeyPickup)
            toasts.push(HudToast(HudToastKind.KeyFound, amount = 1))
        }
        if (room.kind.isHostile && roomId !in spawnedRooms) {
            spawnedRooms += roomId
            currentRoomLocked = true
            doors.sealForCombat(roomId)
            val bounds = transitions.roomWorldBounds(roomId)
            val hpScale = LevelDifficultyScaler.forLevel(config.levelId).hpMultiplier * difficulty.enemyHpMultiplier
            if (room.kind == RoomKind.Boss) {
                audio.play(DungeonSfx.BossRoar)
                toasts.push(HudToast(HudToastKind.BossIncoming))
                val bossSpec = BossCatalog.spec(levelSpec.bossId)
                val boss = enemies.spawn(EnemyKind.Boss, bounds.centerX, bounds.centerY, hpScale)
                boss.hp = (bossSpec.maxHp * hpScale).roundToInt().coerceAtLeast(100)
                boss.shield = (bossSpec.maxShield * hpScale).roundToInt().coerceAtLeast(0)
                bossMaxHp = boss.hp
                bossMaxShield = boss.shield.coerceAtLeast(1)
                activeBoss = boss
                bossPhaseController = BossPhaseController(bossSpec) {
                    audio.play(DungeonSfx.BossRoar)
                    shake.trigger(ShakeProfile.BossSlam)
                }
                physics.registerActor(boss.id, boss.node, boss.spec.radius * 2f, boss.spec.mass)
                return
            }
            val waves = SpawnTable.wavesForRoom(config.levelId, room.kind, config.seed + roomId)
            val wave = waves.firstOrNull() ?: return
            val allKinds = ArrayList(wave.enemies)
            repeat(difficulty.extraElitesPerRoom) {
                allKinds += EnemyKind.Warden
            }
            allKinds.forEachIndexed { idx, kind ->
                val colFrac = 0.25f + (idx % 3) * 0.25f
                val rowFrac = 0.25f + ((idx / 3) % 3) * 0.25f
                val sx = bounds.left + bounds.width * colFrac
                val sy = bounds.top + bounds.height * rowFrac
                val enemy = enemies.spawn(kind, sx, sy, wave.hpScale * difficulty.enemyHpMultiplier)
                physics.registerActor(enemy.id, enemy.node, enemy.spec.radius * 2f, enemy.spec.mass)
            }
        }
    }

    private fun collectTelegraphs(): List<GroundTelegraph> {
        val list = ArrayList<GroundTelegraph>()
        for (enemy in enemies.activeEnemies) {
            if (!enemy.isAlive) continue
            val golemAi = golemAis[enemy.id]
            if (golemAi != null && golemAi.isTelegraphing) {
                list += GroundTelegraph(enemy.x, enemy.y, golemAi.slamRadius, golemAi.brain.windupProgress)
            }
            val wardenAi = wardenAis[enemy.id]
            if (wardenAi != null && wardenAi.brain.phase == EnemyAiPhase.Windup) {
                list += GroundTelegraph(enemy.x, enemy.y, 64f, wardenAi.brain.windupProgress)
            }
        }
        return list
    }
}
