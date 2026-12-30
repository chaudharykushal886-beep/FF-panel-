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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.GameCatalog
import com.example.game.model.GameWeapon
import com.example.game.model.GlooSkin
import com.example.game.model.GunSkin
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalStatBar
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldCrest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessMint

private enum class ArmoryTab(val label: String) {
  WEAPONS("Guns (10)"),
  SKINS("Gun Skins"),
  GLOO("Gloo Walls"),
}

@Composable
fun ArmoryScreen(
  profile: PlayerProfileEntity,
  onEquipPrimary: (String) -> Unit,
  onEquipSecondary: (String) -> Unit,
  onEquipGunSkin: (GunSkin) -> Unit,
  onUnlockGunSkin: (GunSkin) -> Unit,
  onEquipGlooSkin: (GlooSkin) -> Unit,
  onUnlockGlooSkin: (GlooSkin) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeTab by remember { mutableStateOf(ArmoryTab.WEAPONS) }
  val unlockedIds = remember(profile.unlockedSkinIdsCsv) {
    profile.unlockedSkinIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SectionHeader(
          title = "Armory & Skins Vault",
          subtitle = "Equip 2 guns, legendary tracers & gloo wall styles",
          trailing = {
            StatusPill(
              text = "${profile.coins}",
              accentColor = GoldCrest,
              containerColor = MaterialTheme.colorScheme.surface,
              icon = Icons.Filled.MonetizationOn,
            )
          },
        )
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ArmoryTab.entries.forEach { tab ->
            val selected = tab == activeTab
            Surface(
              color = if (selected) SolarAmber else MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, if (selected) SolarAmber else MaterialTheme.colorScheme.outline),
              modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).clickable { activeTab = tab }.testTag("armory_tab_${tab.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) MaterialTheme.colorScheme.onPrimary else Color.White,
                )
              }
            }
          }
        }
      }

      when (activeTab) {
        ArmoryTab.WEAPONS -> {
          items(GameCatalog.weapons, key = { it.id }) { weapon ->
            ArmoryWeaponCard(
              weapon = weapon,
              isPrimary = profile.primaryWeaponId == weapon.id,
              isSecondary = profile.secondaryWeaponId == weapon.id,
              skinColor = GameCatalog.gunSkinById(profile.equippedGunSkinId).primaryColor,
              onSetPrimary = {
                onEquipPrimary(weapon.id)
                onShowMessage("${weapon.name} set as Slot 1")
              },
              onSetSecondary = {
                onEquipSecondary(weapon.id)
                onShowMessage("${weapon.name} set as Slot 2")
              },
            )
          }
        }
        ArmoryTab.SKINS -> {
          items(GameCatalog.gunSkins, key = { it.id }) { skin ->
            val unlocked = skin.cost == 0 || unlockedIds.contains(skin.id)
            val equipped = profile.equippedGunSkinId == skin.id
            SkinCard(
              name = skin.name,
              subtitle = "${skin.rarity} • ${skin.bonusText}",
              primary = skin.primaryColor,
              secondary = skin.tracerColor,
              cost = skin.cost,
              unlocked = unlocked,
              equipped = equipped,
              canAfford = profile.coins >= skin.cost,
              icon = Icons.Filled.Palette,
              onAction = {
                if (unlocked) {
                  onEquipGunSkin(skin)
                  onShowMessage("Equipped ${skin.name}")
                } else if (profile.coins >= skin.cost) {
                  onUnlockGunSkin(skin)
                  onShowMessage("Unlocked & equipped ${skin.name}!")
                } else {
                  onShowMessage("Play matches to earn ${skin.cost - profile.coins} more coins")
                }
              },
            )
          }
        }
        ArmoryTab.GLOO -> {
          items(GameCatalog.glooSkins, key = { it.id }) { skin ->
            val unlocked = skin.cost == 0 || unlockedIds.contains(skin.id)
            val equipped = profile.equippedGlooSkinId == skin.id
            SkinCard(
              name = skin.name,
              subtitle = "Curved tactical cover shield",
              primary = skin.fillColor,
              secondary = skin.borderColor,
              cost = skin.cost,
              unlocked = unlocked,
              equipped = equipped,
              canAfford = profile.coins >= skin.cost,
              icon = Icons.Filled.Shield,
              onAction = {
                if (unlocked) {
                  onEquipGlooSkin(skin)
                  onShowMessage("Equipped ${skin.name} Gloo Wall")
                } else if (profile.coins >= skin.cost) {
                  onUnlockGlooSkin(skin)
                  onShowMessage("Unlocked & equipped ${skin.name}!")
                } else {
                  onShowMessage("Play matches to earn ${skin.cost - profile.coins} more coins")
                }
              },
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ArmoryWeaponCard(
  weapon: GameWeapon,
  isPrimary: Boolean,
  isSecondary: Boolean,
  skinColor: Color,
  onSetPrimary: () -> Unit,
  onSetSecondary: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, if (isPrimary || isSecondary) skinColor else MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(weapon.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
          Text(
            text = "${weapon.weaponClass.label} • Mag ${weapon.magSize} • DMG ${weapon.damage}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (isPrimary) {
          StatusPill("SLOT 1", SolarAmber, SolarAmber.copy(alpha = 0.16f))
        } else if (isSecondary) {
          StatusPill("SLOT 2", CyberCyan, CyberCyan.copy(alpha = 0.16f))
        }
      }

      TacticalStatBar("Damage", weapon.statDamageBar, barColor = SolarAmber)
      TacticalStatBar("Fire Rate", weapon.statRofBar, barColor = CyberCyan)
      TacticalStatBar("Range", weapon.statRangeBar, barColor = GoldCrest)

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onSetPrimary,
          enabled = !isPrimary,
          colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text(if (isPrimary) "Equipped 1" else "Equip Slot 1", style = MaterialTheme.typography.labelLarge)
        }
        Button(
          onClick = onSetSecondary,
          enabled = !isSecondary,
          colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianBg),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text(if (isSecondary) "Equipped 2" else "Equip Slot 2", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun SkinCard(
  name: String,
  subtitle: String,
  primary: Color,
  secondary: Color,
  cost: Int,
  unlocked: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onAction: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, if (equipped) primary else MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(primary, secondary))),
      ) {
        Icon(icon, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(28.dp))
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color =
          when {
            equipped -> SuccessMint.copy(alpha = 0.2f)
            unlocked -> CyberCyan.copy(alpha = 0.18f)
            canAfford -> GoldCrest
            else -> ObsidianSurfaceHighest
          },
        border = if (equipped) BorderStroke(1.dp, SuccessMint) else null,
        modifier = Modifier.height(48.dp).clip(RoundedCornerShape(12.dp)).clickable(enabled = !equipped, onClick = onAction),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 14.dp),
        ) {
          when {
            equipped -> {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessMint, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Active", style = MaterialTheme.typography.labelLarge, color = SuccessMint)
            }
            unlocked -> Text("Equip", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
            else -> {
              Icon(Icons.Filled.Lock, contentDescription = null, tint = if (canAfford) ObsidianBg else Color.Gray, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(4.dp))
              Text("$cost", style = MaterialTheme.typography.labelLarge, color = if (canAfford) ObsidianBg else Color.Gray, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
