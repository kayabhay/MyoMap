package com.example.gymapp.data

import kotlin.math.roundToInt

data class MacroTargets(
    val calories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int
)

object NutritionEngine {
    fun calculateBmr(weight: Double, height: Double, age: Int, gender: String): Double {
        val genderFactor = if (gender.trim().lowercase() == "female") -161.0 else 5.0
        return (10.0 * weight) + (6.25 * height) - (5.0 * age) + genderFactor
    }

    fun calculateTdee(bmr: Double, activityLevel: String): Double {
        val factor = when (activityLevel.trim()) {
            "Sedentary" -> 1.2
            "Lightly Active" -> 1.375
            "Moderately Active" -> 1.55
            "Very Active" -> 1.725
            else -> 1.3
        }
        return bmr * factor
    }

    fun calculateTargets(
        weight: Double,
        height: Double,
        age: Int,
        gender: String,
        activityLevel: String,
        fitnessGoals: String
    ): MacroTargets {
        val bmr = calculateBmr(weight, height, age, gender)
        val tdee = calculateTdee(bmr, activityLevel)
        
        // Calorie adjustment based on fitness goals
        val targetCalories = when {
            fitnessGoals.contains("Lose", ignoreCase = true) || fitnessGoals.contains("Cut", ignoreCase = true) -> {
                (tdee - 500.0).coerceAtLeast(1200.0)
            }
            fitnessGoals.contains("Gain", ignoreCase = true) || fitnessGoals.contains("Bulk", ignoreCase = true) -> {
                tdee + 300.0
            }
            else -> {
                tdee
            }
        }.roundToInt()

        // Macro Targets (based on standard sports nutrition: 30% Protein, 45% Carbs, 25% Fat)
        val proteinCal = targetCalories * 0.30
        val carbsCal = targetCalories * 0.45
        val fatCal = targetCalories * 0.25

        val protein = (proteinCal / 4.0).roundToInt()
        val carbs = (carbsCal / 4.0).roundToInt()
        val fat = (fatCal / 9.0).roundToInt()
        val fiber = ((targetCalories / 1000.0) * 14.0).coerceAtLeast(25.0).roundToInt()

        return MacroTargets(
            calories = targetCalories,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            fiberGrams = fiber
        )
    }
}
