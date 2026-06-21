package com.example.gymapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.Exercise
import com.example.gymapp.data.ExerciseDao
import com.example.gymapp.data.UserProfile
import com.example.gymapp.data.UserProfileDao
import com.example.gymapp.data.LoggedWorkout
import com.example.gymapp.data.LoggedWorkoutDao
import com.example.gymapp.data.OverloadEngine
import com.example.gymapp.data.FoodItem
import com.example.gymapp.data.LoggedMeal
import com.example.gymapp.data.NutritionDao
import com.example.gymapp.data.NutritionEngine
import com.example.gymapp.data.MacroTargets
import com.example.gymapp.data.WaterLog
import com.example.gymapp.data.RecoveryEngine
import com.example.gymapp.data.DietGenerator
import com.example.gymapp.data.SuggestedMealPlan
import com.example.gymapp.data.TrainingGenerator
import com.example.gymapp.data.WorkoutRoutineSuggestion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var userProfileDao: UserProfileDao
    private lateinit var exerciseDao: ExerciseDao
    private lateinit var loggedWorkoutDao: LoggedWorkoutDao
    private lateinit var nutritionDao: NutritionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        userProfileDao = db.userProfileDao()
        exerciseDao = db.exerciseDao()
        loggedWorkoutDao = db.loggedWorkoutDao()
        nutritionDao = db.nutritionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeUserAndReadInList() = runBlocking {
        val profile = UserProfile(
            id = 1,
            name = "Test User",
            age = 30,
            gender = "Male",
            height = 180.0,
            weight = 80.0,
            activityLevel = "Very Active",
            fitnessGoals = "Gain Muscle"
        )
        userProfileDao.insertProfile(profile)
        val result = userProfileDao.getUserProfile().first()
        assertNotNull(result)
        assertEquals(profile.name, result?.name)
        assertEquals(profile.weight, result?.weight)
        assertEquals(profile.fitnessGoals, result?.fitnessGoals)
    }

    @Test
    @Throws(Exception::class)
    fun insertAndSearchExercises() = runBlocking {
        val exercise1 = Exercise(
            name = "Bench Press",
            category = "Strength",
            description = "Chest press on a flat bench.",
            targetMuscle = "Chest",
            equipment = "Barbell"
        )
        val exercise2 = Exercise(
            name = "Deadlift",
            category = "Strength",
            description = "Compound barbell lift.",
            targetMuscle = "Back",
            equipment = "Barbell"
        )
        
        exerciseDao.insertExercises(listOf(exercise1, exercise2))
        
        val allExercises = exerciseDao.getAllExercises().first()
        assertEquals(2, allExercises.size)
        
        val searchResults = exerciseDao.searchExercises("Dead").first()
        assertEquals(1, searchResults.size)
        assertEquals("Deadlift", searchResults[0].name)
    }

    @Test
    @Throws(Exception::class)
    fun insertAndReadWorkoutLogs() = runBlocking {
        val log1 = LoggedWorkout(
            exerciseId = 1,
            weight = 60.0,
            reps = 10,
            setNumber = 1,
            durationSeconds = 45,
            restTimeSeconds = 60,
            timestamp = System.currentTimeMillis()
        )
        val log2 = LoggedWorkout(
            exerciseId = 1,
            weight = 60.0,
            reps = 8,
            setNumber = 2,
            durationSeconds = 40,
            restTimeSeconds = 60,
            timestamp = System.currentTimeMillis()
        )
        val log3 = LoggedWorkout(
            exerciseId = 2,
            weight = 100.0,
            reps = 5,
            setNumber = 1,
            durationSeconds = 30,
            restTimeSeconds = 90,
            timestamp = System.currentTimeMillis()
        )

        loggedWorkoutDao.insertLoggedWorkout(log1)
        loggedWorkoutDao.insertLoggedWorkout(log2)
        loggedWorkoutDao.insertLoggedWorkout(log3)

        // Read all logs
        val allLogs = loggedWorkoutDao.getAllLogs().first()
        assertEquals(3, allLogs.size)

        // Read logs for exercise 1
        val exercise1Logs = loggedWorkoutDao.getLogsForExercise(1).first()
        assertEquals(2, exercise1Logs.size)
        assertEquals(60.0, exercise1Logs[0].weight, 0.0)

        // Clear all logs
        loggedWorkoutDao.clearAllLogs()
        val emptyLogs = loggedWorkoutDao.getAllLogs().first()
        assertEquals(0, emptyLogs.size)
    }

    @Test
    fun calculateOverloadSuggestions() {
        // Case 1: Empty history
        val emptySuggestion = OverloadEngine.calculateSuggestion(emptyList())
        assertEquals(10.0, emptySuggestion.recommendedWeight, 0.0)
        assertEquals(10, emptySuggestion.recommendedReps)
        assertTrue(emptySuggestion.reason.contains("No previous history"))

        // Case 2: Reps >= 10 (progressive weight overload)
        // High reps at 80kg -> suggest weight increase and 8 reps
        val highRepLog = LoggedWorkout(
            exerciseId = 1,
            weight = 80.0,
            reps = 10,
            setNumber = 1,
            durationSeconds = 45,
            restTimeSeconds = 60,
            timestamp = System.currentTimeMillis()
        )
        val suggestionHighRep = OverloadEngine.calculateSuggestion(listOf(highRepLog))
        // 5% of 80 is 4.0, which is >= 2.5. So suggestion is 84.0 rounded to nearest 0.5 -> 84.0 kg
        assertEquals(84.0, suggestionHighRep.recommendedWeight, 0.0)
        assertEquals(8, suggestionHighRep.recommendedReps)
        assertTrue(suggestionHighRep.reason.contains("Suggesting weight increase"))

        // Case 3: Reps < 10 (progressive volume overload)
        // 5 reps at 80kg -> suggest same weight and 6 reps
        val lowRepLog = LoggedWorkout(
            exerciseId = 1,
            weight = 80.0,
            reps = 5,
            setNumber = 1,
            durationSeconds = 45,
            restTimeSeconds = 60,
            timestamp = System.currentTimeMillis()
        )
        val suggestionLowRep = OverloadEngine.calculateSuggestion(listOf(lowRepLog))
        assertEquals(80.0, suggestionLowRep.recommendedWeight, 0.0)
        assertEquals(6, suggestionLowRep.recommendedReps)
        assertTrue(suggestionLowRep.reason.contains("Suggesting to increase volume"))
    }

    @Test
    @Throws(Exception::class)
    fun insertAndSearchFoodItems() = runBlocking {
        val food1 = FoodItem(
            name = "Chicken Breast",
            calories = 165.0,
            protein = 31.0,
            carbs = 0.0,
            fat = 3.6,
            fiber = 0.0,
            servingSize = "100g"
        )
        val food2 = FoodItem(
            name = "Peanut Butter",
            calories = 588.0,
            protein = 25.0,
            carbs = 20.0,
            fat = 50.0,
            fiber = 6.0,
            servingSize = "100g"
        )

        nutritionDao.insertFoodItem(food1)
        nutritionDao.insertFoodItem(food2)

        val searchResult1 = nutritionDao.searchFoodItems("%Chicken%").first()
        assertEquals(1, searchResult1.size)
        assertEquals("Chicken Breast", searchResult1[0].name)

        val searchResult2 = nutritionDao.searchFoodItems("%Peanut%").first()
        assertEquals(1, searchResult2.size)
        assertEquals("Peanut Butter", searchResult2[0].name)
    }

    @Test
    @Throws(Exception::class)
    fun logMealAndCheckTotalsAndDelete() = runBlocking {
        val meal1 = LoggedMeal(
            foodName = "Chicken Breast",
            calories = 165.0,
            protein = 31.0,
            carbs = 0.0,
            fat = 3.6,
            fiber = 0.0,
            mealType = "Lunch",
            servingCount = 1.5,
            timestamp = System.currentTimeMillis()
        )
        val meal2 = LoggedMeal(
            foodName = "White Rice",
            calories = 130.0,
            protein = 2.7,
            carbs = 28.0,
            fat = 0.3,
            fiber = 0.4,
            mealType = "Lunch",
            servingCount = 2.0,
            timestamp = System.currentTimeMillis()
        )

        nutritionDao.insertLoggedMeal(meal1)
        nutritionDao.insertLoggedMeal(meal2)

        // Read all meals
        val meals = nutritionDao.getAllLoggedMeals().first()
        assertEquals(2, meals.size)

        // Verify totals:
        // Calories = 165 * 1.5 + 130 * 2.0 = 247.5 + 260.0 = 507.5
        // Protein = 31 * 1.5 + 2.7 * 2.0 = 46.5 + 5.4 = 51.9
        var totalCalories = 0.0
        var totalProtein = 0.0
        meals.forEach {
            totalCalories += it.calories * it.servingCount
            totalProtein += it.protein * it.servingCount
        }
        assertEquals(507.5, totalCalories, 0.1)
        assertEquals(51.9, totalProtein, 0.1)

        // Delete meal 1
        nutritionDao.deleteLoggedMeal(meals[0].id)
        val remainingMeals = nutritionDao.getAllLoggedMeals().first()
        assertEquals(1, remainingMeals.size)
    }

    @Test
    fun testNutritionEngineMifflinStJeor() {
        // Mifflin-St Jeor formula check:
        // Male: BMR = 10 * weight (kg) + 6.25 * height (cm) - 5 * age + 5
        // Test case: weight = 80kg, height = 180cm, age = 30, gender = Male
        // BMR = 10 * 80 + 6.25 * 180 - 5 * 30 + 5 = 800 + 1125 - 150 + 5 = 1780
        val bmrMale = NutritionEngine.calculateBmr(80.0, 180.0, 30, "Male")
        assertEquals(1780.0, bmrMale, 0.1)

        // Female: BMR = 10 * weight (kg) + 6.25 * height (cm) - 5 * age - 161
        // Test case: weight = 60kg, height = 165cm, age = 25, gender = Female
        // BMR = 10 * 60 + 6.25 * 165 - 5 * 25 - 161 = 600 + 1031.25 - 125 - 161 = 1345.25
        val bmrFemale = NutritionEngine.calculateBmr(60.0, 165.0, 25, "Female")
        assertEquals(1345.25, bmrFemale, 0.1)

        // TDEE check: Activity Moderately Active (factor 1.55)
        // TDEE = 1780 * 1.55 = 2759
        val tdeeMale = NutritionEngine.calculateTdee(1780.0, "Moderately Active")
        assertEquals(2759.0, tdeeMale, 0.1)

        // Target check (Lose Weight: deficit of -500 kcal)
        // Target = 2759 - 500 = 2259 kcal
        // Protein (30% of 2259 = 677.7 kcal / 4.0 = 169g)
        // Carbs (45% of 2259 = 1016.55 kcal / 4.0 = 254g)
        // Fat (25% of 2259 = 564.75 kcal / 9.0 = 63g)
        val targets = NutritionEngine.calculateTargets(80.0, 180.0, 30, "Male", "Moderately Active", "Lose Weight")
        assertEquals(2259, targets.calories)
        assertEquals(169, targets.proteinGrams)
        assertEquals(254, targets.carbsGrams)
        assertEquals(63, targets.fatGrams)
    }

    @Test
    fun testStreakCalculation() {
        val tz = java.util.TimeZone.getDefault()
        
        // Helper to get past times in ms
        fun getTimeDaysAgo(daysAgo: Int): Long {
            val cal = java.util.Calendar.getInstance(tz)
            cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
            return cal.timeInMillis
        }

        // Case 1: Empty logs -> streak = 0
        assertEquals(0, RecoveryEngine.calculateStreak(emptyList()))

        // Case 2: Worked out today, yesterday, and 2 days ago -> streak = 3
        val logs3Days = listOf(
            LoggedWorkout(exerciseId = 1, weight = 50.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(0)),
            LoggedWorkout(exerciseId = 1, weight = 50.0, reps = 10, setNumber = 2, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(1)),
            LoggedWorkout(exerciseId = 2, weight = 100.0, reps = 5, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(2))
        )
        assertEquals(3, RecoveryEngine.calculateStreak(logs3Days))

        // Case 3: Worked out yesterday and 2 days ago, but NOT today -> streak = 2
        val logs2DaysNoToday = listOf(
            LoggedWorkout(exerciseId = 1, weight = 50.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(1)),
            LoggedWorkout(exerciseId = 2, weight = 100.0, reps = 5, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(2))
        )
        assertEquals(2, RecoveryEngine.calculateStreak(logs2DaysNoToday))

        // Case 4: Streak broken (worked out today and 2 days ago, but skipped yesterday) -> streak = 1
        val logsBroken = listOf(
            LoggedWorkout(exerciseId = 1, weight = 50.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(0)),
            LoggedWorkout(exerciseId = 2, weight = 100.0, reps = 5, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = getTimeDaysAgo(2))
        )
        assertEquals(1, RecoveryEngine.calculateStreak(logsBroken))
    }

    @Test
    fun testMuscleFatigueRecoveryEngine() {
        val exercises = listOf(
            Exercise(id = 1, name = "Bench Press", category = "Strength", description = "", targetMuscle = "Chest", equipment = "Barbell"),
            Exercise(id = 2, name = "Squats", category = "Strength", description = "", targetMuscle = "Legs", equipment = "None"),
            Exercise(id = 3, name = "Pull-ups", category = "Strength", description = "", targetMuscle = "Back", equipment = "Barbell")
        )

        val now = System.currentTimeMillis()
        val logs = listOf(
            // 2 chest sets in past 24 hours (within 48h)
            LoggedWorkout(exerciseId = 1, weight = 60.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = now - 1000),
            LoggedWorkout(exerciseId = 1, weight = 60.0, reps = 8, setNumber = 2, durationSeconds = 30, restTimeSeconds = 60, timestamp = now - 3600 * 1000),
            // 1 leg set 40 hours ago (within 48h)
            LoggedWorkout(exerciseId = 2, weight = 80.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = now - 40 * 3600 * 1000),
            // 1 back set 60 hours ago (OUTSIDE 48h)
            LoggedWorkout(exerciseId = 3, weight = 0.0, reps = 10, setNumber = 1, durationSeconds = 30, restTimeSeconds = 60, timestamp = now - 60 * 3600 * 1000)
        )

        val muscleSets = RecoveryEngine.calculateMuscleSetsInPast48Hours(logs, exercises)
        assertEquals(2, muscleSets["chest"])
        assertEquals(1, muscleSets["legs"])
        assertEquals(0, muscleSets["back"]) // outside 48 hours
        assertEquals(0, muscleSets["core"])
        assertEquals(0, muscleSets["arms"])
    }

    @Test
    @Throws(Exception::class)
    fun testWaterLogsPersistence() = runBlocking {
        val log1 = WaterLog(date = "2026-06-18", cups = 4)
        val log2 = WaterLog(date = "2026-06-17", cups = 6)

        nutritionDao.insertWaterLog(log1)
        nutritionDao.insertWaterLog(log2)

        val allLogs = nutritionDao.getAllWaterLogs().first()
        assertEquals(2, allLogs.size)

        // Find today's log
        val todayLog = allLogs.find { it.date == "2026-06-18" }
        assertNotNull(todayLog)
        assertEquals(4, todayLog?.cups)

        // Update today's cups
        nutritionDao.insertWaterLog(WaterLog(date = "2026-06-18", cups = 5))
        val updatedLogs = nutritionDao.getAllWaterLogs().first()
        val todayUpdatedLog = updatedLogs.find { it.date == "2026-06-18" }
        assertEquals(5, todayUpdatedLog?.cups)
    }

    @Test
    fun testDynamicDietPlanGenerator() {
        val targets = MacroTargets(
            calories = 2000,
            proteinGrams = 150,
            carbsGrams = 225,
            fatGrams = 55,
            fiberGrams = 28
        )
        val plan = DietGenerator.generateMealPlan(targets, "Gain Muscle")
        assertEquals(2000, plan.targetCalories)
        assertEquals("Gain Muscle", plan.goalName)
        
        // Assert breakfast foods exist and portion size calculations worked
        val oatmeal = plan.breakfast.find { it.name == "Oatmeal" }
        assertNotNull(oatmeal)
        // Breakfast calories is 30% of 2000 = 600. Oatmeal is 60% of that = 360 kcal. Oatmeal grams = 360 / 3.89 ~ 92.5, rounded to nearest 5g -> 95g.
        assertEquals("95g", oatmeal?.portion)
        
        // Assert lunch foods exist
        val chicken = plan.lunch.find { it.name == "Chicken Breast" }
        assertNotNull(chicken)
    }

    @Test
    fun testDynamicTrainingRoutineGenerator() {
        val profile = UserProfile(
            id = 1,
            name = "John Doe",
            age = 25,
            gender = "Male",
            height = 180.0,
            weight = 80.0,
            activityLevel = "Moderately Active",
            fitnessGoals = "Gain Muscle"
        )

        val exercises = listOf(
            Exercise(id = 1, name = "Push-ups", category = "Strength", description = "", targetMuscle = "Chest", equipment = "None"),
            Exercise(id = 2, name = "Squats", category = "Strength", description = "", targetMuscle = "Legs", equipment = "None"),
            Exercise(id = 3, name = "Pull-ups", category = "Strength", description = "", targetMuscle = "Back", equipment = "None"),
            Exercise(id = 4, name = "Running", category = "Cardio", description = "", targetMuscle = "Legs", equipment = "None"),
            Exercise(id = 5, name = "Yoga Stretch", category = "Flexibility", description = "", targetMuscle = "Full Body", equipment = "None")
        )

        // Case 1: No fatigued muscles -> Recommends Chest, Legs, Back for Gain Muscle
        val routine1 = TrainingGenerator.generateRoutine(profile, exercises, emptyMap())
        assertEquals("Gain Muscle", routine1.goalName)
        assertTrue(routine1.exercises.any { it.name == "Push-ups" })
        assertTrue(routine1.exercises.any { it.name == "Squats" })
        assertTrue(routine1.exercises.any { it.name == "Pull-ups" })

        // Case 2: Chest and Legs are fatigued -> Excludes Push-ups and Squats. Recommends Back/Yoga
        val fatigueMap = mapOf(
            "chest" to 5,
            "legs" to 4,
            "back" to 0,
            "core" to 0,
            "arms" to 0
        )
        val routine2 = TrainingGenerator.generateRoutine(profile, exercises, fatigueMap)
        assertTrue(routine2.exercises.none { it.name == "Push-ups" })
        assertTrue(routine2.exercises.none { it.name == "Squats" })
        assertTrue(routine2.exercises.none { it.name == "Running" })
        assertTrue(routine2.exercises.any { it.name == "Pull-ups" })
    }
}
