package com.example.data

import kotlinx.coroutines.flow.Flow

class LuminaRepository(private val dao: LuminaDao) {

    // --- Profile ---
    fun getProfileFlow(): Flow<UserProfile?> = dao.getProfileFlow()
    suspend fun getProfileDirect(): UserProfile? = dao.getProfileDirect()
    suspend fun insertProfile(profile: UserProfile) = dao.insertProfile(profile)

    // --- Meals ---
    fun getAllMealsFlow(): Flow<List<MealEntry>> = dao.getAllMealsFlow()
    fun getMealsForDayFlow(startOfMillis: Long, endOfMillis: Long): Flow<List<MealEntry>> = 
        dao.getMealsForDayFlow(startOfMillis, endOfMillis)
    suspend fun insertMeal(meal: MealEntry) = dao.insertMeal(meal)
    suspend fun deleteMeal(meal: MealEntry) = dao.deleteMeal(meal)
    suspend fun deleteMealById(id: Int) = dao.deleteMealById(id)

    // --- Water ---
    fun getAllWaterFlow(): Flow<List<WaterEntry>> = dao.getAllWaterFlow()
    fun getWaterForDayFlow(startOfMillis: Long, endOfMillis: Long): Flow<List<WaterEntry>> = 
        dao.getWaterForDayFlow(startOfMillis, endOfMillis)
    suspend fun insertWater(water: WaterEntry) = dao.insertWater(water)
}
