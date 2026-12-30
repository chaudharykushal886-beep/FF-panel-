package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.audio.SoundEvent
import com.example.game.model.GameCatalog
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.GameWeapon
import com.example.game.model.GlooSkin
import com.example.game.model.GunSkin
import com.example.game.model.RoomConfig
import com.example.game.model.VehicleType
import com.example.game.model.WeaponClass
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class BattleEngine(
  val mode: GameMode,
  val map: GameMap,
  private val humanName: String,
  private val primaryWeaponId: String,
  private val secondaryWeaponId: String,
  private val humanGunSkin: GunSkin,
  private val humanGlooSkin: GlooSkin,
  private val customRoom: RoomConfig? = null,
) {
  private val worldSize = if (mode == GameMode.BATTLE_ROYALE) 2200f else 1320f
  private val humanId = "player_human"
  private var wallCounter = 0
  private var grenadeCounter = 0
  private var airdropCounter = 0
  private val botNames =
    listOf(
      "KiranOP", "BishalX", "SumanFF", "RoshanPro", "Dipesh99", "AayushZ",
      "NabinX", "PratikBR", "SagarYT", "Rabin07", "AnishGG", "ManishHD",
      "SujalPRO", "BibekX", "RameshOP", "TikaShot",
    )

  var state: GameWorldState = createInitialWorld(round = 1, squadWon = 0, enemyWon = 0, totalDamage = 0)
    private set

  private fun createInitialWorld(
    round: Int,
    squadWon: Int,
    enemyWon: Int,
    totalDamage: Int,
  ): GameWorldState {
    val buildings = generateBuildings()
    val trees = generateTrees(buildings)
    val startingHp = customRoom?.startingHp ?: 200
    val glooCount = customRoom?.glooPerPlayer ?: 5
    val actors = mutableListOf<PlayerActor>()
    val primaryW = GameCatalog.weaponById(primaryWeaponId)

    val planeActive = mode == GameMode.BATTLE_ROYALE
    val planeState =
      DropPlaneState(
        active = planeActive,
        x = 180f,
        y = worldSize * 0.44f,
        vx = 250f,
        vy = 28f,
        angleRad = atan2(28f, 250f),
      )

    if (mode == GameMode.BATTLE_ROYALE) {
      val center = worldSize / 2f
      actors.add(
        PlayerActor(
          id = humanId,
          name = humanName,
          teamId = 0,
          isHuman = true,
          x = planeState.x,
          y = planeState.y,
          angleRad = 0f,
          hp = startingHp,
          maxHp = startingHp,
          vest = 60,
          primaryWeaponId = primaryWeaponId,
          secondaryWeaponId = secondaryWeaponId,
          ammoInMag = primaryW.magSize,
          glooWalls = glooCount,
          medkits = 2,
          grenades = 2,
          gunSkin = humanGunSkin,
          glooSkin = humanGlooSkin,
        )
      )
      for (i in 0 until 15) {
        val ang = (i / 15f) * 2f * PI.toFloat() + Random.nextFloat() * 0.25f
        val dist = 360f + Random.nextFloat() * (worldSize * 0.36f)
        val pt = findSafePoint(center + cos(ang) * dist, center + sin(ang) * dist, buildings, 26f)
        val botWeapon = GameCatalog.weapons[i % GameCatalog.weapons.size]
        actors.add(
          PlayerActor(
            id = "bot_$i",
            name = botNames[i % botNames.size],
            teamId = i + 1,
            isHuman = false,
            x = pt.x,
            y = pt.y,
            angleRad = ang + PI.toFloat(),
            hp = if (startingHp > 200) startingHp - 40 else 155,
            maxHp = if (startingHp > 200) startingHp - 40 else 155,
            vest = 35,
            primaryWeaponId = botWeapon.id,
            secondaryWeaponId = "mp40",
            ammoInMag = botWeapon.magSize,
            glooWalls = 2,
            medkits = 1,
            grenades = 1,
            gunSkin = GameCatalog.gunSkins[(i + 1) % GameCatalog.gunSkins.size],
            glooSkin = GameCatalog.glooSkins[i % GameCatalog.glooSkins.size],
          )
        )
      }
    } else {
      for (i in 0 until 4) {
        val pt = findSafePoint(200f + (i % 2) * 70f, 360f + i * 165f, buildings, 24f)
        val isPlayer = i == 1
        val wId = if (isPlayer) primaryWeaponId else listOf("scar", "ump", "m1887", "ak47")[i]
        val w = GameCatalog.weaponById(wId)
        actors.add(
          PlayerActor(
            id = if (isPlayer) humanId else "ally_$i",
            name = if (isPlayer) humanName else botNames[i],
            teamId = 0,
            isHuman = isPlayer,
            x = pt.x,
            y = pt.y,
            angleRad = 0f,
            hp = startingHp,
            maxHp = startingHp,
            vest = 75,
            primaryWeaponId = wId,
            secondaryWeaponId = if (isPlayer) secondaryWeaponId else "mp40",
            ammoInMag = w.magSize,
            glooWalls = glooCount,
            medkits = 2,
            grenades = 2,
            gunSkin = if (isPlayer) humanGunSkin else GameCatalog.gunSkins[(i + 2) % GameCatalog.gunSkins.size],
            glooSkin = if (isPlayer) humanGlooSkin else GameCatalog.glooSkins[i % GameCatalog.glooSkins.size],
          )
        )
      }
      for (i in 0 until 4) {
        val pt = findSafePoint(worldSize - 200f - (i % 2) * 70f, 360f + i * 165f, buildings, 24f)
        val wId = listOf("groza", "mp40", "m4a1", "woodpecker")[i]
        val w = GameCatalog.weaponById(wId)
        actors.add(
          PlayerActor(
            id = "enemy_$i",
            name = botNames[i + 6],
            teamId = 1,
            isHuman = false,
            x = pt.x,
            y = pt.y,
            angleRad = PI.toFloat(),
            hp = 175,
            maxHp = 175,
            vest = 50,
            primaryWeaponId = wId,
            secondaryWeaponId = "ump",
            ammoInMag = w.magSize,
            glooWalls = 2,
            medkits = 1,
            grenades = 1,
            gunSkin = GameCatalog.gunSkins[(i + 3) % GameCatalog.gunSkins.size],
            glooSkin = GameCatalog.glooSkins[(i + 1) % GameCatalog.glooSkins.size],
          )
        )
      }
    }

    val vehicles =
      if (mode == GameMode.BATTLE_ROYALE) {
        listOf(
          VehicleEntity("veh_1", VehicleType.COUPE, worldSize * 0.5f + 160f, worldSize * 0.5f - 80f, 0.3f),
          VehicleEntity("veh_2", VehicleType.BUGGY, worldSize * 0.33f, worldSize * 0.45f, 1.2f),
          VehicleEntity("veh_3", VehicleType.SUV, worldSize * 0.68f, worldSize * 0.62f, 2.4f),
          VehicleEntity("veh_4", VehicleType.COUPE, worldSize * 0.45f, worldSize * 0.72f, 0.0f),
          VehicleEntity("veh_5", VehicleType.BUGGY, worldSize * 0.62f, worldSize * 0.28f, -0.7f),
          VehicleEntity("veh_6", VehicleType.SUV, worldSize * 0.25f, worldSize * 0.72f, 0.8f),
        ).map { v ->
          val p = findSafePoint(v.x, v.y, buildings, 48f)
          v.copy(x = p.x, y = p.y)
        }
      } else {
        listOf(
          VehicleEntity("veh_cs_1", VehicleType.BUGGY, worldSize * 0.5f, 240f, 0f),
          VehicleEntity("veh_cs_2", VehicleType.COUPE, worldSize * 0.5f, worldSize - 240f, PI.toFloat()),
        )
      }

    val human = actors.first { it.isHuman }
    return GameWorldState(
      mode = mode,
      map = map,
      worldSize = worldSize,
      actors = actors,
      vehicles = vehicles,
      glooWalls = emptyList(),
      lootCrates = generateLoot(buildings),
      airdrops = emptyList(),
      grenades = emptyList(),
      explosions = emptyList(),
      bullets = emptyList(),
      popups = emptyList(),
      particles = emptyList(),
      buildings = buildings,
      trees = trees,
      killFeed = emptyList(),
      dropPhase = if (planeActive) DropPhase.IN_PLANE else DropPhase.GROUNDED,
      parachuteAltitude = if (planeActive) 1f else 0f,
      dropPlane = planeState,
      airdropTimerSec = 14f,
      zoneCenterX = worldSize / 2f,
      zoneCenterY = worldSize / 2f,
      zoneRadius = worldSize * 0.62f,
      nextZoneRadius = worldSize * 0.36f,
      zoneTimerSec = if (mode == GameMode.BATTLE_ROYALE) 18f else 45f,
      zonePhase = 1,
      lockedTargetId = null,
      nearbyVehicleId = null,
      nearbyKnockedAllyId = null,
      hitMarkerTimer = 0f,
      hitMarkerHeadshot = false,
      killstreakCount = 0,
      killstreakTimer = 0f,
      killstreakText = null,
      cameraX = human.x,
      cameraY = human.y,
      screenShake = 0f,
      humanDamageDealt = totalDamage,
      roundNumber = round,
      squadRoundsWon = squadWon,
      enemyRoundsWon = enemyWon,
      roundBannerText = if (mode == GameMode.CLASSIC_SQUAD) "ROUND $round • FIGHT!" else "TAP JUMP TO DROP!",
      roundBannerTimer = 2.6f,
      matchResult = null,
      tickCounter = 0L,
    )
  }

  private fun generateBuildings(): List<BuildingRect> {
    val s = worldSize
    return if (mode == GameMode.BATTLE_ROYALE) {
      listOf(
        BuildingRect(s * 0.22f, s * 0.22f, 170f, 110f, 0),
        BuildingRect(s * 0.44f, s * 0.19f, 140f, 95f, 1),
        BuildingRect(s * 0.68f, s * 0.22f, 180f, 120f, 2),
        BuildingRect(s * 0.18f, s * 0.50f, 120f, 150f, 1),
        BuildingRect(s * 0.46f, s * 0.44f, 120f, 88f, 0),
        BuildingRect(s * 0.72f, s * 0.48f, 150f, 130f, 2),
        BuildingRect(s * 0.28f, s * 0.74f, 175f, 105f, 2),
        BuildingRect(s * 0.58f, s * 0.74f, 160f, 110f, 0),
      )
    } else {
      listOf(
        BuildingRect(s * 0.34f, s * 0.30f, 90f, 135f, 0),
        BuildingRect(s * 0.34f, s * 0.60f, 90f, 135f, 1),
        BuildingRect(s * 0.58f, s * 0.30f, 90f, 135f, 1),
        BuildingRect(s * 0.58f, s * 0.60f, 90f, 135f, 0),
        BuildingRect(s * 0.46f, s * 0.46f, 100f, 88f, 2),
      )
    }
  }

  private fun generateTrees(buildings: List<BuildingRect>): List<TreeProp> {
    val count = if (mode == GameMode.BATTLE_ROYALE) 34 else 14
    val list = mutableListOf<TreeProp>()
    repeat(count) {
      val x = 90f + Random.nextFloat() * (worldSize - 180f)
      val y = 90f + Random.nextFloat() * (worldSize - 180f)
      val r = 20f + Random.nextFloat() * 14f
      if (buildings.none { x in (it.x - 42f)..(it.x + it.w + 42f) && y in (it.y - 42f)..(it.y + it.h + 42f) }) {
        list.add(TreeProp(x, y, r))
      }
    }
    return list
  }

  private fun generateLoot(buildings: List<BuildingRect>): List<LootCrate> {
    val count = if (mode == GameMode.BATTLE_ROYALE) 20 else 8
    val rareWeapons = listOf("groza", "awm", "m1887", "woodpecker", "mp40", "ak47")
    return List(count) { i ->
      val pt = findSafePoint(180f + Random.nextFloat() * (worldSize - 360f), 180f + Random.nextFloat() * (worldSize - 360f), buildings, 34f)
      when (i % 5) {
        0 -> LootCrate("loot_$i", pt.x, pt.y, LootKind.MEDKIT, label = "+MED")
        1 -> LootCrate("loot_$i", pt.x, pt.y, LootKind.GLOO, label = "+2 GLOO")
        2 -> LootCrate("loot_$i", pt.x, pt.y, LootKind.VEST, label = "+VEST")
        3 -> LootCrate("loot_$i", pt.x, pt.y, LootKind.GRENADE, label = "+GRN")
        else -> {
          val wid = rareWeapons[i % rareWeapons.size]
          LootCrate("loot_$i", pt.x, pt.y, LootKind.WEAPON, weaponId = wid, label = GameCatalog.weaponById(wid).name)
        }
      }
    }
  }

  private fun findSafePoint(rawX: Float, rawY: Float, buildings: List<BuildingRect>, pad: Float): Vec2 {
    var x = rawX.coerceIn(90f, worldSize - 90f)
    var y = rawY.coerceIn(90f, worldSize - 90f)
    repeat(5) {
      for (b in buildings) {
        if (x in (b.x - pad)..(b.x + b.w + pad) && y in (b.y - pad)..(b.y + b.h + pad)) {
          val dLeft = abs(x - (b.x - pad))
          val dRight = abs(b.x + b.w + pad - x)
          val dTop = abs(y - (b.y - pad))
          val dBot = abs(b.y + b.h + pad - y)
          when (minOf(dLeft, dRight, dTop, dBot)) {
            dLeft -> x = b.x - pad - 4f
            dRight -> x = b.x + b.w + pad + 4f
            dTop -> y = b.y - pad - 4f
            else -> y = b.y + b.h + pad + 4f
          }
        }
      }
    }
    return Vec2(x.coerceIn(70f, worldSize - 70f), y.coerceIn(70f, worldSize - 70f))
  }

  fun jumpFromPlane() {
    if (state.dropPhase != DropPhase.IN_PLANE) return
    state =
      state.copy(
        dropPhase = DropPhase.PARACHUTING,
        parachuteAltitude = 1f,
        roundBannerText = "GLIDE TO LAND!",
        roundBannerTimer = 1.6f,
        pendingSounds = state.pendingSounds + SoundEvent.PLANE_JUMP,
      )
  }

  fun switchWeapon(slot: Int) {
    state =
      state.copy(
        actors =
          state.actors.map { a ->
            if (!a.isHuman || !a.alive || a.knocked || a.activeSlot == slot) a
            else {
              val nextW = GameCatalog.weaponById(if (slot == 0) a.primaryWeaponId else a.secondaryWeaponId)
              a.copy(activeSlot = slot, ammoInMag = nextW.magSize, reloadTimer = 0f, fireCooldown = 0.1f, healTimer = 0f)
            }
          }
      )
  }

  fun triggerReload() {
    state =
      state.copy(
        actors =
          state.actors.map { a ->
            if (!a.isHuman || !a.alive || a.knocked || a.reloadTimer > 0f) a
            else {
              val w = GameCatalog.weaponById(a.activeWeaponId)
              if (a.ammoInMag < w.magSize) a.copy(reloadTimer = w.reloadSec, healTimer = 0f) else a
            }
          }
      )
  }

  fun useMedkit() {
    if (state.dropPhase != DropPhase.GROUNDED) return
    val human = state.actors.firstOrNull { it.isHuman && it.alive && !it.knocked } ?: return
    if (human.medkits <= 0 || human.hp >= human.maxHp || human.healTimer > 0f) return
    state =
      state.copy(
        actors = state.actors.map { if (it.isHuman) it.copy(healTimer = 1.6f) else it },
        pendingSounds = state.pendingSounds + SoundEvent.HEAL,
      )
  }

  fun throwGrenade() {
    if (state.dropPhase != DropPhase.GROUNDED) return
    val human = state.actors.firstOrNull { it.isHuman && it.alive && !it.knocked } ?: return
    if (human.grenades <= 0 || human.inVehicleId != null) return
    val speed = 420f
    val gr =
      GrenadeEntity(
        id = "gr_${++grenadeCounter}",
        x = human.x + cos(human.angleRad) * 24f,
        y = human.y + sin(human.angleRad) * 24f,
        vx = cos(human.angleRad) * speed,
        vy = sin(human.angleRad) * speed,
        fuseRemaining = 1.9f,
        ownerId = human.id,
        ownerTeamId = human.teamId,
      )
    state =
      state.copy(
        actors = state.actors.map { if (it.isHuman) it.copy(grenades = it.grenades - 1, healTimer = 0f) else it },
        grenades = state.grenades + gr,
        pendingSounds = state.pendingSounds + SoundEvent.GRENADE_THROW,
      )
  }

  fun deployGlooWall() {
    if (state.dropPhase != DropPhase.GROUNDED) return
    val human = state.actors.firstOrNull { it.isHuman && it.alive && !it.knocked } ?: return
    if (human.glooWalls <= 0 || human.inVehicleId != null) return
    val wall = spawnGlooWallFor(human)
    val particles = state.particles.toMutableList()
    repeat(10) {
      val a = Random.nextFloat() * 2f * PI.toFloat()
      particles.add(Particle(wall.x, wall.y, cos(a) * (40f + Random.nextFloat() * 90f), sin(a) * (40f + Random.nextFloat() * 90f), 4.5f, human.glooSkin.borderColor, 0.4f, 0.4f))
    }
    state =
      state.copy(
        actors = state.actors.map { if (it.isHuman) it.copy(glooWalls = it.glooWalls - 1) else it },
        glooWalls = state.glooWalls + wall,
        particles = particles,
        pendingSounds = state.pendingSounds + SoundEvent.GLOO_DEPLOY,
      )
  }

  private fun spawnGlooWallFor(actor: PlayerActor): GlooWallEntity {
    val dist = 68f
    val wx = (actor.x + cos(actor.angleRad) * dist).coerceIn(50f, worldSize - 50f)
    val wy = (actor.y + sin(actor.angleRad) * dist).coerceIn(50f, worldSize - 50f)
    return GlooWallEntity(
      id = "gloo_${++wallCounter}",
      x = wx,
      y = wy,
      angleRad = actor.angleRad,
      skin = actor.glooSkin,
      ownerTeamId = actor.teamId,
    )
  }

  fun triggerDash() {
    if (state.dropPhase != DropPhase.GROUNDED) return
    val human = state.actors.firstOrNull { it.isHuman && it.alive && !it.knocked } ?: return
    if (human.dashCooldown > 0f || human.inVehicleId != null) return
    val safe = findSafePoint(human.x + cos(human.angleRad) * 95f, human.y + sin(human.angleRad) * 95f, state.buildings, human.radius)
    val parts = state.particles.toMutableList()
    repeat(8) {
      parts.add(Particle(human.x, human.y, Random.nextFloat() * 80f - 40f, Random.nextFloat() * 80f - 40f, 5f, Color(0xAA2CE6D2), 0.35f, 0.35f))
    }
    state =
      state.copy(
        actors = state.actors.map { if (it.isHuman) it.copy(x = safe.x, y = safe.y, dashCooldown = 2.6f) else it },
        particles = parts,
      )
  }

  fun toggleVehicle() {
    if (state.dropPhase != DropPhase.GROUNDED) return
    val human = state.actors.firstOrNull { it.isHuman && it.alive && !it.knocked } ?: return
    if (human.inVehicleId != null) {
      val veh = state.vehicles.firstOrNull { it.id == human.inVehicleId }
      val exitPt = if (veh != null) findSafePoint(veh.x + 48f, veh.y + 18f, state.buildings, human.radius) else Vec2(human.x, human.y)
      state =
        state.copy(
          actors = state.actors.map { if (it.isHuman) it.copy(inVehicleId = null, x = exitPt.x, y = exitPt.y) else it },
          vehicles = state.vehicles.map { if (it.id == human.inVehicleId) it.copy(driverId = null, speed = it.speed * 0.2f) else it },
        )
    } else {
      val near = state.vehicles.filter { it.alive && it.driverId == null }.minByOrNull { hypot(it.x - human.x, it.y - human.y) }
      if (near != null && hypot(near.x - human.x, near.y - human.y) <= 95f) {
        state =
          state.copy(
            actors = state.actors.map { if (it.isHuman) it.copy(inVehicleId = near.id, x = near.x, y = near.y, healTimer = 0f) else it },
            vehicles = state.vehicles.map { if (it.id == near.id) it.copy(driverId = human.id) else it },
          )
      }
    }
  }

  fun consumeSounds(): List<SoundEvent> {
    val sounds = state.pendingSounds
    if (sounds.isNotEmpty()) state = state.copy(pendingSounds = emptyList())
    return sounds
  }

  fun step(dtRaw: Float, input: GameControlsInput) {
    if (state.matchResult != null) return
    val dt = dtRaw.coerceIn(0.005f, 0.045f)

    val actors = state.actors.toMutableList()
    val vehicles = state.vehicles.toMutableList()
    val glooWalls = state.glooWalls.toMutableList()
    val loot = state.lootCrates.toMutableList()
    val airdrops = state.airdrops.toMutableList()
    val grenades = state.grenades.toMutableList()
    val explosions = state.explosions.toMutableList()
    val bullets = state.bullets.toMutableList()
    val popups = state.popups.toMutableList()
    val particles = state.particles.toMutableList()
    val killFeed = state.killFeed.toMutableList()
    val sounds = state.pendingSounds.toMutableList()

    var screenShake = (state.screenShake - dt * 18f).coerceAtLeast(0f)
    var humanDamageDealt = state.humanDamageDealt
    var lockedTargetId: String? = null
    var hitMarkerTimer = (state.hitMarkerTimer - dt).coerceAtLeast(0f)
    var hitMarkerHeadshot = state.hitMarkerHeadshot
    var killstreakCount = state.killstreakCount
    var killstreakTimer = (state.killstreakTimer - dt).coerceAtLeast(0f)
    var killstreakText = if (killstreakTimer > 0f) state.killstreakText else null
    if (killstreakTimer <= 0f) killstreakCount = 0

    var dropPhase = state.dropPhase
    var parachuteAlt = state.parachuteAltitude
    var plane = state.dropPlane
    if (plane.active) {
      val nx = plane.x + plane.vx * dt
      val ny = plane.y + plane.vy * dt
      val stillFlying = nx < worldSize + 240f
      plane = plane.copy(x = nx, y = ny, active = stillFlying)
      if (dropPhase == DropPhase.IN_PLANE) {
        val hIdx = actors.indexOfFirst { it.isHuman }
        if (hIdx >= 0) actors[hIdx] = actors[hIdx].copy(x = nx.coerceIn(100f, worldSize - 100f), y = ny.coerceIn(100f, worldSize - 100f), angleRad = plane.angleRad)
        if (!stillFlying || nx > worldSize - 220f) {
          dropPhase = DropPhase.PARACHUTING
          parachuteAlt = 1f
          sounds.add(SoundEvent.PLANE_JUMP)
        }
      }
    }

    // Periodic Supply Airdrop event in Battleground
    var airdropTimer = state.airdropTimerSec
    if (mode == GameMode.BATTLE_ROYALE && dropPhase == DropPhase.GROUNDED) {
      airdropTimer -= dt
      if (airdropTimer <= 0f && airdrops.size < 3) {
        val ang = Random.nextFloat() * 2f * PI.toFloat()
        val dist = Random.nextFloat() * (state.zoneRadius * 0.55f)
        val ax = (state.zoneCenterX + cos(ang) * dist).coerceIn(180f, worldSize - 180f)
        val ay = (state.zoneCenterY + sin(ang) * dist).coerceIn(180f, worldSize - 180f)
        val dropW = listOf("groza", "awm", "woodpecker").random()
        airdrops.add(AirdropCrate("drop_${++airdropCounter}", ax, ay, altitude = 1f, weaponId = dropW))
        killFeed.add(KillFeedItem("Supply Airdrop incoming!", true, 4.5f))
        airdropTimer = 26f
      }
    }
    for (di in airdrops.indices) {
      val d = airdrops[di]
      if (d.altitude > 0f) airdrops[di] = d.copy(altitude = (d.altitude - dt * 0.22f).coerceAtLeast(0f))
    }

    // Update Human Player
    val humanIdx = actors.indexOfFirst { it.isHuman }
    if (humanIdx >= 0 && actors[humanIdx].alive) {
      var h = actors[humanIdx]
      h =
        h.copy(
          fireCooldown = (h.fireCooldown - dt).coerceAtLeast(0f),
          muzzleFlashTimer = (h.muzzleFlashTimer - dt).coerceAtLeast(0f),
          hurtFlashTimer = (h.hurtFlashTimer - dt).coerceAtLeast(0f),
          dashCooldown = (h.dashCooldown - dt).coerceAtLeast(0f),
        )

      if (dropPhase == DropPhase.PARACHUTING) {
        parachuteAlt = (parachuteAlt - dt * 0.28f).coerceAtLeast(0f)
        val steerSpeed = 290f
        h = h.copy(x = (h.x + input.moveX * steerSpeed * dt).coerceIn(80f, worldSize - 80f), y = (h.y + input.moveY * steerSpeed * dt).coerceIn(80f, worldSize - 80f))
        if (parachuteAlt <= 0f) {
          val safe = findSafePoint(h.x, h.y, state.buildings, h.radius)
          h = h.copy(x = safe.x, y = safe.y)
          dropPhase = DropPhase.GROUNDED
        }
      } else if (dropPhase == DropPhase.GROUNDED) {
        // Knocked bleed-out handling
        if (h.knocked) {
          val bleed = h.bleedTimer - dt
          val crawl = 75f
          val nextPos = findSafePoint(h.x + input.moveX * crawl * dt, h.y + input.moveY * crawl * dt, state.buildings, h.radius)
          h = h.copy(x = nextPos.x, y = nextPos.y, bleedTimer = bleed, healTimer = 0f)
          if (bleed <= 0f) {
            h = h.copy(alive = false, knocked = false)
            killFeed.add(KillFeedItem("${h.name} bled out", true, 4f))
          }
        } else {
          if (h.reloadTimer > 0f) {
            val nextR = h.reloadTimer - dt
            h = if (nextR <= 0f) h.copy(reloadTimer = 0f, ammoInMag = GameCatalog.weaponById(h.activeWeaponId).magSize) else h.copy(reloadTimer = nextR)
          }
          if (h.healTimer > 0f) {
            val nextH = h.healTimer - dt
            h =
              if (nextH <= 0f) {
                popups.add(DamagePopup(h.x, h.y - 24f, "+85 HP", Color(0xFF2BD98E), 0.75f, 0.75f, false))
                h.copy(healTimer = 0f, hp = (h.hp + 85).coerceAtMost(h.maxHp), medkits = (h.medkits - 1).coerceAtLeast(0))
              } else h.copy(healTimer = nextH)
          }

          val moveMag = hypot(input.moveX, input.moveY).coerceAtMost(1f)
          val inVehId = h.inVehicleId
          if (inVehId != null) {
            val vIdx = vehicles.indexOfFirst { it.id == inVehId }
            if (vIdx >= 0 && vehicles[vIdx].alive) {
              var v = vehicles[vIdx]
              val targetAngle = if (moveMag > 0.12f) atan2(input.moveY, input.moveX) else v.angleRad
              val newSpeed = if (moveMag > 0.1f) v.type.maxSpeed * moveMag else v.speed * (1f - dt * 4f)
              val nextPos = findSafePoint(v.x + cos(targetAngle) * newSpeed * dt, v.y + sin(targetAngle) * newSpeed * dt, state.buildings, 30f)
              v = v.copy(x = nextPos.x, y = nextPos.y, angleRad = targetAngle, speed = newSpeed)
              vehicles[vIdx] = v
              h = h.copy(x = v.x, y = v.y, angleRad = v.angleRad)

              if (newSpeed > 180f) {
                for (ei in actors.indices) {
                  val e = actors[ei]
                  if (e.alive && !e.knocked && e.teamId != h.teamId && hypot(e.x - v.x, e.y - v.y) < 48f) {
                    humanDamageDealt += 65
                    popups.add(DamagePopup(e.x, e.y - 24f, "RAM -65", Color(0xFFFFB703), 0.7f, 0.7f, true))
                    val updated = applyDamage(e, 65, h.id, h.name, actors, killFeed, particles, popups, sounds, true)
                    actors[ei] = updated
                    if (!updated.alive || (updated.knocked && !e.knocked)) {
                      hitMarkerTimer = 0.25f
                      hitMarkerHeadshot = true
                    }
                    if (!updated.alive) {
                      h = h.copy(kills = h.kills + 1)
                      killstreakCount += 1; killstreakTimer = 5f
                      killstreakText = streakLabel(killstreakCount)
                      sounds.add(SoundEvent.KILL)
                    }
                    screenShake = 7f
                    vehicles[vIdx] = v.copy(speed = newSpeed * 0.45f)
                  }
                }
              }
            } else {
              h = h.copy(inVehicleId = null)
            }
          } else {
            val speed = if (h.healTimer > 0f) 110f else 225f
            if (moveMag > 0.08f) {
              val nextPos = findSafePoint(h.x + input.moveX * speed * dt, h.y + input.moveY * speed * dt, state.buildings, h.radius)
              h = h.copy(x = nextPos.x, y = nextPos.y)
            }

            // Aim priority: Manual right-thumb aim pad -> Smooth Aim Lock -> Movement direction
            val activeW = GameCatalog.weaponById(h.activeWeaponId)
            if (input.manualAimActive && hypot(input.aimX, input.aimY) > 0.14f) {
              h = h.copy(angleRad = atan2(input.aimY, input.aimX))
            } else if (input.aimLockEnabled) {
              val lockTarget =
                actors
                  .filter { it.alive && it.teamId != h.teamId }
                  .minByOrNull { hypot(it.x - h.x, it.y - h.y) }
              if (lockTarget != null && hypot(lockTarget.x - h.x, lockTarget.y - h.y) <= activeW.range * 1.15f) {
                h = h.copy(angleRad = atan2(lockTarget.y - h.y, lockTarget.x - h.x))
                lockedTargetId = lockTarget.id
              } else if (moveMag > 0.1f) {
                h = h.copy(angleRad = atan2(input.moveY, input.moveX))
              }
            } else if (moveMag > 0.1f) {
              h = h.copy(angleRad = atan2(input.moveY, input.moveX))
            }

            // Revive nearby knocked teammate
            if (input.reviving) {
              val knockedAllyIdx = actors.indexOfFirst { it.alive && it.knocked && it.teamId == h.teamId && !it.isHuman && hypot(it.x - h.x, it.y - h.y) <= 84f }
              if (knockedAllyIdx >= 0) {
                val ally = actors[knockedAllyIdx]
                val nextProg = ally.reviveProgress + dt / 2.0f
                if (nextProg >= 1f) {
                  actors[knockedAllyIdx] = ally.copy(knocked = false, hp = 100, bleedTimer = 0f, reviveProgress = 0f)
                  killFeed.add(KillFeedItem("${h.name} revived ${ally.name}!", true, 3.5f))
                  popups.add(DamagePopup(ally.x, ally.y - 26f, "REVIVED!", Color(0xFF2BD98E), 0.9f, 0.9f, true))
                  sounds.add(SoundEvent.REVIVE)
                } else {
                  actors[knockedAllyIdx] = ally.copy(reviveProgress = nextProg)
                }
              }
            }

            // Shoot
            if (input.firing && h.fireCooldown <= 0f && h.reloadTimer <= 0f) {
              h = h.copy(healTimer = 0f)
              if (h.ammoInMag > 0) {
                spawnBullets(h, activeW, bullets)
                sounds.add(shotSoundFor(activeW))
                h = h.copy(ammoInMag = h.ammoInMag - 1, fireCooldown = activeW.fireCooldownSec, muzzleFlashTimer = 0.07f)
                screenShake = maxOf(screenShake, if (activeW.pellets > 1) 4.5f else 2.0f)
                if (h.ammoInMag == 0) h = h.copy(reloadTimer = activeW.reloadSec)
              } else {
                h = h.copy(reloadTimer = activeW.reloadSec)
              }
            }
          }

          // Loot crate pickups
          for (li in loot.indices) {
            val crate = loot[li]
            if (!crate.picked && hypot(crate.x - h.x, crate.y - h.y) <= 44f) {
              loot[li] = crate.copy(picked = true)
              h = applyLoot(h, crate, popups)
            }
          }
          // Airdrop pickups
          for (di in airdrops.indices) {
            val d = airdrops[di]
            if (!d.looted && d.altitude <= 0f && hypot(d.x - h.x, d.y - h.y) <= 56f) {
              airdrops[di] = d.copy(looted = true)
              val w = GameCatalog.weaponById(d.weaponId)
              h = h.copy(primaryWeaponId = d.weaponId, activeSlot = 0, ammoInMag = w.magSize, medkits = h.medkits + 2, glooWalls = h.glooWalls + 3, grenades = h.grenades + 2, vest = h.maxVest)
              popups.add(DamagePopup(h.x, h.y - 28f, "AIRDROP: ${w.name}!", Color(0xFFFFB703), 1.1f, 1.1f, true))
              sounds.add(SoundEvent.REVIVE)
            }
          }
        }
      }
      actors[humanIdx] = h
    }

    // Update AI Bots (smarter: deploy Gloo Walls defensively, loot crates, revive squadmates!)
    for (i in actors.indices) {
      var bot = actors[i]
      if (bot.isHuman || !bot.alive) continue
      bot =
        bot.copy(
          fireCooldown = (bot.fireCooldown - dt).coerceAtLeast(0f),
          muzzleFlashTimer = (bot.muzzleFlashTimer - dt).coerceAtLeast(0f),
          hurtFlashTimer = (bot.hurtFlashTimer - dt).coerceAtLeast(0f),
          botGlooCooldown = (bot.botGlooCooldown - dt).coerceAtLeast(0f),
          botThinkTimer = (bot.botThinkTimer - dt).coerceAtLeast(0f),
        )
      if (bot.knocked) {
        val bleed = bot.bleedTimer - dt
        bot = if (bleed <= 0f) bot.copy(alive = false, knocked = false) else bot.copy(bleedTimer = bleed)
        actors[i] = bot
        continue
      }
      if (bot.reloadTimer > 0f) {
        val nextR = bot.reloadTimer - dt
        bot = if (nextR <= 0f) bot.copy(reloadTimer = 0f, ammoInMag = GameCatalog.weaponById(bot.activeWeaponId).magSize) else bot.copy(reloadTimer = nextR)
      }

      // Defensive Gloo Wall deployment when hurt
      if (bot.hurtFlashTimer > 0.04f && bot.hp < bot.maxHp * 0.65f && bot.glooWalls > 0 && bot.botGlooCooldown <= 0f) {
        glooWalls.add(spawnGlooWallFor(bot))
        bot = bot.copy(glooWalls = bot.glooWalls - 1, botGlooCooldown = 6.5f)
        sounds.add(SoundEvent.GLOO_DEPLOY)
      }

      // Check knocked ally to revive (Classic Squad!)
      val knockedAllyIdx = actors.indexOfFirst { it.alive && it.knocked && it.teamId == bot.teamId && it.id != bot.id }
      val target = actors.filter { it.alive && !it.knocked && it.teamId != bot.teamId }.minByOrNull { hypot(it.x - bot.x, it.y - bot.y) }
      val distToZone = hypot(bot.x - state.zoneCenterX, bot.y - state.zoneCenterY)
      val w = GameCatalog.weaponById(bot.activeWeaponId)

      var moveDirX = 0f
      var moveDirY = 0f

      if (knockedAllyIdx >= 0 && mode == GameMode.CLASSIC_SQUAD) {
        val ally = actors[knockedAllyIdx]
        val d = hypot(ally.x - bot.x, ally.y - bot.y)
        val ang = atan2(ally.y - bot.y, ally.x - bot.x)
        if (d > 62f) {
          moveDirX = cos(ang); moveDirY = sin(ang)
          bot = bot.copy(angleRad = ang)
        } else {
          val np = ally.reviveProgress + dt / 2.6f
          if (np >= 1f) {
            actors[knockedAllyIdx] = ally.copy(knocked = false, hp = 95, bleedTimer = 0f, reviveProgress = 0f)
            killFeed.add(KillFeedItem("${bot.name} revived ${ally.name}", ally.isHuman, 3.5f))
            if (ally.isHuman) sounds.add(SoundEvent.REVIVE)
          } else {
            actors[knockedAllyIdx] = ally.copy(reviveProgress = np)
          }
        }
      } else if (distToZone > state.zoneRadius * 0.85f) {
        val ang = atan2(state.zoneCenterY - bot.y, state.zoneCenterX - bot.x)
        moveDirX = cos(ang); moveDirY = sin(ang)
        bot = bot.copy(angleRad = ang)
      } else if (target != null && (dropPhase == DropPhase.GROUNDED || mode == GameMode.CLASSIC_SQUAD)) {
        val d = hypot(target.x - bot.x, target.y - bot.y)
        val ang = atan2(target.y - bot.y, target.x - bot.x)
        bot = bot.copy(angleRad = ang)
        if (d > w.range * 0.72f) {
          moveDirX = cos(ang); moveDirY = sin(ang)
        } else {
          val strafe = if ((i + (state.tickCounter / 90).toInt()) % 2 == 0) 1f else -1f
          moveDirX = cos(ang + strafe * 1.45f) * 0.72f
          moveDirY = sin(ang + strafe * 1.45f) * 0.72f
        }
        if (d <= w.range * 0.9f && bot.fireCooldown <= 0f && bot.reloadTimer <= 0f && !(target.isHuman && dropPhase != DropPhase.GROUNDED)) {
          if (bot.ammoInMag > 0) {
            spawnBullets(bot, w, bullets, extraSpreadDeg = 6.5f)
            bot = bot.copy(ammoInMag = bot.ammoInMag - 1, fireCooldown = w.fireCooldownSec * 1.6f, muzzleFlashTimer = 0.06f)
            if (bot.ammoInMag == 0) bot = bot.copy(reloadTimer = w.reloadSec)
          }
        }
      }

      // Bot loots nearby crate
      for (li in loot.indices) {
        val crate = loot[li]
        if (!crate.picked && hypot(crate.x - bot.x, crate.y - bot.y) <= 36f) {
          loot[li] = crate.copy(picked = true)
          bot = applyLoot(bot, crate, null)
        }
      }

      val nextPos = findSafePoint(bot.x + moveDirX * 130f * dt, bot.y + moveDirY * 130f * dt, state.buildings, bot.radius)
      actors[i] = bot.copy(x = nextPos.x, y = nextPos.y)
    }

    // Update Frag Grenades
    val activeGrenades = mutableListOf<GrenadeEntity>()
    for (g in grenades) {
      val nextFuse = g.fuseRemaining - dt
      val nx = (g.x + g.vx * dt).coerceIn(40f, worldSize - 40f)
      val ny = (g.y + g.vy * dt).coerceIn(40f, worldSize - 40f)
      val damp = (1f - dt * 3.1f).coerceAtLeast(0f)
      if (nextFuse <= 0f) {
        explosions.add(ExplosionRing(g.x, g.y, g.blastRadius, 0.42f))
        sounds.add(SoundEvent.GRENADE_BOOM)
        screenShake = maxOf(screenShake, 10f)
        repeat(24) {
          val a = Random.nextFloat() * 2f * PI.toFloat()
          particles.add(Particle(g.x, g.y, cos(a) * (80f + Random.nextFloat() * 180f), sin(a) * (80f + Random.nextFloat() * 180f), 7f, Color(0xFFFF6B2B), 0.55f, 0.55f))
        }
        // Damage nearby enemies & gloo walls
        for (ai in actors.indices) {
          val a = actors[ai]
          val d = hypot(a.x - g.x, a.y - g.y)
          if (a.alive && a.teamId != g.ownerTeamId && d <= g.blastRadius) {
            val dmg = (135f * (1f - (d / g.blastRadius) * 0.55f)).toInt().coerceAtLeast(35)
            val oName = actors.firstOrNull { it.id == g.ownerId }?.name ?: "Hunter"
            val wasAlive = a.alive
            val updated = applyDamage(a, dmg, g.ownerId, oName, actors, killFeed, particles, popups, sounds, true)
            actors[ai] = updated
            if (g.ownerId == humanId) {
              humanDamageDealt += dmg
              hitMarkerTimer = 0.25f; hitMarkerHeadshot = true
              if (wasAlive && !updated.alive) {
                val hIdx = actors.indexOfFirst { it.isHuman }
                if (hIdx >= 0) actors[hIdx] = actors[hIdx].copy(kills = actors[hIdx].kills + 1)
                killstreakCount += 1; killstreakTimer = 5f
                killstreakText = streakLabel(killstreakCount)
                sounds.add(SoundEvent.KILL)
              }
            }
          }
        }
        glooWalls.removeAll { hypot(it.x - g.x, it.y - g.y) <= g.blastRadius * 0.9f }
      } else {
        activeGrenades.add(g.copy(x = nx, y = ny, vx = g.vx * damp, vy = g.vy * damp, fuseRemaining = nextFuse))
      }
    }

    // Update bullets & collisions
    val aliveBullets = mutableListOf<BulletEntity>()
    for (b in bullets) {
      val nx = b.x + b.vx * dt
      val ny = b.y + b.vy * dt
      val life = b.lifeRemaining - dt
      if (life <= 0f || nx < 0f || ny < 0f || nx > worldSize || ny > worldSize) continue

      if (state.buildings.any { nx in it.x..(it.x + it.w) && ny in it.y..(it.y + it.h) }) {
        particles.add(Particle(nx, ny, -b.vx * 0.08f, -b.vy * 0.08f, 3f, Color(0xCCFFFFFF), 0.2f, 0.2f))
        continue
      }

      val hitWallIdx =
        glooWalls.indexOfFirst { gw ->
          val dx = nx - gw.x; val dy = ny - gw.y
          val cosA = cos(-gw.angleRad); val sinA = sin(-gw.angleRad)
          val localX = dx * cosA - dy * sinA; val localY = dx * sinA + dy * cosA
          abs(localX) <= gw.thickness && abs(localY) <= gw.width * 0.52f
        }
      if (hitWallIdx >= 0) {
        val gw = glooWalls[hitWallIdx]
        val remainingHp = gw.hp - b.damage
        repeat(4) {
          particles.add(Particle(nx, ny, Random.nextFloat() * 120f - 60f, Random.nextFloat() * 120f - 60f, 3.5f, gw.skin.borderColor, 0.28f, 0.28f))
        }
        if (remainingHp <= 0) glooWalls.removeAt(hitWallIdx) else glooWalls[hitWallIdx] = gw.copy(hp = remainingHp)
        continue
      }

      val hitVehIdx = vehicles.indexOfFirst { it.alive && hypot(nx - it.x, ny - it.y) < 30f && it.driverId != b.ownerId }
      if (hitVehIdx >= 0) {
        val v = vehicles[hitVehIdx]
        val newHp = (v.hp - b.damage).coerceAtLeast(0)
        vehicles[hitVehIdx] = v.copy(hp = newHp)
        if (newHp <= 0) {
          val driverIdx = actors.indexOfFirst { it.id == v.driverId }
          if (driverIdx >= 0) actors[driverIdx] = actors[driverIdx].copy(inVehicleId = null)
          explosions.add(ExplosionRing(v.x, v.y, 110f, 0.4f))
          sounds.add(SoundEvent.GRENADE_BOOM)
          screenShake = 8f
        }
        continue
      }

      val hitActorIdx =
        actors.indexOfFirst { a ->
          a.alive && a.teamId != b.ownerTeamId && a.inVehicleId == null && !(a.isHuman && dropPhase != DropPhase.GROUNDED) && hypot(nx - a.x, ny - a.y) <= a.radius + 5f
        }
      if (hitActorIdx >= 0) {
        val target = actors[hitActorIdx]
        val isHeadshot = Random.nextFloat() < b.headshotChance
        val finalDmg = if (isHeadshot) (b.damage * 1.65f).toInt() else b.damage
        val ownerName = actors.firstOrNull { it.id == b.ownerId }?.name ?: "Hunter"
        val updated = applyDamage(target, finalDmg, b.ownerId, ownerName, actors, killFeed, particles, popups, sounds, isHeadshot)
        actors[hitActorIdx] = updated
        if (b.ownerId == humanId) {
          humanDamageDealt += finalDmg
          hitMarkerTimer = 0.18f
          hitMarkerHeadshot = isHeadshot
          sounds.add(if (isHeadshot) SoundEvent.HEADSHOT else SoundEvent.HIT)
          if (!updated.alive && target.alive) {
            val oIdx = actors.indexOfFirst { it.id == b.ownerId }
            if (oIdx >= 0) actors[oIdx] = actors[oIdx].copy(kills = actors[oIdx].kills + 1)
            killstreakCount += 1; killstreakTimer = 5f
            killstreakText = streakLabel(killstreakCount)
            sounds.add(SoundEvent.KILL)
          }
        }
        continue
      }

      aliveBullets.add(b.copy(prevX = b.x, prevY = b.y, x = nx, y = ny, lifeRemaining = life))
    }

    // Safe Zone shrinking
    var zoneTimer = state.zoneTimerSec - dt
    var zoneRadius = state.zoneRadius
    var nextZoneRadius = state.nextZoneRadius
    var zonePhase = state.zonePhase
    if (zoneTimer <= 0f && dropPhase == DropPhase.GROUNDED) {
      zoneRadius = (zoneRadius - 32f * dt).coerceAtLeast(nextZoneRadius)
      if (abs(zoneRadius - nextZoneRadius) < 2f && zonePhase < 5) {
        zonePhase += 1
        zoneTimer = 14f
        nextZoneRadius = (nextZoneRadius * 0.58f).coerceAtLeast(95f)
      }
    }
    if (state.tickCounter % 35L == 0L && dropPhase == DropPhase.GROUNDED) {
      for (i in actors.indices) {
        val a = actors[i]
        if (a.alive && hypot(a.x - state.zoneCenterX, a.y - state.zoneCenterY) > zoneRadius) {
          actors[i] = applyDamage(a, 4 + zonePhase * 2, "zone", "Blue Zone", actors, killFeed, particles, popups, sounds, false)
        }
      }
    }

    val activePopups = popups.mapNotNull { p -> val nl = p.life - dt; if (nl <= 0f) null else p.copy(y = p.y - 38f * dt, life = nl) }
    val activeParticles = particles.mapNotNull { p -> val nl = p.life - dt; if (nl <= 0f) null else p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, life = nl) }
    val activeExplosions = explosions.mapNotNull { e -> val nl = e.life - dt; if (nl <= 0f) null else e.copy(life = nl) }
    val activeKillFeed = killFeed.mapNotNull { k -> val nt = k.ttl - dt; if (nt <= 0f) null else k.copy(ttl = nt) }.takeLast(4)

    val humanNow = actors.firstOrNull { it.isHuman }
    val nearbyVehicleId =
      if (humanNow != null && humanNow.alive && !humanNow.knocked && humanNow.inVehicleId == null && dropPhase == DropPhase.GROUNDED) {
        vehicles.firstOrNull { it.alive && it.driverId == null && hypot(it.x - humanNow.x, it.y - humanNow.y) <= 92f }?.id
      } else null
    val nearbyKnockedAllyId =
      if (humanNow != null && humanNow.alive && !humanNow.knocked && dropPhase == DropPhase.GROUNDED) {
        actors.firstOrNull { it.alive && it.knocked && it.teamId == humanNow.teamId && !it.isHuman && hypot(it.x - humanNow.x, it.y - humanNow.y) <= 84f }?.id
      } else null

    val bannerTimer = (state.roundBannerTimer - dt).coerceAtLeast(0f)

    var newState =
      state.copy(
        actors = actors,
        vehicles = vehicles,
        glooWalls = glooWalls,
        lootCrates = loot,
        airdrops = airdrops,
        grenades = activeGrenades,
        explosions = activeExplosions,
        bullets = aliveBullets,
        popups = activePopups,
        particles = activeParticles,
        killFeed = activeKillFeed,
        dropPhase = dropPhase,
        parachuteAltitude = parachuteAlt,
        dropPlane = plane,
        airdropTimerSec = airdropTimer,
        zoneRadius = zoneRadius,
        nextZoneRadius = nextZoneRadius,
        zoneTimerSec = zoneTimer.coerceAtLeast(0f),
        zonePhase = zonePhase,
        lockedTargetId = lockedTargetId,
        nearbyVehicleId = nearbyVehicleId,
        nearbyKnockedAllyId = nearbyKnockedAllyId,
        hitMarkerTimer = hitMarkerTimer,
        hitMarkerHeadshot = hitMarkerHeadshot,
        killstreakCount = killstreakCount,
        killstreakTimer = killstreakTimer,
        killstreakText = killstreakText,
        cameraX = state.cameraX + ((humanNow?.x ?: state.cameraX) - state.cameraX) * 0.16f,
        cameraY = state.cameraY + ((humanNow?.y ?: state.cameraY) - state.cameraY) * 0.16f,
        screenShake = screenShake,
        humanDamageDealt = humanDamageDealt,
        roundBannerTimer = bannerTimer,
        roundBannerText = if (bannerTimer > 0f) state.roundBannerText else null,
        tickCounter = state.tickCounter + 1L,
        pendingSounds = sounds,
      )

    newState = evaluateMatchStatus(newState)
    state = newState
  }

  private fun evaluateMatchStatus(s: GameWorldState): GameWorldState {
    if (s.mode == GameMode.BATTLE_ROYALE) {
      val alive = s.actors.filter { it.alive }
      val human = s.actors.firstOrNull { it.isHuman } ?: return s
      if (!human.alive) {
        val rank = alive.size + 1
        val coins = 80 + human.kills * 45 + ((16 - rank) * 12).coerceAtLeast(0)
        return s.copy(matchResult = MatchResultSummary(mode, false, rank, 16, human.kills, s.humanDamageDealt, 0, 0, coins))
      }
      if (alive.size <= 1) {
        val coins = 340 + human.kills * 60
        return s.copy(
          matchResult = MatchResultSummary(mode, true, 1, 16, human.kills, s.humanDamageDealt, 1, 0, coins),
          pendingSounds = s.pendingSounds + SoundEvent.VICTORY,
        )
      }
      return s
    } else {
      val alliesStanding = s.actors.count { it.alive && !it.knocked && it.teamId == 0 }
      val enemiesStanding = s.actors.count { it.alive && !it.knocked && it.teamId == 1 }
      val humanKills = s.actors.firstOrNull { it.isHuman }?.kills ?: 0
      if (enemiesStanding == 0) {
        val newSquadWon = s.squadRoundsWon + 1
        return if (newSquadWon >= 3) {
          s.copy(
            squadRoundsWon = newSquadWon,
            matchResult = MatchResultSummary(mode, true, 1, 2, humanKills, s.humanDamageDealt, newSquadWon, s.enemyRoundsWon, 300 + humanKills * 55),
            pendingSounds = s.pendingSounds + SoundEvent.VICTORY,
          )
        } else {
          val reset = createInitialWorld(s.roundNumber + 1, newSquadWon, s.enemyRoundsWon, s.humanDamageDealt)
          reset.copy(
            actors = reset.actors.map { a -> if (a.isHuman) a.copy(kills = humanKills) else a },
            roundBannerText = "ROUND WIN! • ROUND ${s.roundNumber + 1}",
            roundBannerTimer = 2.1f,
          )
        }
      } else if (alliesStanding == 0) {
        val newEnemyWon = s.enemyRoundsWon + 1
        return if (newEnemyWon >= 3) {
          s.copy(
            enemyRoundsWon = newEnemyWon,
            matchResult = MatchResultSummary(mode, false, 2, 2, humanKills, s.humanDamageDealt, s.squadRoundsWon, newEnemyWon, 110 + humanKills * 40),
          )
        } else {
          val reset = createInitialWorld(s.roundNumber + 1, s.squadRoundsWon, newEnemyWon, s.humanDamageDealt)
          reset.copy(
            actors = reset.actors.map { a -> if (a.isHuman) a.copy(kills = humanKills) else a },
            roundBannerText = "ROUND LOST • ROUND ${s.roundNumber + 1}",
            roundBannerTimer = 2.1f,
          )
        }
      }
      return s
    }
  }

  private fun applyLoot(actor: PlayerActor, crate: LootCrate, popups: MutableList<DamagePopup>?): PlayerActor =
    when (crate.kind) {
      LootKind.MEDKIT -> {
        popups?.add(DamagePopup(actor.x, actor.y - 22f, "+MEDKIT", Color(0xFF2BD98E), 0.7f, 0.7f, false))
        actor.copy(medkits = actor.medkits + 1, hp = (actor.hp + 25).coerceAtMost(actor.maxHp))
      }
      LootKind.GLOO -> {
        popups?.add(DamagePopup(actor.x, actor.y - 22f, "+2 GLOO", Color(0xFF2CE6D2), 0.7f, 0.7f, false))
        actor.copy(glooWalls = actor.glooWalls + 2)
      }
      LootKind.VEST -> {
        popups?.add(DamagePopup(actor.x, actor.y - 22f, "+VEST", Color(0xFFFFB703), 0.7f, 0.7f, false))
        actor.copy(vest = (actor.vest + 55).coerceAtMost(actor.maxVest))
      }
      LootKind.GRENADE -> {
        popups?.add(DamagePopup(actor.x, actor.y - 22f, "+GRENADE", Color(0xFFFF6B2B), 0.7f, 0.7f, false))
        actor.copy(grenades = actor.grenades + 1)
      }
      LootKind.WEAPON -> {
        val wid = crate.weaponId ?: actor.primaryWeaponId
        val w = GameCatalog.weaponById(wid)
        popups?.add(DamagePopup(actor.x, actor.y - 22f, w.name, Color(0xFFFF6B2B), 0.8f, 0.8f, false))
        actor.copy(primaryWeaponId = wid, activeSlot = 0, ammoInMag = w.magSize, reloadTimer = 0f)
      }
    }

  private fun spawnBullets(shooter: PlayerActor, weapon: GameWeapon, bullets: MutableList<BulletEntity>, extraSpreadDeg: Float = 0f) {
    val mx = shooter.x + cos(shooter.angleRad) * (shooter.radius + 10f)
    val my = shooter.y + sin(shooter.angleRad) * (shooter.radius + 10f)
    val life = (weapon.range / weapon.bulletSpeed).coerceIn(0.18f, 0.9f)
    repeat(weapon.pellets) {
      val spreadRad = ((Random.nextFloat() * 2f - 1f) * (weapon.spreadDeg + extraSpreadDeg) * PI.toFloat()) / 180f
      val ang = shooter.angleRad + spreadRad
      bullets.add(
        BulletEntity(mx, my, mx, my, cos(ang) * weapon.bulletSpeed, sin(ang) * weapon.bulletSpeed, weapon.damage, shooter.id, shooter.teamId, shooter.gunSkin.tracerColor, life, weapon.headshotChance)
      )
    }
  }

  private fun applyDamage(
    target: PlayerActor,
    rawDmg: Int,
    attackerId: String,
    attackerName: String,
    actors: MutableList<PlayerActor>,
    killFeed: MutableList<KillFeedItem>,
    particles: MutableList<Particle>,
    popups: MutableList<DamagePopup>,
    sounds: MutableList<SoundEvent>,
    isHeadshot: Boolean,
  ): PlayerActor {
    val absorbed = (rawDmg * 0.35f).toInt().coerceAtMost(target.vest)
    val newVest = target.vest - absorbed
    val newHp = (target.hp - (rawDmg - absorbed)).coerceAtLeast(0)

    if (attackerId == humanId || target.isHuman) {
      popups.add(
        DamagePopup(
          target.x + (Random.nextFloat() * 16f - 8f),
          target.y - 24f,
          if (isHeadshot) "HEAD $rawDmg" else "$rawDmg",
          if (isHeadshot) Color(0xFFFFB703) else Color(0xFFF3F6FA),
          0.65f,
          0.65f,
          isHeadshot,
        )
      )
    }

    repeat(if (newHp == 0) 12 else 4) {
      val a = Random.nextFloat() * 2f * PI.toFloat()
      particles.add(Particle(target.x, target.y, cos(a) * (40f + Random.nextFloat() * 120f), sin(a) * (40f + Random.nextFloat() * 120f), if (isHeadshot) 4.5f else 3.2f, if (isHeadshot) Color(0xFFFFB703) else Color(0xFFFF4D5E), 0.35f, 0.35f))
    }

    if (newHp == 0) {
      val standingTeammates = actors.count { it.alive && !it.knocked && it.teamId == target.teamId && it.id != target.id }
      if (mode == GameMode.CLASSIC_SQUAD && !target.knocked && standingTeammates > 0) {
        killFeed.add(KillFeedItem("$attackerName knocked ${target.name}", attackerId == humanId || target.isHuman, 4f))
        popups.add(DamagePopup(target.x, target.y - 30f, "KNOCKED!", Color(0xFFFF9F1C), 0.85f, 0.85f, true))
        return target.copy(hp = 0, vest = 0, knocked = true, bleedTimer = 18f, reviveProgress = 0f, healTimer = 0f, hurtFlashTimer = 0.25f)
      }
      killFeed.add(KillFeedItem("$attackerName eliminated ${target.name}", attackerId == humanId || target.isHuman, 4f))
      return target.copy(hp = 0, vest = 0, alive = false, knocked = false, hurtFlashTimer = 0.25f)
    }
    return target.copy(hp = newHp, vest = newVest, hurtFlashTimer = 0.14f)
  }

  private fun shotSoundFor(w: GameWeapon): SoundEvent =
    when (w.weaponClass) {
      WeaponClass.SMG -> SoundEvent.SHOT_SMG
      WeaponClass.SHOTGUN -> SoundEvent.SHOT_SHOTGUN
      WeaponClass.SNIPER, WeaponClass.MARKSMAN -> SoundEvent.SHOT_SNIPER
      WeaponClass.AR -> SoundEvent.SHOT_AR
    }

  private fun streakLabel(count: Int): String =
    when (count) {
      1 -> "FIRST BLOOD!"
      2 -> "DOUBLE KILL!"
      3 -> "TRIPLE KILL!"
      4 -> "QUADRA KILL!"
      else -> "UNSTOPPABLE x$count!"
    }
}
