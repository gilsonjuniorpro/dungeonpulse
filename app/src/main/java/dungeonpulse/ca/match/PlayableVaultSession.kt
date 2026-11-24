package dungeonpulse.ca.match

import dungeonpulse.ca.dungeon.BiomeParallaxBackdrop
import dungeonpulse.ca.dungeon.CombatCameraShake
import dungeonpulse.ca.dungeon.CorridorStitcher
import dungeonpulse.ca.dungeon.DoorController
import dungeonpulse.ca.dungeon.DoorTriggerOutcome
import dungeonpulse.ca.dungeon.DoorTriggerSystem
import dungeonpulse.ca.dungeon.DungeonCameraRig
import dungeonpulse.ca.dungeon.DungeonFloorBuilder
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
import dungeonpulse.ca.gameplay.BruiserAi
import dungeonpulse.ca.gameplay.ComboTracker
import dungeonpulse.ca.gameplay.CultistAi
import dungeonpulse.ca.gameplay.DashController
import dungeonpulse.ca.gameplay.EnemyAiPhase
import dungeonpulse.ca.gameplay.EnemyEntity
import dungeonpulse.ca.gameplay.EnemyHitFeedback
import dungeonpulse.ca.gameplay.EnemyPool
import dungeonpulse.ca.gameplay.EnemyProjectileResolver
import dungeonpulse.ca.gameplay.EnemySeparation
import dungeonpulse.ca.gameplay.GolemAi
import dungeonpulse.ca.gameplay.HeroAnimationState
import dungeonpulse.ca.gameplay.HeroMovementController
import dungeonpulse.ca.gameplay.HeroState
import dungeonpulse.ca.gameplay.KnockbackPhysics
import dungeonpulse.ca.gameplay.MeleeHitbox
import dungeonpulse.ca.gameplay.ProjectileOwner
import dungeonpulse.ca.gameplay.ProjectilePool
import dungeonpulse.ca.gameplay.RunnerAi
import dungeonpulse.ca.gameplay.ShadowCombat
import dungeonpulse.ca.gameplay.ShadowSpecial
import dungeonpulse.ca.gameplay.SpawnTable
import dungeonpulse.ca.gameplay.SpecialCooldownTracker
import dungeonpulse.ca.gameplay.VanguardCombat
import dungeonpulse.ca.gameplay.VanguardSpecial
import dungeonpulse.ca.gameplay.WardenAi
import dungeonpulse.ca.model.EnemyKind
import dungeonpulse.ca.model.HeroId
import dungeonpulse.ca.model.RoomKind
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node
import dungeonpulse.ca.pulse.world.Overlay
import dungeonpulse.ca.pulse.world.Stage
import dungeonpulse.ca.util.DungeonSeed
import kotlin.math.hypot

/**
 * Renders live pooled enemies, projectiles, and brief melee slash arcs on the Pulse stage.
 */
class VaultEntitiesNode(
    private val enemies: EnemyPool,
    private val projectiles: ProjectilePool,
    private val activeSwings: () -> List<Pair<MeleeHitbox, Float>>,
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
    private val slashColor = RgbaColor(0.725f, 0.545f, 0.298f, 0.45f)

    init {
        zIndex = 9
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        // Active melee slash highlights
        for ((swing, alpha) in activeSwings()) {
            drawContext.setColor(RgbaColor(slashColor.red, slashColor.green, slashColor.blue, alpha * 0.45f))
            drawContext.fillCircle(swing.originX, swing.originY, swing.radius * 0.72f)
        }

        // Enemies with contact shadow and hit-flash
        for (enemy in enemies.activeEnemies) {
            if (!enemy.isAlive) continue
            val r = enemy.spec.radius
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

        // Active hero and enemy projectiles
        for (shot in projectiles.activeProjectiles) {
            if (!shot.active) continue
            drawContext.setColor(if (shot.owner == ProjectileOwner.Hero) heroShotColor else enemyShotColor)
            drawContext.fillCircle(shot.x, shot.y, shot.radius)
        }
    }
}

/**
 * Playable GL-thread dungeon session wiring floor generation, A* enemy AI, hero combat,
 * PointLight torches, smooth camera follow, and overlay HUD controls.
 */
class PlayableVaultSession(
    val config: DungeonLaunchConfig,
) : DungeonChromeListener {
    val graph: RoomGraph = DungeonFloorBuilder.build(
        seed = config.seed,
        roomCount = 6 + (config.levelId % 4),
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

    private val startCell = floor.roomCenterCell(graph.startRoom!!.id)
    val hero: HeroState = HeroState.create(
        heroId = HeroId.fromWireId(config.heroId),
        startX = (startCell.column + 0.5f) * DungeonPlayfield.TILE_SIZE,
        startY = (startCell.row + 0.5f) * DungeonPlayfield.TILE_SIZE,
    )
    val heroAnim: HeroAnimationState = HeroAnimationState()
    val movement: HeroMovementController = HeroMovementController()
    val dash: DashController = DashController()
    val attackInput: AttackInputController = AttackInputController()
    val specialCooldown: SpecialCooldownTracker = SpecialCooldownTracker(hero.spec.specialCooldownSeconds)
    val combo: ComboTracker = ComboTracker()
    val toasts: HudToastQueue = HudToastQueue()
    val projectiles: ProjectilePool = ProjectilePool(64)
    val enemies: EnemyPool = EnemyPool(32)
    val physics: KnockbackPhysics = KnockbackPhysics(roomBounds = floorWorldBounds)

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
    private var vaultKeys: Int = 0
    private var currentRoomLocked: Boolean = false
    private var hitStopRemaining: Float = 0f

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
        cameraRig.follow(hero.node)
        cameraRig.snapTo(hero.x, hero.y)
    }

    /** Attaches stage visuals, lights, overlay controls, and returns the playable [Stage]. */
    fun buildStage(overlay: Overlay): Stage {
        loop = DungeonLoop(
            config = config,
            onStep = { dt, _ -> step(dt) },
        )
        pauseController = PauseController(loop)
        chrome = DungeonChrome(overlay, listener = this)
        overlay += JoystickHudNode(chrome.joystick)
        overlay += ActionButtonsHudNode(
            chrome = chrome,
            dashReadyFraction = {
                val cd = hero.spec.dashCooldownSeconds.coerceAtLeast(0.01f)
                (1f - dash.cooldownSeconds / cd).coerceIn(0f, 1f)
            },
            specialReadyFraction = { specialCooldown.readyFraction },
        )
        overlay += VitalsHudNode(hero.vitals)
        overlay += KeyCounterHudNode(readVaultKeys = { vaultKeys })
        overlay += MinimapHudNode {
            MinimapModel.buildSnapshot(graph, visibility, doors, clearedRooms)
        }

        val stage = Stage()
        stage += BiomeParallaxBackdrop()
        stage += TileMapRenderer(
            blueprint = floor.blueprint,
            tileSize = DungeonPlayfield.TILE_SIZE,
            isDoorOpen = { _, _ -> !currentRoomLocked },
        )
        stage += TelegraphIndicatorNode { collectTelegraphs() }
        stage += VaultEntitiesNode(enemies, projectiles) { swingFlashes }
        hero.node += HeroSpriteNode(hero, heroAnim)
        stage += hero.node
        stage += TorchLightRig(floor.blueprint, DungeonPlayfield.TILE_SIZE)
        stage.sortByZIndex()
        return stage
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

        // Decay melee flash arcs
        for (i in swingFlashes.size - 1 downTo 0) {
            val (box, remaining) = swingFlashes[i]
            val next = remaining - dt * 5f
            if (next <= 0f) swingFlashes.removeAt(i) else swingFlashes[i] = box to next
        }

        // Hero movement or dash
        val dashMove = dash.update(hero, collider, dt)
        if (dashMove == null) {
            movement.step(hero, stickX, stickY, collider, dt)
        }
        heroAnim.update(hero, dash.isDashing, dt)

        // Sustained primary attack
        if (attackInput.shouldFireAndConsumeBuffer()) {
            performPrimaryAttack()
        }

        // Projectiles & collisions
        projectiles.update(dt, floor.blueprint, DungeonPlayfield.TILE_SIZE)
        resolveHeroProjectiles()
        val heroShotDamage = EnemyProjectileResolver.resolveHits(hero, projectiles)
        if (heroShotDamage > 0) {
            heroAnim.triggerHurt()
            shake.trigger(ShakeProfile.LightHit)
        }

        // Enemy AI updates
        updateEnemies(dt)
        EnemySeparation.resolve(enemies.activeEnemies, collider, dt)

        // Check room clear & door crossing
        checkRoomClear()
        checkDoorCrossing()
        cameraRig.update(dt)
    }

    override fun onMoveStick(axisX: Float, axisY: Float) {
        stickX = axisX
        stickY = axisY
    }

    override fun onMoveRelease() {
        stickX = 0f
        stickY = 0f
    }

    override fun onAttackDown() {
        attackInput.onPress()
    }

    override fun onAttackUp() {
        attackInput.onRelease()
    }

    override fun onDashPress() {
        if (dash.tryDash(hero, stickX, stickY)) {
            shake.trigger(ShakeProfile.LightHit)
        }
    }

    override fun onSpecialPress() {
        if (!hero.isAlive || !specialCooldown.consume()) return
        heroAnim.triggerAttack(0.28f)
        shake.trigger(ShakeProfile.SpecialCast)
        when (hero.spec.id) {
            HeroId.Vanguard -> {
                val res = VanguardSpecial.cast(hero)
                swingFlashes += res.shockwave to 1f
                applyMeleeArc(res.shockwave, res.damage, res.knockbackForce)
            }
            HeroId.Shadow -> {
                val res = ShadowSpecial.cast(hero, collider)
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
        pauseController.toggle()
    }

    private fun performPrimaryAttack() {
        when (hero.spec.id) {
            HeroId.Vanguard -> {
                val swing = vanguardCombat.tryAttack(hero) ?: return
                heroAnim.triggerAttack()
                swingFlashes += swing.hitbox to 1f
                applyMeleeArc(swing.hitbox, swing.damage, swing.knockbackForce)
            }
            HeroId.Shadow -> {
                val shots = shadowCombat.tryAttack(hero, projectiles)
                if (shots.isNotEmpty()) heroAnim.triggerAttack(0.14f)
            }
            HeroId.Arcane -> {
                if (arcaneCombat.tryAttack(hero, projectiles) != null) heroAnim.triggerAttack(0.18f)
            }
        }
    }

    private fun applyMeleeArc(hitbox: MeleeHitbox, damage: Int, knockbackForce: Float) {
        for (enemy in enemies.activeEnemies.toList()) {
            if (!enemy.isAlive) continue
            if (hitbox.overlapsCircle(enemy.x, enemy.y, enemy.spec.radius)) {
                damageEnemy(enemy, damage, enemy.x - hero.x, enemy.y - hero.y, knockbackForce)
            }
        }
    }

    private fun resolveHeroProjectiles() {
        val shots = projectiles.activeProjectiles.toList()
        val liveEnemies = enemies.activeEnemies.toList()
        for (shot in shots) {
            if (!shot.active || shot.owner != ProjectileOwner.Hero) continue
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
            hitStopRemaining = maxOf(hitStopRemaining, report.hitStopSeconds)
            if (report.isCritical) shake.trigger(ShakeProfile.HeavyHit)
        }
        if (report.killed) {
            combo.registerKill()
            specialCooldown.onEnemyKilled()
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
        for (enemy in enemies.activeEnemies.toList()) {
            if (!enemy.isAlive) continue
            if (enemy.hitFlashRemaining > 0f) {
                enemy.hitFlashRemaining = (enemy.hitFlashRemaining - dt).coerceAtLeast(0f)
            }
            // Sync knockback node back into enemy coords
            enemy.setPosition(enemy.node.x, enemy.node.y)
            when (enemy.kind) {
                EnemyKind.Bruiser -> {
                    val ai = bruiserAis.getOrPut(enemy.id) { BruiserAi() }
                    val dmg = ai.update(enemy, hero, walkGrid, collider, dt)
                    if (dmg > 0) onHeroDamaged(dmg)
                }
                EnemyKind.Cultist -> {
                    val ai = cultistAis.getOrPut(enemy.id) { CultistAi() }
                    ai.update(enemy, hero, floor.blueprint, walkGrid, collider, projectiles, dt)
                }
                EnemyKind.Runner -> {
                    val ai = runnerAis.getOrPut(enemy.id) { RunnerAi() }
                    val dmg = ai.update(enemy, hero, walkGrid, collider, dt)
                    if (dmg > 0) onHeroDamaged(dmg)
                }
                EnemyKind.Golem -> {
                    val ai = golemAis.getOrPut(enemy.id) { GolemAi() }
                    val slam = ai.update(enemy, hero, walkGrid, collider, dt)
                    if (slam != null) {
                        shake.trigger(ShakeProfile.BossSlam)
                        val d = hypot((hero.x - slam.centerX).toDouble(), (hero.y - slam.centerY).toDouble()).toFloat()
                        if (d <= slam.radius + hero.radius) onHeroDamaged(slam.damage)
                    }
                }
                EnemyKind.Warden, EnemyKind.Boss -> {
                    val ai = wardenAis.getOrPut(enemy.id) { WardenAi() }
                    ai.update(enemy, hero, floor.blueprint, walkGrid, collider, projectiles, dt)
                }
            }
        }
    }

    private fun onHeroDamaged(amount: Int) {
        if (hero.vitals.takeDamage(amount) > 0) {
            heroAnim.triggerHurt()
            shake.trigger(ShakeProfile.HeavyHit)
            if (!hero.isAlive) {
                loop.finish(victory = false)
            }
        }
    }

    private fun checkRoomClear() {
        val roomId = transitions.activeRoomId
        if (!currentRoomLocked) return
        if (enemies.activeEnemies.none { it.isAlive }) {
            currentRoomLocked = false
            clearedRooms += roomId
            doors.releaseCombatSeal(roomId)
            toasts.push(HudToast(HudToastKind.RoomClear))
            val room = graph.room(roomId)
            if (room?.grantsVaultKey == true) {
                vaultKeys++
                toasts.push(HudToast(HudToastKind.KeyFound, amount = 1))
            }
            if (room?.kind == RoomKind.Boss) {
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
        if (room.grantsVaultKey && !room.kind.isHostile && roomId !in clearedRooms) {
            vaultKeys++
            clearedRooms += roomId
            toasts.push(HudToast(HudToastKind.KeyFound, amount = 1))
        }
        if (room.kind.isHostile && roomId !in spawnedRooms) {
            spawnedRooms += roomId
            currentRoomLocked = true
            doors.sealForCombat(roomId)
            val waves = SpawnTable.wavesForRoom(config.levelId, room.kind, config.seed + roomId)
            val wave = waves.firstOrNull() ?: return
            val bounds = transitions.roomWorldBounds(roomId)
            wave.enemies.forEachIndexed { idx, kind ->
                val colFrac = 0.25f + (idx % 3) * 0.25f
                val rowFrac = 0.25f + ((idx / 3) % 3) * 0.25f
                val sx = bounds.left + bounds.width * colFrac
                val sy = bounds.top + bounds.height * rowFrac
                val enemy = enemies.spawn(kind, sx, sy, wave.hpScale)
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
