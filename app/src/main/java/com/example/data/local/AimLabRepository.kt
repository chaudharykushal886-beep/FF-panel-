package com.example.data.local

import kotlin.random.Random
import kotlinx.coroutines.flow.Flow

class AimLabRepository(private val dao: AimLabDao) {
  val profile: Flow<PlayerProfileEntity?> = dao.observeProfile()
  val presets: Flow<List<SensitivityPresetEntity>> = dao.observePresets()
  val recentScores: Flow<List<AimScoreEntity>> = dao.observeRecentScores()
  val bestScore: Flow<Int?> = dao.observeBestScore()
  val fastestReactionMs: Flow<Int?> = dao.observeFastestReactionMs()

  suspend fun ensureInitialData() {
    if (dao.getProfileOnce() == null) {
      val generatedUid = (10000000 + Random.nextInt(89999999)).toString()
      dao.upsertProfile(PlayerProfileEntity(id = 1, uid = generatedUid))
    }
    if (dao.countPresets() == 0) {
      val now = System.currentTimeMillis()
      dao.insertPresets(
        listOf(
          SensitivityPresetEntity(
            name = "Balanced Rank Push",
            deviceTag = "Standard • 4–6 GB",
            general = 162,
            redDot = 148,
            scope2x = 132,
            scope4x = 116,
            sniperScope = 78,
            freeLook = 118,
            fireButtonSize = 52,
            dpiNote = "Default system width (no change needed)",
            createdAt = now - 3_000L,
          ),
          SensitivityPresetEntity(
            name = "Smooth One-Tap Control",
            deviceTag = "Compact • 2–3 GB",
            general = 186,
            redDot = 172,
            scope2x = 146,
            scope4x = 128,
            sniperScope = 82,
            freeLook = 130,
            fireButtonSize = 46,
            dpiNote = "Optional safe range: 440–480 DPI",
            createdAt = now - 2_000L,
          ),
        )
      )
    }
  }

  suspend fun saveProfile(profile: PlayerProfileEntity) {
    dao.upsertProfile(profile)
  }

  suspend fun savePreset(preset: SensitivityPresetEntity) {
    dao.insertPreset(preset)
  }

  suspend fun deletePreset(id: Int) {
    dao.deletePresetById(id)
  }

  suspend fun recordScore(score: AimScoreEntity) {
    dao.insertScore(score)
  }

  suspend fun clearScores() {
    dao.clearScores()
  }
}
