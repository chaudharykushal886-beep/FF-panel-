package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.audio.SoundEvent
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.GlooSkin
import com.example.game.model.GunSkin
import com.example.game.model.VehicleType

data class Vec2(val x: Float, val y: Float)

data class BuildingRect(
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
  val roofAccent: Int = 0,
)

data class TreeProp(
  val x: Float,
  val y: Float,
  val radius: Float,
)

enum class DropPhase {
  IN_PLANE,
  PARACHUTING,
  GROUNDED,
}

data class DropPlaneState(
  val active: Boolean,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val angleRad: Float,
)

data class AirdropCrate(
  val id: String,
  val x: Float,
  val y: Float,
  val altitude: Float, // 1f = high sky, 0f = landed
  val looted: Boolean = false,
  val weaponId: String = "awm",
)

data class GrenadeEntity(
  val id: String,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val fuseRemaining: Float,
  val maxFuse: Float = 2.0f,
  val blastRadius: Float = 138f,
  val ownerId: String,
  val ownerTeamId: Int,
)

data class ExplosionRing(
  val x: Float,
  val y: Float,
  val radius: Float,
  val life: Float,
  val maxLife: Float = 0.42f,
)

data class PlayerActor(
  val id: String,
  val name: String,
  val teamId: Int, // 0 = player squad, 1+ = enemies
  val isHuman: Boolean,
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val radius: Float = 18f,
  val hp: Int = 200,
  val maxHp: Int = 200,
  val vest: Int = 50,
  val maxVest: Int = 100,
  val alive: Boolean = true,
  val knocked: Boolean = false,
  val bleedTimer: Float = 0f,
  val reviveProgress: Float = 0f,
  val primaryWeaponId: String,
  val secondaryWeaponId: String,
  val activeSlot: Int = 0,
  val ammoInMag: Int,
  val reloadTimer: Float = 0f,
  val fireCooldown: Float = 0f,
  val glooWalls: Int = 4,
  val medkits: Int = 2,
  val grenades: Int = 2,
  val healTimer: Float = 0f,
  val kills: Int = 0,
  val gunSkin: GunSkin,
  val glooSkin: GlooSkin,
  val inVehicleId: String? = null,
  val muzzleFlashTimer: Float = 0f,
  val hurtFlashTimer: Float = 0f,
  val dashCooldown: Float = 0f,
  val botGlooCooldown: Float = 0f,
  val botThinkTimer: Float = 0f,
) {
  val activeWeaponId: String get() = if (activeSlot == 0) primaryWeaponId else secondaryWeaponId
}

data class VehicleEntity(
  val id: String,
  val type: VehicleType,
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val speed: Float = 0f,
  val hp: Int = type.maxHp,
  val maxHp: Int = type.maxHp,
  val driverId: String? = null,
) {
  val alive: Boolean get() = hp > 0
}

data class GlooWallEntity(
  val id: String,
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val width: Float = 86f,
  val thickness: Float = 14f,
  val hp: Int = 180,
  val maxHp: Int = 180,
  val skin: GlooSkin,
  val ownerTeamId: Int,
)

enum class LootKind { MEDKIT, GLOO, VEST, GRENADE, WEAPON }

data class LootCrate(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: LootKind,
  val weaponId: String? = null,
  val label: String,
  val picked: Boolean = false,
)

data class BulletEntity(
  val x: Float,
  val y: Float,
  val prevX: Float,
  val prevY: Float,
  val vx: Float,
  val vy: Float,
  val damage: Int,
  val ownerId: String,
  val ownerTeamId: Int,
  val color: Color,
  val lifeRemaining: Float,
  val headshotChance: Float,
)

data class DamagePopup(
  val x: Float,
  val y: Float,
  val text: String,
  val color: Color,
  val life: Float,
  val maxLife: Float,
  val isHeadshot: Boolean,
)

data class Particle(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val color: Color,
  val life: Float,
  val maxLife: Float,
)

data class KillFeedItem(
  val text: String,
  val highlight: Boolean,
  val ttl: Float,
)

data class MatchResultSummary(
  val mode: GameMode,
  val victory: Boolean,
  val rank: Int,
  val totalPlayers: Int,
  val kills: Int,
  val damageDealt: Int,
  val roundsWon: Int,
  val enemyRoundsWon: Int,
  val coinsEarned: Int,
)

data class GameControlsInput(
  val moveX: Float = 0f,
  val moveY: Float = 0f,
  val aimX: Float = 0f,
  val aimY: Float = 0f,
  val manualAimActive: Boolean = false,
  val firing: Boolean = false,
  val reviving: Boolean = false,
  val aimLockEnabled: Boolean = true,
)

data class GameWorldState(
  val mode: GameMode,
  val map: GameMap,
  val worldSize: Float,
  val actors: List<PlayerActor>,
  val vehicles: List<VehicleEntity>,
  val glooWalls: List<GlooWallEntity>,
  val lootCrates: List<LootCrate>,
  val airdrops: List<AirdropCrate>,
  val grenades: List<GrenadeEntity>,
  val explosions: List<ExplosionRing>,
  val bullets: List<BulletEntity>,
  val popups: List<DamagePopup>,
  val particles: List<Particle>,
  val buildings: List<BuildingRect>,
  val trees: List<TreeProp>,
  val killFeed: List<KillFeedItem>,
  val dropPhase: DropPhase,
  val parachuteAltitude: Float, // 1f -> 0f
  val dropPlane: DropPlaneState,
  val airdropTimerSec: Float,
  val zoneCenterX: Float,
  val zoneCenterY: Float,
  val zoneRadius: Float,
  val nextZoneRadius: Float,
  val zoneTimerSec: Float,
  val zonePhase: Int,
  val lockedTargetId: String?,
  val nearbyVehicleId: String?,
  val nearbyKnockedAllyId: String?,
  val hitMarkerTimer: Float,
  val hitMarkerHeadshot: Boolean,
  val killstreakCount: Int,
  val killstreakTimer: Float,
  val killstreakText: String?,
  val cameraX: Float,
  val cameraY: Float,
  val screenShake: Float,
  val humanDamageDealt: Int,
  val roundNumber: Int,
  val squadRoundsWon: Int,
  val enemyRoundsWon: Int,
  val roundBannerText: String?,
  val roundBannerTimer: Float,
  val matchResult: MatchResultSummary?,
  val tickCounter: Long,
  val pendingSounds: List<SoundEvent> = emptyList(),
)
