package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensitivity_presets")
data class SensitivityPresetEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val deviceTag: String,
  val general: Int,
  val redDot: Int,
  val scope2x: Int,
  val scope4x: Int,
  val sniperScope: Int,
  val freeLook: Int,
  val fireButtonSize: Int,
  val dpiNote: String,
  val createdAt: Long = System.currentTimeMillis(),
)
