package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.GraphicsQuality
import com.example.ui.screens.AimTrainerScreen
import com.example.ui.screens.ArmoryScreen
import com.example.ui.screens.GameLobbyScreen
import com.example.ui.screens.GameMatchScreen
import com.example.ui.screens.RoomSquadScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarAmberContainer
import kotlinx.coroutines.launch

private data class GameNavDest(
  val tab: GameTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val gameDestinations =
  listOf(
    GameNavDest(GameTab.LOBBY, R.string.nav_lobby, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_lobby"),
    GameNavDest(GameTab.ARMORY, R.string.nav_armory, Icons.Filled.MilitaryTech, Icons.Outlined.MilitaryTech, "nav_armory"),
    GameNavDest(GameTab.SQUAD, R.string.nav_squad, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_squad"),
    GameNavDest(GameTab.TRAINER, R.string.nav_trainer, Icons.Filled.Bolt, Icons.Outlined.Bolt, "nav_trainer"),
  )

@Composable
fun ZoneApexApp(
  viewModel: AimLabViewModel = viewModel(),
) {
  val profile by viewModel.profile.collectAsStateWithLifecycle()
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
  val selectedMap by viewModel.selectedMap.collectAsStateWithLifecycle()
  val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
  val selectedAimMode by viewModel.selectedAimMode.collectAsStateWithLifecycle()
  val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
  val recentScores by viewModel.recentScores.collectAsStateWithLifecycle()
  val bestScore by viewModel.bestScore.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val showMessage: (String) -> Unit = { message ->
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  val match = activeMatch
  if (match != null) {
    val gunSkin = GameCatalog.gunSkinById(profile.equippedGunSkinId)
    val glooSkin = GameCatalog.glooSkinById(profile.equippedGlooSkinId)
    val gfx = GraphicsQuality.entries.firstOrNull { it.name == profile.graphicsQuality } ?: GraphicsQuality.HIGH
    GameMatchScreen(
      mode = match.mode,
      map = match.map,
      playerName = profile.nickname,
      primaryWeaponId = profile.primaryWeaponId,
      secondaryWeaponId = profile.secondaryWeaponId,
      gunSkin = gunSkin,
      glooSkin = glooSkin,
      initialAimLock = profile.aimLockEnabled,
      sfxEnabled = profile.sfxEnabled,
      graphicsQuality = gfx,
      customRoom = match.customRoom,
      onToggleSfx = viewModel::toggleSfx,
      onMatchFinished = { res -> viewModel.recordMatchResult(res) },
      onExit = { viewModel.exitMatch() },
    )
    return
  }

  BackHandler(enabled = currentTab != GameTab.LOBBY) { viewModel.navigateTo(GameTab.LOBBY) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = ObsidianBg,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = ObsidianSurface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            gameDestinations.forEach { dest ->
              val selected = dest.tab == currentTab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.navigateTo(dest.tab) },
                icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = stringResource(dest.labelRes)) },
                label = { Text(stringResource(dest.labelRes), style = MaterialTheme.typography.labelSmall) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = SolarAmber,
                    selectedTextColor = SolarAmber,
                    indicatorColor = SolarAmberContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
            containerColor = ObsidianSurface,
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            gameDestinations.forEach { dest ->
              val selected = dest.tab == currentTab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.navigateTo(dest.tab) },
                icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = stringResource(dest.labelRes)) },
                label = { Text(stringResource(dest.labelRes), style = MaterialTheme.typography.labelSmall) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = SolarAmber,
                    selectedTextColor = SolarAmber,
                    indicatorColor = SolarAmberContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }

        Crossfade(
          targetState = currentTab,
          label = "zone_apex_tabs",
          modifier = Modifier.weight(1f).fillMaxHeight(),
        ) { tab ->
          when (tab) {
            GameTab.LOBBY ->
              GameLobbyScreen(
                profile = profile,
                selectedMode = selectedMode,
                selectedMap = selectedMap,
                onSelectMode = viewModel::selectMode,
                onSelectMap = viewModel::selectMap,
                onToggleAimLock = viewModel::toggleAimLock,
                onToggleSfx = viewModel::toggleSfx,
                onSelectGraphics = viewModel::selectGraphics,
                onPlayNow = viewModel::startMatch,
                onOpenArmory = { viewModel.navigateTo(GameTab.ARMORY) },
                onOpenSquad = { viewModel.navigateTo(GameTab.SQUAD) },
                onShowMessage = showMessage,
              )
            GameTab.ARMORY ->
              ArmoryScreen(
                profile = profile,
                onEquipPrimary = viewModel::equipPrimary,
                onEquipSecondary = viewModel::equipSecondary,
                onEquipGunSkin = viewModel::equipGunSkin,
                onUnlockGunSkin = viewModel::unlockGunSkin,
                onEquipGlooSkin = viewModel::equipGlooSkin,
                onUnlockGlooSkin = viewModel::unlockGlooSkin,
                onShowMessage = showMessage,
              )
            GameTab.SQUAD ->
              RoomSquadScreen(
                profile = profile,
                onUpdateNickname = viewModel::updateNickname,
                onLaunchRoom = viewModel::startCustomRoom,
                onShowMessage = showMessage,
              )
            GameTab.TRAINER ->
              AimTrainerScreen(
                selectedMode = selectedAimMode,
                selectedDifficulty = selectedDifficulty,
                recentScores = recentScores,
                bestScore = bestScore,
                onSelectMode = viewModel::selectAimMode,
                onSelectDifficulty = viewModel::selectDifficulty,
                onSessionCompleted = viewModel::recordAimSession,
                onClearScores = viewModel::clearAimScores,
                onShowMessage = showMessage,
              )
          }
        }
      }
    }
  }
}
