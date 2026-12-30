package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AimLabDatabase
import com.example.data.local.AimLabRepository
import com.example.data.local.AimScoreEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.model.AimMode
import com.example.data.model.TargetDifficulty
import com.example.game.engine.MatchResultSummary
import com.example.game.model.GameMap
import com.example.game.model.GameMode
import com.example.game.model.GlooSkin
import com.example.game.model.GraphicsQuality
import com.example.game.model.GunSkin
import com.example.game.model.RoomConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GameTab {
  LOBBY,
  ARMORY,
  SQUAD,
  TRAINER,
}

data class ActiveMatchConfig(
  val mode: GameMode,
  val map: GameMap,
  val customRoom: RoomConfig? = null,
)

class AimLabViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: AimLabRepository

  init {
    val db = AimLabDatabase.getInstance(application)
    repository = AimLabRepository(db.aimLabDao())
    viewModelScope.launch { repository.ensureInitialData() }
  }

  val profile: StateFlow<PlayerProfileEntity> =
    MutableStateFlow(PlayerProfileEntity()).let { _ ->
      repository.profile
        .let { flow ->
          kotlinx.coroutines.flow.flow {
            flow.collect { emit(it ?: PlayerProfileEntity()) }
          }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())
    }

  val recentScores: StateFlow<List<AimScoreEntity>> =
    repository.recentScores.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val bestScore: StateFlow<Int?> =
    repository.bestScore.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  private val _currentTab = MutableStateFlow(GameTab.LOBBY)
  val currentTab: StateFlow<GameTab> = _currentTab.asStateFlow()

  private val _selectedMode = MutableStateFlow(GameMode.BATTLE_ROYALE)
  val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

  private val _selectedMap = MutableStateFlow(GameMap.EMERALD_ISLAND)
  val selectedMap: StateFlow<GameMap> = _selectedMap.asStateFlow()

  private val _activeMatch = MutableStateFlow<ActiveMatchConfig?>(null)
  val activeMatch: StateFlow<ActiveMatchConfig?> = _activeMatch.asStateFlow()

  private val _selectedAimMode = MutableStateFlow(AimMode.FLICK_TAP)
  val selectedAimMode: StateFlow<AimMode> = _selectedAimMode.asStateFlow()

  private val _selectedDifficulty = MutableStateFlow(TargetDifficulty.NORMAL)
  val selectedDifficulty: StateFlow<TargetDifficulty> = _selectedDifficulty.asStateFlow()

  fun navigateTo(tab: GameTab) {
    _currentTab.value = tab
  }

  fun selectMode(mode: GameMode) {
    _selectedMode.value = mode
  }

  fun selectMap(map: GameMap) {
    _selectedMap.value = map
  }

  fun startMatch() {
    _activeMatch.value = ActiveMatchConfig(_selectedMode.value, _selectedMap.value, null)
  }

  fun startCustomRoom(room: RoomConfig) {
    _activeMatch.value = ActiveMatchConfig(room.mode, room.map, room)
  }

  fun exitMatch() {
    _activeMatch.value = null
  }

  private fun mutateProfile(transform: (PlayerProfileEntity) -> PlayerProfileEntity) {
    val next = transform(profile.value)
    viewModelScope.launch { repository.saveProfile(next) }
  }

  fun updateNickname(name: String) = mutateProfile { it.copy(nickname = name) }
  fun toggleAimLock(enabled: Boolean) = mutateProfile { it.copy(aimLockEnabled = enabled) }
  fun toggleSfx(enabled: Boolean) = mutateProfile { it.copy(sfxEnabled = enabled) }
  fun selectGraphics(q: GraphicsQuality) = mutateProfile { it.copy(graphicsQuality = q.name) }
  fun equipPrimary(id: String) = mutateProfile { it.copy(primaryWeaponId = id) }
  fun equipSecondary(id: String) = mutateProfile { it.copy(secondaryWeaponId = id) }
  fun equipGunSkin(skin: GunSkin) = mutateProfile { it.copy(equippedGunSkinId = skin.id) }
  fun equipGlooSkin(skin: GlooSkin) = mutateProfile { it.copy(equippedGlooSkinId = skin.id) }

  fun unlockGunSkin(skin: GunSkin) = mutateProfile { p ->
    val unlocked = p.unlockedSkinIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
    unlocked.add(skin.id)
    p.copy(
      coins = (p.coins - skin.cost).coerceAtLeast(0),
      equippedGunSkinId = skin.id,
      unlockedSkinIdsCsv = unlocked.joinToString(","),
    )
  }

  fun unlockGlooSkin(skin: GlooSkin) = mutateProfile { p ->
    val unlocked = p.unlockedSkinIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
    unlocked.add(skin.id)
    p.copy(
      coins = (p.coins - skin.cost).coerceAtLeast(0),
      equippedGlooSkinId = skin.id,
      unlockedSkinIdsCsv = unlocked.joinToString(","),
    )
  }

  fun recordMatchResult(summary: MatchResultSummary) = mutateProfile { p ->
    p.copy(
      coins = p.coins + summary.coinsEarned,
      wins = p.wins + if (summary.victory) 1 else 0,
      kills = p.kills + summary.kills,
      matches = p.matches + 1,
    )
  }

  fun selectAimMode(mode: AimMode) {
    _selectedAimMode.value = mode
  }

  fun selectDifficulty(difficulty: TargetDifficulty) {
    _selectedDifficulty.value = difficulty
  }

  fun recordAimSession(
    mode: AimMode,
    difficulty: TargetDifficulty,
    score: Int,
    hits: Int,
    misses: Int,
    accuracyPercent: Int,
    avgReactionMs: Int,
    bestCombo: Int,
  ) {
    viewModelScope.launch {
      repository.recordScore(
        AimScoreEntity(
          mode = mode.label,
          difficulty = difficulty.label,
          score = score,
          hits = hits,
          misses = misses,
          accuracyPercent = accuracyPercent,
          avgReactionMs = avgReactionMs,
          bestCombo = bestCombo,
        )
      )
    }
  }

  fun clearAimScores() {
    viewModelScope.launch { repository.clearScores() }
  }
}
