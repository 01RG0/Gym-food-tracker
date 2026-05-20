package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LuminaDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    // --- Meal Entries ---
    @Query("SELECT * FROM meal_entries ORDER BY timestamp DESC")
    fun getAllMealsFlow(): Flow<List<MealEntry>>

    @Query("SELECT * FROM meal_entries WHERE timestamp >= :startOfMillis AND timestamp <= :endOfMillis ORDER BY timestamp ASC")
    fun getMealsForDayFlow(startOfMillis: Long, endOfMillis: Long): Flow<List<MealEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntry)

    @Delete
    suspend fun deleteMeal(meal: MealEntry)

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealById(id: Int)

    // --- Water Entries ---
    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun getAllWaterFlow(): Flow<List<WaterEntry>>

    @Query("SELECT * FROM water_entries WHERE timestamp >= :startOfMillis AND timestamp <= :endOfMillis")
    fun getWaterForDayFlow(startOfMillis: Long, endOfMillis: Long): Flow<List<WaterEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(water: WaterEntry)
}
