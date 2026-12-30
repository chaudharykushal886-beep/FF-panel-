package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.RoomConfig
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldCrest
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.SolarAmber
import kotlin.random.Random

@Composable
fun RoomSquadScreen(
  profile: PlayerProfileEntity,
  onUpdateNickname: (String) -> Unit,
  onLaunchRoom: (RoomConfig) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboard = LocalClipboardManager.current
  var teamCode by remember { mutableStateOf((100000 + Random.nextInt(899999)).toString()) }
  var joinCodeInput by remember { mutableStateOf("") }
  var roomCode by remember { mutableStateOf("APEX-${100 + Random.nextInt(899)}") }
  var roomMode by remember { mutableStateOf(GameMode.CLASSIC_SQUAD) }
  var roomMap by remember { mutableStateOf(GameMap.EMERALD_ISLAND) }
  var roomHp by remember { mutableIntStateOf(200) }
  var roomGloo by remember { mutableIntStateOf(6) }
  var allowAimLock by remember { mutableStateOf(true) }
  var showEditName by remember { mutableStateOf(false) }
  var nameInput by remember { mutableStateOf(profile.nickname) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeader(
          title = "Squad, UID & Custom Room",
          subtitle = "Share UID/codes or launch customized bot squad rooms",
        )
      }

      // Honest notice about online sync
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ObsidianSurfaceHighest.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, GoldCrest.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.WifiOff, contentDescription = null, tint = GoldCrest, modifier = Modifier.size(18.dp).padding(top = 2.dp))
            Spacer(Modifier.width(10.dp))
            Text(
              text = "Offline Local Mode: Live internet multiplayer with real friends requires Firebase setup. Custom Rooms & Team Codes currently launch local AI squad matches.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Player UID Card
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(profile.nickname, style = MaterialTheme.typography.headlineSmall, color = Color.White)
              Text("UID: ${profile.uid}", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
            }
            IconButton(onClick = {
              nameInput = profile.nickname
              showEditName = true
            }) {
              Icon(Icons.Filled.Edit, contentDescription = "Edit nickname", tint = SolarAmber)
            }
            IconButton(onClick = {
              clipboard.setText(AnnotatedString(profile.uid))
              onShowMessage("UID copied: ${profile.uid}")
            }) {
              Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UID", tint = CyberCyan)
            }
          }
        }
      }

      // Team Code Card
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Groups, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text("Squad Team Code", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = teamCode,
                style = MaterialTheme.typography.headlineLarge,
                color = SolarAmber,
                fontWeight = FontWeight.Bold,
              )
              Row {
                IconButton(onClick = { teamCode = (100000 + Random.nextInt(899999)).toString() }) {
                  Icon(Icons.Filled.Refresh, contentDescription = "New team code", tint = Color.White)
                }
                IconButton(onClick = {
                  clipboard.setText(AnnotatedString(teamCode))
                  onShowMessage("Team code $teamCode copied")
                }) {
                  Icon(Icons.Filled.ContentCopy, contentDescription = "Copy team code", tint = CyberCyan)
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedTextField(
                value = joinCodeInput,
                onValueChange = { joinCodeInput = it.uppercase().take(10) },
                singleLine = true,
                placeholder = { Text("Enter Team/UID Code") },
                modifier = Modifier.weight(1f).testTag("join_team_code_input"),
              )
              OutlinedButton(
                onClick = {
                  val code = joinCodeInput.trim()
                  if (code.length < 4) {
                    onShowMessage("Enter a valid 4+ character code")
                  } else {
                    onLaunchRoom(
                      RoomConfig(
                        roomCode = code,
                        hostUid = profile.uid,
                        hostName = profile.nickname,
                        mode = GameMode.CLASSIC_SQUAD,
                        map = roomMap,
                        startingHp = 200,
                        glooPerPlayer = 5,
                        aimLockAllowed = allowAimLock,
                      )
                    )
                  }
                },
                modifier = Modifier.height(54.dp),
              ) {
                Text("Join")
              }
            }
          }
        }
      }

      // Custom Room Creator
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MeetingRoom, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Custom Room", style = MaterialTheme.typography.titleLarge, color = Color.White)
              }
              Text(roomCode, style = MaterialTheme.typography.labelLarge, color = GoldCrest)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              GameMode.entries.forEach { m ->
                val selected = roomMode == m
                Surface(
                  color = if (selected) SolarAmber.copy(alpha = 0.2f) else ObsidianSurfaceHighest.copy(alpha = 0.5f),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, if (selected) SolarAmber else MaterialTheme.colorScheme.outline),
                  modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).clickable { roomMode = m },
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(m.label, style = MaterialTheme.typography.labelLarge, color = if (selected) SolarAmber else Color.White)
                  }
                }
              }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              GameMap.entries.forEach { mp ->
                val selected = roomMap == mp
                Surface(
                  color = if (selected) CyberCyan.copy(alpha = 0.2f) else ObsidianSurfaceHighest.copy(alpha = 0.5f),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, if (selected) CyberCyan else MaterialTheme.colorScheme.outline),
                  modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).clickable { roomMap = mp },
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(mp.label, style = MaterialTheme.typography.labelLarge, color = if (selected) CyberCyan else Color.White)
                  }
                }
              }
            }

            Text("Starting HP: $roomHp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(150, 200, 350).forEach { hp ->
                val sel = roomHp == hp
                Surface(
                  color = if (sel) GoldCrest.copy(alpha = 0.2f) else ObsidianSurfaceHighest.copy(alpha = 0.5f),
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, if (sel) GoldCrest else MaterialTheme.colorScheme.outline),
                  modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp)).clickable { roomHp = hp },
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("$hp HP", style = MaterialTheme.typography.labelLarge, color = if (sel) GoldCrest else Color.White)
                  }
                }
              }
            }

            Text("Gloo Walls per Player: $roomGloo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(3, 6, 12).forEach { g ->
                val sel = roomGloo == g
                Surface(
                  color = if (sel) CyberCyan.copy(alpha = 0.2f) else ObsidianSurfaceHighest.copy(alpha = 0.5f),
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, if (sel) CyberCyan else MaterialTheme.colorScheme.outline),
                  modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(10.dp)).clickable { roomGloo = g },
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("$g Walls", style = MaterialTheme.typography.labelLarge, color = if (sel) CyberCyan else Color.White)
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Allow Aim Lock in Room", style = MaterialTheme.typography.bodyMedium, color = Color.White)
              Switch(checked = allowAimLock, onCheckedChange = { allowAimLock = it })
            }

            Button(
              onClick = {
                onLaunchRoom(
                  RoomConfig(
                    roomCode = roomCode,
                    hostUid = profile.uid,
                    hostName = profile.nickname,
                    mode = roomMode,
                    map = roomMap,
                    startingHp = roomHp,
                    glooPerPlayer = roomGloo,
                    aimLockAllowed = allowAimLock,
                  )
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("launch_custom_room_button"),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Launch Custom Room", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
        Spacer(Modifier.height(12.dp))
      }
    }
  }

  if (showEditName) {
    AlertDialog(
      onDismissRequest = { showEditName = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text("Change Nickname") },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it.take(16) },
          singleLine = true,
          label = { Text("Player Name") },
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateNickname(nameInput.trim().ifEmpty { profile.nickname })
            showEditName = false
            onShowMessage("Nickname updated")
          }
        ) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showEditName = false }) { Text("Cancel") } },
    )
  }
}
