package com.example.data.reference

import com.example.data.model.Playstyle
import com.example.data.model.ProTip
import com.example.data.model.RamTier
import com.example.data.model.ScreenSize
import com.example.data.model.SensitivitySettings

object SensitivityCalculator {
  fun calculate(
    screenSize: ScreenSize,
    ramTier: RamTier,
    playstyle: Playstyle,
  ): SensitivitySettings {
    var general = 158
    var redDot = 144
    var scope2x = 128
    var scope4x = 112
    var sniperScope = 76
    var freeLook = 116
    var fireButton = 52

    when (screenSize) {
      ScreenSize.COMPACT -> {
        general += 12
        redDot += 10
        scope2x += 6
        fireButton -= 5
      }
      ScreenSize.STANDARD -> {
        // baseline
      }
      ScreenSize.LARGE -> {
        general -= 8
        redDot -= 6
        scope2x -= 6
        scope4x -= 6
        fireButton += 4
      }
    }

    when (ramTier) {
      RamTier.LOW -> {
        general += 16
        redDot += 14
        scope2x += 10
        scope4x += 8
        sniperScope += 4
        freeLook += 10
      }
      RamTier.MID -> {
        general += 4
        redDot += 4
      }
      RamTier.FLAGSHIP -> {
        general -= 6
        redDot -= 4
        sniperScope -= 6
      }
    }

    when (playstyle) {
      Playstyle.BALANCED -> {
        // balanced defaults
      }
      Playstyle.ONE_TAP -> {
        general += 12
        redDot += 14
        fireButton -= 4
      }
      Playstyle.RUSH -> {
        general += 16
        redDot += 8
        freeLook += 16
        fireButton += 2
      }
      Playstyle.SNIPER -> {
        general -= 6
        scope4x -= 10
        sniperScope -= 14
      }
    }

    val dpiNote =
      when {
        ramTier == RamTier.LOW && screenSize == ScreenSize.COMPACT ->
          "Default works safely; keep DPI under 500 to avoid UI bugs."
        ramTier == RamTier.FLAGSHIP ->
          "Leave default DPI; enable high touch sampling / 90–120Hz."
        playstyle == Playstyle.ONE_TAP ->
          "Stay near default width (or +20–60 DPI max for comfort)."
        else -> "Keep standard system DPI for reliable touch accuracy."
      }

    return SensitivitySettings(
      general = general.coerceIn(70, 200),
      redDot = redDot.coerceIn(65, 200),
      scope2x = scope2x.coerceIn(55, 195),
      scope4x = scope4x.coerceIn(45, 185),
      sniperScope = sniperScope.coerceIn(30, 160),
      freeLook = freeLook.coerceIn(60, 200),
      fireButtonSize = fireButton.coerceIn(38, 68),
      dpiNote = dpiNote,
    )
  }

  val proTips =
    listOf(
      ProTip(
        title = "Consistent Fire Button Position",
        tag = "Drag Aim",
        body =
          "Place the fire button slightly lower on the right thumb arc so you have clean upward travel space when dragging toward head level.",
      ),
      ProTip(
        title = "Calibrate in Training Ground",
        tag = "Routine",
        body =
          "After changing sensitivity, spend 5 minutes tracking moving bots. Adjust General by ±5 only if your crosshair overshoots or stalls.",
      ),
      ProTip(
        title = "Fair Play & Account Safety",
        tag = "Account",
        body =
          "Never install third-party panels, scripts, or modified APKs. Stick to official in-game settings and physical practice to keep your account 100% safe.",
      ),
      ProTip(
        title = "Reset Recoil Between Bursts",
        tag = "Accuracy",
        body =
          "For ARs and SMGs, tap 4–6 shots then briefly lift or crouch-peek so bullet spread resets tightly before the next burst.",
      ),
      ProTip(
        title = "Gloo Wall Muscle Memory",
        tag = "Defense",
        body =
          "Put the Gloo Wall button within instant left-thumb or index-finger reach so you can drop cover immediately after taking a shot.",
      ),
    )
}
