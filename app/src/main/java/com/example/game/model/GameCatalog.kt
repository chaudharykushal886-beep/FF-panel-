package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class GameMode(val label: String, val subtitle: String, val badge: String) {
  BATTLE_ROYALE("Battleground", "16 fighters • Zone shrink • Loot & vehicles", "BR SOLO/SQUAD"),
  CLASSIC_SQUAD("Classic Squad", "4v4 fast tactical rounds • First to 3 wins", "4V4 CLASH"),
}

enum class GameMap(
  val label: String,
  val subtitle: String,
  val groundBase: Color,
  val groundAlt: Color,
  val roadColor: Color,
  val waterColor: Color,
  val foliageColor: Color,
  val buildingRoof: Color,
) {
  EMERALD_ISLAND(
    label = "Emerald Island",
    subtitle = "Lush hills, town roads & coastal bridge",
    groundBase = Color(0xFF1D3326),
    groundAlt = Color(0xFF233D2E),
    roadColor = Color(0xFF2C313A),
    waterColor = Color(0xFF0E2C42),
    foliageColor = Color(0xFF2B6240),
    buildingRoof = Color(0xFF3E4654),
  ),
  SOLAR_CANYON(
    label = "Solar Canyon",
    subtitle = "Sun-scorched dunes, highway & desert outpost",
    groundBase = Color(0xFF3B2D1F),
    groundAlt = Color(0xFF473626),
    roadColor = Color(0xFF313136),
    waterColor = Color(0xFF173642),
    foliageColor = Color(0xFF4B6B38),
    buildingRoof = Color(0xFF5A4E43),
  ),
}

enum class GraphicsQuality(val label: String, val showShadows: Boolean, val particleScale: Float, val detailGrid: Boolean) {
  SMOOTH("Smooth", false, 0.5f, false),
  BALANCED("Balanced", true, 0.85f, true),
  HIGH("High Ultra", true, 1.35f, true),
}

enum class WeaponClass(val label: String) {
  AR("AR"),
  SMG("SMG"),
  SHOTGUN("Shotgun"),
  MARKSMAN("Marksman"),
  SNIPER("Sniper"),
}

data class GameWeapon(
  val id: String,
  val name: String,
  val weaponClass: WeaponClass,
  val damage: Int,
  val fireCooldownSec: Float,
  val range: Float,
  val magSize: Int,
  val reloadSec: Float,
  val bulletSpeed: Float,
  val pellets: Int = 1,
  val spreadDeg: Float = 2.0f,
  val headshotChance: Float = 0.22f,
  val statDamageBar: Int,
  val statRofBar: Int,
  val statRangeBar: Int,
)

data class GunSkin(
  val id: String,
  val name: String,
  val rarity: String,
  val cost: Int,
  val primaryColor: Color,
  val tracerColor: Color,
  val glowColor: Color,
  val bonusText: String,
)

data class GlooSkin(
  val id: String,
  val name: String,
  val cost: Int,
  val fillColor: Color,
  val borderColor: Color,
  val glowColor: Color,
)

enum class VehicleType(
  val label: String,
  val maxSpeed: Float,
  val maxHp: Int,
  val length: Float,
  val width: Float,
  val bodyColor: Color,
  val accentColor: Color,
) {
  BUGGY("Dune Buggy", 390f, 220, 62f, 36f, Color(0xFFD4A024), Color(0xFF1F242D)),
  COUPE("Apex Coupe", 470f, 180, 70f, 34f, Color(0xFFFF4D38), Color(0xFF2CE6D2)),
  SUV("Titan SUV", 310f, 380, 78f, 44f, Color(0xFF3E4E5E), Color(0xFFFF6B2B)),
}

data class RoomConfig(
  val roomCode: String,
  val hostUid: String,
  val hostName: String,
  val mode: GameMode,
  val map: GameMap,
  val startingHp: Int = 200,
  val glooPerPlayer: Int = 4,
  val aimLockAllowed: Boolean = true,
)

object GameCatalog {
  val weapons =
    listOf(
      GameWeapon("scar", "SCAR", WeaponClass.AR, 24, 0.145f, 460f, 30, 1.55f, 920f, 1, 2.2f, 0.24f, 60, 72, 74),
      GameWeapon("ak47", "AK-47", WeaponClass.AR, 31, 0.19f, 480f, 30, 1.75f, 900f, 1, 3.6f, 0.28f, 78, 58, 78),
      GameWeapon("m4a1", "M4A1", WeaponClass.AR, 22, 0.15f, 510f, 32, 1.45f, 960f, 1, 1.6f, 0.25f, 56, 70, 84),
      GameWeapon("groza", "GROZA", WeaponClass.AR, 30, 0.135f, 500f, 30, 1.5f, 980f, 1, 1.8f, 0.30f, 76, 80, 82),
      GameWeapon("mp40", "MP40", WeaponClass.SMG, 18, 0.088f, 290f, 24, 1.25f, 820f, 1, 4.2f, 0.22f, 48, 96, 42),
      GameWeapon("ump", "UMP", WeaponClass.SMG, 21, 0.115f, 340f, 30, 1.35f, 860f, 1, 3.0f, 0.24f, 54, 84, 52),
      GameWeapon("m1887", "M1887", WeaponClass.SHOTGUN, 22, 0.62f, 185f, 2, 1.45f, 760f, 5, 11.5f, 0.20f, 98, 42, 26),
      GameWeapon("m1014", "M1014", WeaponClass.SHOTGUN, 17, 0.44f, 170f, 6, 1.8f, 720f, 5, 13.0f, 0.18f, 88, 56, 22),
      GameWeapon("woodpecker", "Woodpecker", WeaponClass.MARKSMAN, 52, 0.38f, 610f, 12, 1.6f, 1150f, 1, 1.0f, 0.38f, 86, 48, 90),
      GameWeapon("awm", "AWM", WeaponClass.SNIPER, 96, 0.92f, 760f, 5, 1.95f, 1400f, 1, 0.3f, 0.45f, 100, 26, 100),
    )

  val gunSkins =
    listOf(
      GunSkin("default", "Carbon Spec", "Common", 0, Color(0xFFB0BAC9), Color(0xFFFFD166), Color(0x44FFFFFF), "Classic clean steel"),
      GunSkin("magma", "Magma Dragon", "Mythic", 0, Color(0xFFFF6B2B), Color(0xFFFF9F1C), Color(0x88FF6B2B), "Flame tracer & amber glow"),
      GunSkin("cyber", "Cyber Frost", "Legendary", 450, Color(0xFF2CE6D2), Color(0xFF56F0FF), Color(0x882CE6D2), "Electric cyan energy trail"),
      GunSkin("royal", "Golden Royal", "Legendary", 700, Color(0xFFFFB703), Color(0xFFFFE066), Color(0x88FFB703), "Gold-plated prestige beam"),
      GunSkin("viper", "Crimson Viper", "Epic", 500, Color(0xFFFF4D5E), Color(0xFFFF758F), Color(0x88FF4D5E), "Neon coral high-contrast burst"),
      GunSkin("emerald", "Emerald Shadow", "Epic", 550, Color(0xFF2BD98E), Color(0xFF6EF5B5), Color(0x882BD98E), "Jade plasma silent shimmer"),
    )

  val glooSkins =
    listOf(
      GlooSkin("cryo", "Cryo Ice", 0, Color(0xCC2CE6D2), Color(0xFFC2FFF7), Color(0x662CE6D2)),
      GlooSkin("lava", "Obsidian Lava", 350, Color(0xCCFF6B2B), Color(0xFFFFC18A), Color(0x66FF6B2B)),
      GlooSkin("aegis", "Gold Aegis", 500, Color(0xCCFFB703), Color(0xFFFFF0A6), Color(0x66FFB703)),
      GlooSkin("neon", "Neon Matrix", 400, Color(0xCC2BD98E), Color(0xFFB5FFDC), Color(0x662BD98E)),
    )

  fun weaponById(id: String): GameWeapon = weapons.firstOrNull { it.id == id } ?: weapons.first()
  fun gunSkinById(id: String): GunSkin = gunSkins.firstOrNull { it.id == id } ?: gunSkins.first()
  fun glooSkinById(id: String): GlooSkin = glooSkins.firstOrNull { it.id == id } ?: glooSkins.first()
}
