package com.example.gymapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    // Food items offline database
    @Query("SELECT * FROM food_items WHERE name LIKE :searchQuery ORDER BY name ASC")
    fun searchFoodItems(searchQuery: String): Flow<List<FoodItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(foodItem: FoodItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(foodItems: List<FoodItem>)

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodCount(): Int

    // Logged meals tracker
    @Query("SELECT * FROM logged_meals ORDER BY timestamp DESC")
    fun getAllLoggedMeals(): Flow<List<LoggedMeal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoggedMeal(loggedMeal: LoggedMeal)

    @Query("DELETE FROM logged_meals WHERE id = :mealId")
    suspend fun deleteLoggedMeal(mealId: Long)

    @Query("DELETE FROM logged_meals")
    suspend fun clearAllMeals()

    // Water logs
    @Query("SELECT * FROM water_logs")
    fun getAllWaterLogs(): Flow<List<WaterLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(waterLog: WaterLog)

    @Query("DELETE FROM water_logs")
    suspend fun clearAllWaterLogs()
}
