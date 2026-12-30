package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.GameCatalog
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.GraphicsQuality
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.MetricBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldCrest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessMint

@Composable
fun GameLobbyScreen(
  profile: PlayerProfileEntity,
  selectedMode: GameMode,
  selectedMap: GameMap,
  onSelectMode: (GameMode) -> Unit,
  onSelectMap: (GameMap) -> Unit,
  onToggleAimLock: (Boolean) -> Unit,
  onToggleSfx: (Boolean) -> Unit,
  onSelectGraphics: (GraphicsQuality) -> Unit,
  onPlayNow: () -> Unit,
  onOpenArmory: () -> Unit,
  onOpenSquad: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboard = LocalClipboardManager.current
  val gunSkin = GameCatalog.gunSkinById(profile.equippedGunSkinId)
  val glooSkin = GameCatalog.glooSkinById(profile.equippedGlooSkinId)
  val primaryW = GameCatalog.weaponById(profile.primaryWeaponId)
  val currentGraphics = GraphicsQuality.entries.firstOrNull { it.name == profile.graphicsQuality } ?: GraphicsQuality.HIGH

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Banner with Player Identity & Play Button
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10.5f)) {
            AsyncDrawableBanner(
              resId = R.drawable.img_hero_tactical,
              contentDescription = "Zone Apex battlefield lobby",
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      0f to ObsidianBg.copy(alpha = 0.65f),
                      0.5f to ObsidianBg.copy(alpha = 0.72f),
                      1f to ObsidianBg.copy(alpha = 0.96f),
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(16.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = ObsidianBg.copy(alpha = 0.78f),
                  shape = RoundedCornerShape(999.dp),
                  border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 12.dp, end = 2.dp),
                  ) {
                    Text(
                      text = "${profile.nickname} • UID ${profile.uid}",
                      style = MaterialTheme.typography.labelSmall,
                      color = CyberCyan,
                      fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                      onClick = {
                        clipboard.setText(AnnotatedString(profile.uid))
                        onShowMessage("UID ${profile.uid} copied")
                      },
                    ) {
                      Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UID", tint = CyberCyan, modifier = Modifier.size(16.dp))
                    }
                  }
                }
                StatusPill(
                  text = "${profile.coins}",
                  accentColor = GoldCrest,
                  containerColor = ObsidianBg.copy(alpha = 0.85f),
                  icon = Icons.Filled.MonetizationOn,
                )
              }

              Column {
                Text(
                  text = "ZONE APEX",
                  style = MaterialTheme.typography.displayMedium,
                  color = Color.White,
                )
                Text(
                  text = "${primaryW.name} (${gunSkin.name}) • ${glooSkin.name} Gloo",
                  style = MaterialTheme.typography.bodySmall,
                  color = gunSkin.primaryColor,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Button(
                    onClick = onPlayNow,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.3f).height(52.dp).testTag("lobby_play_button"),
                  ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PLAY ${selectedMode.label.uppercase()}", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  Surface(
                    color = ObsidianBg.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(0.7f).height(52.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onOpenSquad).testTag("lobby_room_button"),
                  ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Filled.Groups, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.width(5.dp))
                      Text("Room", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Career Quick Stats
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          MetricBadge("Booyahs", profile.wins.toString(), GoldCrest, Icons.Filled.EmojiEvents, Modifier.weight(1f))
          MetricBadge("Total Kills", profile.kills.toString(), SolarAmber, Icons.Filled.GpsFixed, Modifier.weight(1f))
          MetricBadge("Matches", profile.matches.toString(), CyberCyan, Icons.Filled.Public, Modifier.weight(1f))
        }
      }

      // Game Modes
      item {
        SectionHeader("Game Mode", "Choose Battleground or fast 4v4 Classic Squad")
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          GameMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            val accent = if (mode == GameMode.BATTLE_ROYALE) SolarAmber else CyberCyan
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.5.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
              modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { onSelectMode(mode) }.testTag("mode_${mode.name.lowercase()}"),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusPill(mode.badge, accent, ObsidianBg.copy(alpha = 0.65f))
                Spacer(Modifier.height(2.dp))
                Text(mode.label, style = MaterialTheme.typography.titleLarge, color = if (selected) accent else Color.White)
                Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
              }
            }
          }
        }
      }

      // Map Selection
      item {
        SectionHeader("Select Map", "Includes vehicles, loot crates & buildings")
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          GameMap.entries.forEach { m ->
            val selected = m == selectedMap
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (selected) m.groundAlt else MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.5.dp, if (selected) GoldCrest else MaterialTheme.colorScheme.outline),
              modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { onSelectMap(m) }.testTag("map_${m.name.lowercase()}"),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(m.label, style = MaterialTheme.typography.titleMedium, color = if (selected) GoldCrest else Color.White)
                Text(m.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
              }
            }
          }
        }
      }

      // Graphics & Aim Lock quick controls
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Smooth Aim Lock", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("Locks crosshair onto nearest enemy in range", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = profile.aimLockEnabled,
                onCheckedChange = onToggleAimLock,
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = SolarAmber),
                modifier = Modifier.testTag("lobby_aim_lock_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Combat SFX Audio", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("Synthesized gunshots, headshots, booms & revive", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = profile.sfxEnabled,
                onCheckedChange = onToggleSfx,
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = CyberCyan),
                modifier = Modifier.testTag("lobby_sfx_switch"),
              )
            }

            Text("Graphics Quality", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              GraphicsQuality.entries.forEach { g ->
                val selected = g == currentGraphics
                Surface(
                  color = if (selected) CyberCyan.copy(alpha = 0.18f) else ObsidianSurfaceHighest.copy(alpha = 0.55f),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, if (selected) CyberCyan else MaterialTheme.colorScheme.outline),
                  modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).clickable { onSelectGraphics(g) }.testTag("gfx_${g.name.lowercase()}"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(g.label, style = MaterialTheme.typography.labelLarge, color = if (selected) CyberCyan else Color.White, maxLines = 1)
                  }
                }
              }
            }
          }
        }
      }

      // Feature Highlights Strip
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          QuickTag("10 Guns", Icons.Filled.GpsFixed, SolarAmber, Modifier.weight(1f).clickable(onClick = onOpenArmory))
          QuickTag("3 Vehicles", Icons.Filled.DirectionsCar, GoldCrest, Modifier.weight(1f))
          QuickTag("Gloo Walls", Icons.Filled.Shield, SuccessMint, Modifier.weight(1f).clickable(onClick = onOpenArmory))
        }
      }

      // Honest offline multiplayer note
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianSurfaceHighest.copy(alpha = 0.5f),
          border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.WifiOff, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
              text = "Offline AI Squad Mode active (Firebase setup was declined). Enable Firebase anytime for live online friend matchmaking.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun QuickTag(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Color, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier.height(48.dp),
  ) {
    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
      Text(label, style = MaterialTheme.typography.labelLarge, color = accent, maxLines = 1)
    }
  }
}
