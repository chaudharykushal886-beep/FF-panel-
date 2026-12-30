package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val uid: String = "84920317",
  val nickname: String = "ApexHunter",
  val coins: Int = 1500,
  val wins: Int = 0,
  val kills: Int = 0,
  val matches: Int = 0,
  val primaryWeaponId: String = "scar",
  val secondaryWeaponId: String = "mp40",
  val equippedGunSkinId: String = "magma",
  val equippedGlooSkinId: String = "cryo",
  val unlockedSkinIdsCsv: String = "default,magma,cryo",
  val aimLockEnabled: Boolean = true,
  val sfxEnabled: Boolean = true,
  val graphicsQuality: String = "HIGH",
)
