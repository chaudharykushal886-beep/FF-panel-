package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "aim_scores")
data class AimScoreEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val mode: String,
  val difficulty: String,
  val score: Int,
  val hits: Int,
  val misses: Int,
  val accuracyPercent: Int,
  val avgReactionMs: Int,
  val bestCombo: Int,
  val playedAt: Long = System.currentTimeMillis(),
)
