package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Ahmed",
    val weightLbs: Int = 165,
    val heightIn: Int = 70,
    val ageYrs: Int = 32,
    val activityLevel: String = "Active", // "Sedentary", "Active", "Athletic"
    val primaryGoal: String = "Muscle gain", // "Fat loss", "Muscle gain", "Maintain weight"
    val bmr: Int = 1750,
    val tdee: Int = 2450,
    val targetCalories: Int = 2700,
    val proteinTargetG: Int = 180
)
