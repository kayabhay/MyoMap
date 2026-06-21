package com.example.gymapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymapp.data.DataRepository
import com.example.gymapp.data.Exercise
import com.example.gymapp.data.LoggedMeal
import com.example.gymapp.data.LoggedWorkout
import com.example.gymapp.data.MacroTargets
import com.example.gymapp.data.NutritionEngine
import com.example.gymapp.data.RecoveryEngine
import com.example.gymapp.data.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

class DashboardViewModel(private val repository: DataRepository) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val calorieMacroTargets: StateFlow<MacroTargets> = userProfile.map { profile ->
        if (profile != null) {
            NutritionEngine.calculateTargets(
                weight = profile.weight,
                height = profile.height,
                age = profile.age,
                gender = profile.gender,
                activityLevel = profile.activityLevel,
                fitnessGoals = profile.fitnessGoals
            )
        } else {
            MacroTargets(2000, 150, 225, 55, 28)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MacroTargets(2000, 150, 225, 55, 28))

    val todayMeals: StateFlow<List<LoggedMeal>> = repository.loggedMeals.map { meals ->
        meals.filter { isToday(it.timestamp) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumedTotals: StateFlow<MacroTargets> = todayMeals.map { meals ->
        var calories = 0.0
        var protein = 0.0
        var carbs = 0.0
        var fat = 0.0
        var fiber = 0.0
        for (meal in meals) {
            val count = meal.servingCount
            calories += meal.calories * count
            protein += meal.protein * count
            carbs += meal.carbs * count
            fat += meal.fat * count
            fiber += meal.fiber * count
        }
        MacroTargets(
            calories = calories.roundToInt(),
            proteinGrams = protein.roundToInt(),
            carbsGrams = carbs.roundToInt(),
            fatGrams = fat.roundToInt(),
            fiberGrams = fiber.roundToInt()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MacroTargets(0, 0, 0, 0, 0))

    // Water tracking persisted in database
    val todayWaterCups: StateFlow<Int> = repository.waterLogs.map { logs ->
        val todayStr = getTodayDateString()
        logs.find { it.date == todayStr }?.cups ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun updateWaterCups(cups: Int) {
        viewModelScope.launch {
            repository.logWater(getTodayDateString(), cups)
        }
    }

    // Workout streak calculation
    val workoutStreak: StateFlow<Int> = repository.loggedWorkouts.map { logs ->
        RecoveryEngine.calculateStreak(logs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Muscle recovery stats (sets logged in past 48h)
    val muscleSetsInPast48h: StateFlow<Map<String, Int>> = combine(
        repository.loggedWorkouts,
        repository.exercises
    ) { logs, exercises ->
        RecoveryEngine.calculateMuscleSetsInPast48Hours(logs, exercises)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mapOf(
        "chest" to 0,
        "back" to 0,
        "legs" to 0,
        "core" to 0,
        "arms" to 0
    ))

    private fun isToday(timestamp: Long): Boolean {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        return target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
               target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    private fun getTodayDateString(): String {
        val cal = Calendar.getInstance()
        return String.format("%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }
}

class DashboardViewModelFactory(private val repository: DataRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
