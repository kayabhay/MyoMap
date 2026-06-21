package com.example.gymapp.data

import kotlinx.coroutines.flow.Flow

interface DataRepository {
    val userProfile: Flow<UserProfile?>
    val exercises: Flow<List<Exercise>>
    val loggedWorkouts: Flow<List<LoggedWorkout>>
    val loggedMeals: Flow<List<LoggedMeal>>
    val waterLogs: Flow<List<WaterLog>>
    
    fun searchExercises(query: String): Flow<List<Exercise>>
    fun getLogsForExercise(exerciseId: Int): Flow<List<LoggedWorkout>>
    fun searchFoodItems(query: String): Flow<List<FoodItem>>
    
    suspend fun getHighestSetsForExerciseAfter(exerciseId: Int, minTimestamp: Long): List<LoggedWorkout>
    suspend fun updateUserProfile(profile: UserProfile)
    suspend fun insertExercise(exercise: Exercise)
    suspend fun logWorkoutSet(loggedWorkout: LoggedWorkout)
    suspend fun clearAllLogs()
    suspend fun logMeal(loggedMeal: LoggedMeal)
    suspend fun deleteLoggedMeal(mealId: Long)
    suspend fun insertFoodItem(foodItem: FoodItem)
    suspend fun logWater(date: String, cups: Int)
    suspend fun clearAllWater()
}

class DefaultDataRepository(
    private val userProfileDao: UserProfileDao,
    private val exerciseDao: ExerciseDao,
    private val loggedWorkoutDao: LoggedWorkoutDao,
    private val nutritionDao: NutritionDao
) : DataRepository {
    
    override val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    
    override val exercises: Flow<List<Exercise>> = exerciseDao.getAllExercises()

    override val loggedWorkouts: Flow<List<LoggedWorkout>> = loggedWorkoutDao.getAllLogs()

    override val loggedMeals: Flow<List<LoggedMeal>> = nutritionDao.getAllLoggedMeals()

    override val waterLogs: Flow<List<WaterLog>> = nutritionDao.getAllWaterLogs()
    
    override fun searchExercises(query: String): Flow<List<Exercise>> {
        return exerciseDao.searchExercises(query)
    }

    override fun getLogsForExercise(exerciseId: Int): Flow<List<LoggedWorkout>> {
        return loggedWorkoutDao.getLogsForExercise(exerciseId)
    }

    override fun searchFoodItems(query: String): Flow<List<FoodItem>> {
        return nutritionDao.searchFoodItems("%$query%")
    }

    override suspend fun getHighestSetsForExerciseAfter(exerciseId: Int, minTimestamp: Long): List<LoggedWorkout> {
        return loggedWorkoutDao.getHighestSetsForExerciseAfter(exerciseId, minTimestamp)
    }
        
    override suspend fun updateUserProfile(profile: UserProfile) {
        userProfileDao.insertProfile(profile)
    }
    
    override suspend fun insertExercise(exercise: Exercise) {
        exerciseDao.insertExercise(exercise)
    }

    override suspend fun logWorkoutSet(loggedWorkout: LoggedWorkout) {
        loggedWorkoutDao.insertLoggedWorkout(loggedWorkout)
    }

    override suspend fun clearAllLogs() {
        loggedWorkoutDao.clearAllLogs()
    }

    override suspend fun logMeal(loggedMeal: LoggedMeal) {
        nutritionDao.insertLoggedMeal(loggedMeal)
    }

    override suspend fun deleteLoggedMeal(mealId: Long) {
        nutritionDao.deleteLoggedMeal(mealId)
    }

    override suspend fun insertFoodItem(foodItem: FoodItem) {
        nutritionDao.insertFoodItem(foodItem)
    }

    override suspend fun logWater(date: String, cups: Int) {
        nutritionDao.insertWaterLog(WaterLog(date, cups))
    }

    override suspend fun clearAllWater() {
        nutritionDao.clearAllWaterLogs()
    }
}
