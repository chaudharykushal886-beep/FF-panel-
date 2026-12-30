package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AimLabDao {
  @Query("SELECT * FROM player_profile WHERE id = 1")
  fun observeProfile(): Flow<PlayerProfileEntity?>

  @Query("SELECT * FROM player_profile WHERE id = 1")
  suspend fun getProfileOnce(): PlayerProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: PlayerProfileEntity)

  @Query("SELECT * FROM sensitivity_presets ORDER BY createdAt DESC")
  fun observePresets(): Flow<List<SensitivityPresetEntity>>

  @Query("SELECT COUNT(*) FROM sensitivity_presets")
  suspend fun countPresets(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPreset(preset: SensitivityPresetEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPresets(presets: List<SensitivityPresetEntity>)

  @Query("DELETE FROM sensitivity_presets WHERE id = :id")
  suspend fun deletePresetById(id: Int)

  @Query("SELECT * FROM aim_scores ORDER BY playedAt DESC LIMIT 30")
  fun observeRecentScores(): Flow<List<AimScoreEntity>>

  @Query("SELECT MAX(score) FROM aim_scores")
  fun observeBestScore(): Flow<Int?>

  @Query("SELECT MIN(avgReactionMs) FROM aim_scores WHERE avgReactionMs > 0")
  fun observeFastestReactionMs(): Flow<Int?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScore(score: AimScoreEntity): Long

  @Query("DELETE FROM aim_scores")
  suspend fun clearScores()
}
