package com.example.gymapp.ui.diet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymapp.data.DataRepository
import com.example.gymapp.data.FoodItem
import com.example.gymapp.data.LoggedMeal
import com.example.gymapp.data.MacroTargets
import com.example.gymapp.data.NutritionEngine
import com.example.gymapp.data.UserProfile
import com.example.gymapp.data.DietGenerator
import com.example.gymapp.data.SuggestedMealPlan
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

class DietViewModel(private val repository: DataRepository) : ViewModel() {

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
            MacroTargets(2000, 150, 225, 55, 28) // Sensible default fallback
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MacroTargets(2000, 150, 225, 55, 28))

    val suggestedMealPlan: StateFlow<SuggestedMealPlan?> = combine(
        calorieMacroTargets,
        userProfile
    ) { targets, profile ->
        if (profile != null) {
            DietGenerator.generateMealPlan(targets, profile.fitnessGoals)
        } else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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

    // Water logs from database
    val waterCups: StateFlow<Int> = repository.waterLogs.map { logs ->
        val todayStr = getTodayDateString()
        logs.find { it.date == todayStr }?.cups ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun updateWaterCups(cups: Int) {
        viewModelScope.launch {
            repository.logWater(getTodayDateString(), cups)
        }
    }

    private fun getTodayDateString(): String {
        val cal = Calendar.getInstance()
        return String.format("%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<FoodItem>> = _searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchFoodItems(query)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun logMeal(food: FoodItem, mealType: String, servings: Double) {
        viewModelScope.launch {
            val loggedMeal = LoggedMeal(
                foodName = food.name,
                calories = food.calories,
                protein = food.protein,
                carbs = food.carbs,
                fat = food.fat,
                fiber = food.fiber,
                mealType = mealType,
                servingCount = servings,
                timestamp = System.currentTimeMillis()
            )
            repository.logMeal(loggedMeal)
        }
    }

    fun logCustomMeal(
        name: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        fiber: Double,
        mealType: String,
        servings: Double
    ) {
        viewModelScope.launch {
            val loggedMeal = LoggedMeal(
                foodName = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                fiber = fiber,
                mealType = mealType,
                servingCount = servings,
                timestamp = System.currentTimeMillis()
            )
            repository.logMeal(loggedMeal)
        }
    }

    fun deleteLoggedMeal(mealId: Long) {
        viewModelScope.launch {
            repository.deleteLoggedMeal(mealId)
        }
    }

    fun addCustomFoodToDatabase(
        name: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        fiber: Double,
        servingSize: String
    ) {
        viewModelScope.launch {
            val foodItem = FoodItem(
                name = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                fiber = fiber,
                servingSize = servingSize
            )
            repository.insertFoodItem(foodItem)
        }
    }

    private fun isToday(timestamp: Long): Boolean {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        return target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
               target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }
}

class DietViewModelFactory(private val repository: DataRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DietViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DietViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
