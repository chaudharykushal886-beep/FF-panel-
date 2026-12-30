package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.audio.SoundEngine
import com.example.game.engine.BattleEngine
import com.example.game.engine.DropPhase
import com.example.game.engine.GameControlsInput
import com.example.game.engine.MatchResultSummary
import com.example.game.model.GameCatalog
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.GlooSkin
import com.example.game.model.GraphicsQuality
import com.example.game.model.GunSkin
import com.example.game.model.RoomConfig
import com.example.game.render.BattleWorldCanvas
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.GoldCrest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessMint
import kotlin.math.hypot

@Composable
fun GameMatchScreen(
  mode: GameMode,
  map: GameMap,
  playerName: String,
  primaryWeaponId: String,
  secondaryWeaponId: String,
  gunSkin: GunSkin,
  glooSkin: GlooSkin,
  initialAimLock: Boolean,
  sfxEnabled: Boolean,
  graphicsQuality: GraphicsQuality,
  customRoom: RoomConfig?,
  onToggleSfx: (Boolean) -> Unit,
  onMatchFinished: (MatchResultSummary) -> Unit,
  onExit: () -> Unit,
) {
  BackHandler { onExit() }

  val context = LocalContext.current
  val soundEngine = remember { SoundEngine() }
  LaunchedEffect(sfxEnabled) { soundEngine.enabled = sfxEnabled }

  // Force landscape during active match, restore portrait on exit
  DisposableEffect(Unit) {
    val activity = context.findActivity()
    val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    onDispose {
      if (activity != null && !activity.isChangingConfigurations) {
        activity.requestedOrientation =
          if (prev == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else prev
      }
    }
  }

  var engineKey by remember { mutableStateOf(0) }
  val engine =
    remember(engineKey, mode, map, primaryWeaponId, secondaryWeaponId, gunSkin, glooSkin, customRoom) {
      BattleEngine(
        mode = mode,
        map = map,
        humanName = playerName,
        primaryWeaponId = primaryWeaponId,
        secondaryWeaponId = secondaryWeaponId,
        humanGunSkin = gunSkin,
        humanGlooSkin = glooSkin,
        customRoom = customRoom,
      )
    }

  var world by remember(engine) { mutableStateOf(engine.state) }
  var moveX by remember { mutableFloatStateOf(0f) }
  var moveY by remember { mutableFloatStateOf(0f) }
  var aimX by remember { mutableFloatStateOf(0f) }
  var aimY by remember { mutableFloatStateOf(0f) }
  var manualAimActive by remember { mutableStateOf(false) }
  var firing by remember { mutableStateOf(false) }
  var reviving by remember { mutableStateOf(false) }
  var aimLock by remember { mutableStateOf(initialAimLock && (customRoom?.aimLockAllowed ?: true)) }
  var reportedResult by remember(engine) { mutableStateOf(false) }

  LaunchedEffect(engine) {
    var lastFrame = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastFrame != 0L) {
          val dt = (now - lastFrame) / 1_000_000_000f
          engine.step(
            dt,
            GameControlsInput(
              moveX = moveX,
              moveY = moveY,
              aimX = aimX,
              aimY = aimY,
              manualAimActive = manualAimActive,
              firing = firing,
              reviving = reviving,
              aimLockEnabled = aimLock,
            ),
          )
          engine.consumeSounds().forEach { soundEngine.play(it) }
          world = engine.state
          val res = world.matchResult
          if (res != null && !reportedResult) {
            reportedResult = true
            onMatchFinished(res)
          }
        }
        lastFrame = now
      }
    }
  }

  val human = world.actors.firstOrNull { it.isHuman }
  val aliveCount = world.actors.count { it.alive }
  val activeWeapon = human?.let { GameCatalog.weaponById(it.activeWeaponId) }

  Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
    BattleWorldCanvas(world = world, graphicsQuality = graphicsQuality, modifier = Modifier.fillMaxSize())

    Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
      // Top Status Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          HudChip(
            label = if (mode == GameMode.BATTLE_ROYALE) "ALIVE" else "SCORE",
            value = if (mode == GameMode.BATTLE_ROYALE) aliveCount.toString() else "${world.squadRoundsWon}:${world.enemyRoundsWon}",
            accent = SolarAmber,
          )
          HudChip("KILLS", (human?.kills ?: 0).toString(), GoldCrest)
          HudChip("ZONE", "${world.zoneTimerSec.toInt()}s", CyberCyan)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { onToggleSfx(!sfxEnabled) },
            modifier = Modifier.clip(CircleShape).background(ObsidianBg.copy(alpha = 0.72f)).testTag("match_sfx_toggle"),
          ) {
            Icon(
              imageVector = if (sfxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
              contentDescription = "Toggle SFX",
              tint = if (sfxEnabled) CyberCyan else Color.Gray,
            )
          }
          IconButton(
            onClick = onExit,
            modifier = Modifier.clip(CircleShape).background(ObsidianBg.copy(alpha = 0.72f)).testTag("match_exit_button"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Leave match", tint = Color.White)
          }
        }
      }

      // Kill Feed
      Column(
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 56.dp, end = 12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        world.killFeed.forEach { kf ->
          Surface(
            color = if (kf.highlight) SolarAmber.copy(alpha = 0.85f) else ObsidianBg.copy(alpha = 0.72f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(kf.text, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
          }
        }
      }

      // Killstreak / Round Banner
      val banner = world.killstreakText ?: world.roundBannerText
      AnimatedVisibility(
        visible = !banner.isNullOrBlank(),
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 52.dp),
      ) {
        Surface(
          color = ObsidianBg.copy(alpha = 0.86f),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.5.dp, if (world.killstreakText != null) SolarAmber else GoldCrest),
        ) {
          Text(banner ?: "", style = MaterialTheme.typography.titleLarge, color = GoldCrest, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        }
      }

      // Knocked Warning Banner
      if (human?.knocked == true && world.matchResult == null) {
        Surface(
          color = DangerCoral.copy(alpha = 0.88f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.align(Alignment.Center),
        ) {
          Text(
            text = "KNOCKED! Wait for squad revive (${human.bleedTimer.toInt()}s)",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }

      // Plane Drop Jump Button
      if (world.dropPhase == DropPhase.IN_PLANE && world.matchResult == null) {
        Button(
          onClick = { engine.jumpFromPlane() },
          colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp).height(56.dp).testTag("plane_jump_button"),
        ) {
          Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(22.dp))
          Spacer(Modifier.width(8.dp))
          Text("JUMP NOW", style = MaterialTheme.typography.titleLarge)
        }
      }

      // Left Movement Joystick
      if (world.matchResult == null && world.dropPhase != DropPhase.IN_PLANE) {
        VirtualStick(
          onMove = { dx, dy, _ -> moveX = dx; moveY = dy },
          ringColor = CyberCyan,
          knobColor = SolarAmber,
          sizeDp = 122,
          modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 18.dp),
          tag = "virtual_joystick",
        )
      }

      // Bottom-Center HP / Vest / Weapon Slots Strip
      if (human != null && world.matchResult == null && world.dropPhase == DropPhase.GROUNDED) {
        Column(
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WeaponSlotButton(GameCatalog.weaponById(human.primaryWeaponId).name, human.activeSlot == 0, gunSkin.primaryColor) { engine.switchWeapon(0) }
            WeaponSlotButton(GameCatalog.weaponById(human.secondaryWeaponId).name, human.activeSlot == 1, gunSkin.primaryColor) { engine.switchWeapon(1) }
          }
          Surface(color = ObsidianBg.copy(alpha = 0.84f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFF2C3648))) {
            Column(modifier = Modifier.width(200.dp).padding(horizontal = 10.dp, vertical = 5.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                  text = if (human.healTimer > 0f) "HEALING..." else "HP ${human.hp}/${human.maxHp}",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (human.hp < 65) DangerCoral else SuccessMint,
                  fontWeight = FontWeight.Bold,
                )
                Text(if (human.reloadTimer > 0f) "RELOAD" else "${human.ammoInMag}/${activeWeapon?.magSize ?: 30}", style = MaterialTheme.typography.labelSmall, color = GoldCrest)
              }
              Spacer(Modifier.height(3.dp))
              Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF273040))) {
                Box(modifier = Modifier.fillMaxWidth((human.hp.toFloat() / human.maxHp.toFloat()).coerceIn(0f, 1f)).height(6.dp).background(if (human.hp < 65) DangerCoral else SuccessMint))
              }
              Spacer(Modifier.height(2.dp))
              Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF1E2532))) {
                Box(modifier = Modifier.fillMaxWidth((human.vest.toFloat() / human.maxVest.toFloat()).coerceIn(0f, 1f)).height(4.dp).background(CyberCyan))
              }
            }
          }
        }
      }

      // Right Landscape Combat Controls + Manual Aim Pad
      if (human != null && !human.knocked && world.matchResult == null && world.dropPhase == DropPhase.GROUNDED) {
        Row(
          modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Bottom,
        ) {
          // Utility column: Medkit, Frag Grenade, Contextual Drive/Revive
          Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
            AnimatedVisibility(visible = world.nearbyKnockedAllyId != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessMint,
                modifier =
                  Modifier.height(48.dp)
                    .pointerInput(Unit) {
                      detectTapGestures(onPress = { reviving = true; tryAwaitRelease(); reviving = false })
                    }
                    .testTag("revive_ally_button"),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("HOLD REVIVE", style = MaterialTheme.typography.labelLarge, color = ObsidianBg)
                }
              }
            }

            AnimatedVisibility(visible = world.nearbyVehicleId != null || human.inVehicleId != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = GoldCrest,
                modifier = Modifier.height(48.dp).clip(RoundedCornerShape(14.dp)).clickable { engine.toggleVehicle() }.testTag("vehicle_toggle_button"),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                  Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(5.dp))
                  Text(if (human.inVehicleId != null) "EXIT" else "DRIVE", style = MaterialTheme.typography.labelLarge, color = ObsidianBg)
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ActionCircleButton(Icons.Filled.LocalHospital, "${human.medkits}", SuccessMint, human.medkits > 0, { engine.useMedkit() }, "medkit_button")
              ActionCircleButton(Icons.Filled.Whatshot, "${human.grenades}", DangerCoral, human.grenades > 0, { engine.throwGrenade() }, "grenade_button")
              ActionCircleButton(Icons.Filled.Shield, "${human.glooWalls}", glooSkin.borderColor, human.glooWalls > 0, { engine.deployGlooWall() }, "deploy_gloo_button")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ActionCircleButton(Icons.Filled.GpsFixed, if (aimLock) "LOCK" else "FREE", if (aimLock) GoldCrest else Color.Gray, aimLock, { aimLock = !aimLock }, "aim_lock_toggle")
              ActionCircleButton(Icons.Filled.FlashOn, "DASH", CyberCyan, human.dashCooldown <= 0f, { engine.triggerDash() }, "dash_button")
              ActionCircleButton(Icons.Filled.Refresh, "RLD", Color.White, human.reloadTimer <= 0f, { engine.triggerReload() }, "reload_button")
            }
          }

          // Right-Thumb Manual Aim Pad + Fire Button
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VirtualStick(
              onMove = { dx, dy, active ->
                aimX = dx; aimY = dy; manualAimActive = active
              },
              ringColor = GoldCrest,
              knobColor = CyberCyan,
              sizeDp = 76,
              tag = "manual_aim_pad",
              label = "AIM",
            )
            Surface(
              shape = CircleShape,
              color = if (firing) SolarAmber else SolarAmber.copy(alpha = 0.88f),
              border = BorderStroke(3.dp, Color.White.copy(alpha = if (firing) 0.9f else 0.45f)),
              modifier =
                Modifier.size(78.dp)
                  .pointerInput(Unit) {
                    detectTapGestures(onPress = { firing = true; tryAwaitRelease(); firing = false })
                  }
                  .testTag("fire_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text("FIRE", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1A0800), fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // Match Result Overlay
      val result = world.matchResult
      if (result != null) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg.copy(alpha = 0.84f)), contentAlignment = Alignment.Center) {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, if (result.victory) GoldCrest else DangerCoral),
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp).width(460.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = if (result.victory) GoldCrest else DangerCoral, modifier = Modifier.size(46.dp))
              Text(
                text =
                  if (result.victory) "BOOYAH! VICTORY"
                  else if (result.mode == GameMode.BATTLE_ROYALE) "RANK #${result.rank} / ${result.totalPlayers}"
                  else "DEFEAT ${result.roundsWon}-${result.enemyRoundsWon}",
                style = MaterialTheme.typography.headlineLarge,
                color = if (result.victory) GoldCrest else Color.White,
              )
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HudChip("KILLS", result.kills.toString(), SolarAmber, Modifier.weight(1f))
                HudChip("DAMAGE", result.damageDealt.toString(), CyberCyan, Modifier.weight(1f))
                HudChip("COINS", "+${result.coinsEarned}", GoldCrest, Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onExit, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) { Text("Lobby") }
                Button(
                  onClick = { reportedResult = false; engineKey += 1 },
                  colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1f).height(48.dp),
                ) {
                  Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Play Again")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VirtualStick(
  onMove: (Float, Float, Boolean) -> Unit,
  ringColor: Color,
  knobColor: Color,
  sizeDp: Int,
  tag: String,
  label: String? = null,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val maxDistPx = with(density) { (sizeDp * 0.33f).dp.toPx() }
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier =
      modifier
        .size(sizeDp.dp)
        .pointerInput(Unit) {
          detectDragGestures(
            onDragEnd = { knobOffset = Offset.Zero; onMove(0f, 0f, false) },
            onDragCancel = { knobOffset = Offset.Zero; onMove(0f, 0f, false) },
            onDrag = { change, dragAmount ->
              change.consume()
              val next = knobOffset + dragAmount
              val mag = hypot(next.x, next.y)
              val clamped = if (mag > maxDistPx) next * (maxDistPx / mag) else next
              knobOffset = clamped
              onMove(clamped.x / maxDistPx, clamped.y / maxDistPx, true)
            },
          )
        }
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val c = Offset(size.width / 2f, size.height / 2f)
      val rOuter = size.minDimension * 0.46f
      val rKnob = size.minDimension * 0.21f
      drawCircle(Color(0x660E1117), rOuter, c)
      drawCircle(ringColor.copy(alpha = 0.72f), rOuter, c, style = Stroke(2.dp.toPx()))
      drawCircle(knobColor.copy(alpha = 0.85f), rKnob, c + knobOffset)
      drawCircle(Color.White.copy(alpha = 0.7f), rKnob, c + knobOffset, style = Stroke(1.8.dp.toPx()))
    }
    if (label != null) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun ActionCircleButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accent: Color,
  active: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    shape = CircleShape,
    color = if (active) ObsidianBg.copy(alpha = 0.86f) else ObsidianBg.copy(alpha = 0.45f),
    border = BorderStroke(1.8.dp, if (active) accent else Color(0xFF434C5E)),
    modifier = Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onClick).testTag(tag),
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
      Icon(icon, contentDescription = label, tint = if (active) accent else Color(0xFF6B778D), modifier = Modifier.size(18.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun WeaponSlotButton(name: String, active: Boolean, accent: Color, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) accent.copy(alpha = 0.25f) else ObsidianBg.copy(alpha = 0.7f),
    border = BorderStroke(1.5.dp, if (active) accent else Color(0xFF2C3648)),
    modifier = Modifier.height(48.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
      Text(name, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else Color(0xFF9AA7BD), fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun HudChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = ObsidianBg.copy(alpha = 0.82f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA7BD))
      Text(value, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
