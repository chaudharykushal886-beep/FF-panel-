package com.example.data.model

enum class ScreenSize(val label: String, val detail: String) {
  COMPACT("Compact", "< 6.1\""),
  STANDARD("Standard", "6.1\"–6.5\""),
  LARGE("Large", "> 6.5\""),
}

enum class RamTier(val label: String, val detail: String) {
  LOW("Low", "2–3 GB"),
  MID("Mid", "4–6 GB"),
  FLAGSHIP("Flagship", "8+ GB"),
}

enum class Playstyle(val label: String, val summary: String) {
  BALANCED("Balanced", "Steady recoil & versatile range"),
  ONE_TAP("One-Tap", "Crisp upward drag responsiveness"),
  RUSH("Rush", "Fast close-range 180° turns"),
  SNIPER("Sniper", "Stable long-range micro tracking"),
}

data class SensitivitySettings(
  val general: Int = 162,
  val redDot: Int = 148,
  val scope2x: Int = 132,
  val scope4x: Int = 116,
  val sniperScope: Int = 78,
  val freeLook: Int = 118,
  val fireButtonSize: Int = 52,
  val dpiNote: String = "Default system width (recommended)",
) {
  fun toClipboardText(label: String): String =
    buildString {
      appendLine("AimLab Hub — $label")
      appendLine("General: $general")
      appendLine("Red Dot: $redDot")
      appendLine("2x Scope: $scope2x")
      appendLine("4x Scope: $scope4x")
      appendLine("Sniper Scope: $sniperScope")
      appendLine("Free Look: $freeLook")
      appendLine("Fire Button: $fireButtonSize%")
      append("DPI Note: $dpiNote")
    }
}

enum class ClawType(val label: String, val subtitle: String) {
  TWO_FINGER("2-Finger", "Classic thumbs"),
  THREE_FINGER("3-Finger", "Fast scope & crouch"),
  FOUR_FINGER("4-Finger", "Pro claw control"),
}

enum class HudControlRole {
  MOVE,
  FIRE,
  SCOPE,
  JUMP,
  CROUCH,
  GLOO,
  RELOAD,
  WEAPON,
}

data class HudControlNode(
  val label: String,
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val sizeLabel: String,
  val role: HudControlRole,
)

data class HudLayoutBlueprint(
  val clawType: ClawType,
  val title: String,
  val bestFor: String,
  val fireButtonRange: String,
  val controls: List<HudControlNode>,
  val tips: List<String>,
)

enum class AimMode(val label: String, val durationSeconds: Int, val tagline: String) {
  FLICK_TAP("Flick Tap", 30, "Hit appearing targets rapidly"),
  REACTION("Reaction", 0, "5 rounds • Tap on cyan flash"),
  PRECISION_DRAG("Drag Drill", 30, "Swipe up cleanly on rising targets"),
}

enum class TargetDifficulty(val label: String, val radiusFactor: Float, val speedFactor: Float) {
  EASY("Easy", 1.25f, 0.85f),
  NORMAL("Normal", 1.0f, 1.0f),
  PRO("Pro", 0.72f, 1.3f),
}

enum class WeaponCategory(val label: String) {
  ALL("All"),
  AR("AR"),
  SMG("SMG"),
  SHOTGUN("Shotgun"),
  MARKSMAN("Marksman"),
  SNIPER("Sniper"),
}

data class WeaponInfo(
  val id: String,
  val name: String,
  val category: WeaponCategory,
  val tier: String,
  val damage: Int,
  val rateOfFire: Int,
  val range: Int,
  val reloadSpeed: Int,
  val magazine: Int,
  val accuracy: Int,
  val armorPenetration: Int,
  val bestRangeLabel: String,
  val attachmentTip: String,
  val techniqueTip: String,
)

data class LoadoutCombo(
  val title: String,
  val roleTag: String,
  val primaryWeapon: String,
  val secondaryWeapon: String,
  val summary: String,
)

data class ProTip(
  val title: String,
  val tag: String,
  val body: String,
)
