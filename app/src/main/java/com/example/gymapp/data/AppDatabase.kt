package com.example.gymapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserProfile::class, Exercise::class, LoggedWorkout::class, FoodItem::class, LoggedMeal::class, WaterLog::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun loggedWorkoutDao(): LoggedWorkoutDao
    abstract fun nutritionDao(): NutritionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        private suspend fun populateInitialData(database: AppDatabase) {
            val exerciseDao = database.exerciseDao()
            val userProfileDao = database.userProfileDao()
            val nutritionDao = database.nutritionDao()

            // Populate some initial exercises
            val initialExercises = listOf(
                Exercise(name = "Push-ups", category = "Strength", description = "A classic bodyweight exercise that targets the chest, shoulders, and triceps.", targetMuscle = "Chest", equipment = "None"),
                Exercise(name = "Squats", category = "Strength", description = "A fundamental lower body exercise targeting the quadriceps, hamstrings, and glutes.", targetMuscle = "Legs", equipment = "None"),
                Exercise(name = "Pull-ups", category = "Strength", description = "An upper-body pulling exercise targeting the latissimus dorsi, biceps, and upper back.", targetMuscle = "Back", equipment = "Pull-up Bar"),
                Exercise(name = "Running", category = "Cardio", description = "Cardiovascular running activity that builds endurance and burns calories.", targetMuscle = "Legs", equipment = "None"),
                Exercise(name = "Plank", category = "Core", description = "Isometric core strength exercise that involves maintaining a position similar to a push-up.", targetMuscle = "Abs", equipment = "None"),
                Exercise(name = "Dumbbell Bicep Curl", category = "Strength", description = "Isolation exercise targeting the biceps muscles using dumbbells.", targetMuscle = "Arms", equipment = "Dumbbells"),
                Exercise(name = "Yoga Stretch", category = "Flexibility", description = "Relaxing full body stretch routine for flexibility and mindfulness.", targetMuscle = "Full Body", equipment = "Yoga Mat")
            )
            exerciseDao.insertExercises(initialExercises)

            // Populate an initial default user profile
            val initialProfile = UserProfile(
                name = "New Athlete",
                age = 25,
                gender = "Prefer not to say",
                height = 175.0,
                weight = 70.0,
                activityLevel = "Moderately Active",
                fitnessGoals = "Stay Fit"
            )
            userProfileDao.insertProfile(initialProfile)

            // Seed initial food items
            val initialFoods = listOf(
                FoodItem(name = "Chicken Breast", calories = 165.0, protein = 31.0, carbs = 0.0, fat = 3.6, fiber = 0.0, servingSize = "100g"),
                FoodItem(name = "White Rice", calories = 130.0, protein = 2.7, carbs = 28.0, fat = 0.3, fiber = 0.4, servingSize = "100g"),
                FoodItem(name = "Brown Rice", calories = 111.0, protein = 2.6, carbs = 23.0, fat = 0.9, fiber = 1.8, servingSize = "100g"),
                FoodItem(name = "Oatmeal", calories = 389.0, protein = 16.9, carbs = 66.3, fat = 6.9, fiber = 10.6, servingSize = "100g"),
                FoodItem(name = "Whole Egg", calories = 143.0, protein = 12.6, carbs = 0.72, fat = 9.51, fiber = 0.0, servingSize = "1 Large Egg"),
                FoodItem(name = "Banana", calories = 89.0, protein = 1.1, carbs = 22.8, fat = 0.3, fiber = 2.6, servingSize = "1 Medium Banana"),
                FoodItem(name = "Whey Protein", calories = 120.0, protein = 24.0, carbs = 3.0, fat = 1.5, fiber = 0.0, servingSize = "1 Scoop (30g)"),
                FoodItem(name = "Salmon Fillet", calories = 208.0, protein = 20.0, carbs = 0.0, fat = 13.0, fiber = 0.0, servingSize = "100g"),
                FoodItem(name = "Sweet Potato", calories = 86.0, protein = 1.6, carbs = 20.0, fat = 0.1, fiber = 3.0, servingSize = "100g"),
                FoodItem(name = "Broccoli", calories = 34.0, protein = 2.8, carbs = 6.6, fat = 0.3, fiber = 2.6, servingSize = "100g"),
                FoodItem(name = "Almonds", calories = 579.0, protein = 21.1, carbs = 21.6, fat = 49.9, fiber = 12.5, servingSize = "100g"),
                FoodItem(name = "Apple", calories = 52.0, protein = 0.3, carbs = 13.8, fat = 0.2, fiber = 2.4, servingSize = "1 Medium Apple"),
                FoodItem(name = "Avocado", calories = 160.0, protein = 2.0, carbs = 8.5, fat = 14.7, fiber = 6.7, servingSize = "100g"),
                FoodItem(name = "Greek Yogurt", calories = 59.0, protein = 10.0, carbs = 3.6, fat = 0.4, fiber = 0.0, servingSize = "100g"),
                FoodItem(name = "Whole Milk", calories = 61.0, protein = 3.2, carbs = 4.8, fat = 3.3, fiber = 0.0, servingSize = "100ml")
            )
            nutritionDao.insertFoodItems(initialFoods)
        }
    }
}
