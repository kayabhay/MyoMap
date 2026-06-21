package com.example.gymapp.data

import kotlin.math.roundToInt

data class SuggestedMeal(
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class SuggestedMealPlan(
    val goalName: String,
    val targetCalories: Int,
    val breakfast: List<SuggestedMeal>,
    val lunch: List<SuggestedMeal>,
    val dinner: List<SuggestedMeal>,
    val snacks: List<SuggestedMeal>
)

object DietGenerator {

    fun generateMealPlan(targets: MacroTargets, goal: String): SuggestedMealPlan {
        val totalCalories = targets.calories

        // Distribute calories across meals
        val breakfastCalories = totalCalories * 0.30
        val lunchCalories = totalCalories * 0.35
        val dinnerCalories = totalCalories * 0.25
        val snackCalories = totalCalories * 0.10

        // 1. Breakfast (Oatmeal & Whey Protein)
        // Oatmeal (3.89 kcal/g, 0.169g P, 0.663g C, 0.069g F)
        // Whey (120 kcal per 30g scoop, 24g P, 3g C, 1.5g F)
        val oatmealCal = breakfastCalories * 0.60
        val oatmealGrams = ((oatmealCal / 3.89) / 5).roundToInt() * 5 // round to nearest 5g
        val oatmealP = (oatmealGrams * 0.169).roundToInt()
        val oatmealC = (oatmealGrams * 0.663).roundToInt()
        val oatmealF = (oatmealGrams * 0.069).roundToInt()

        val wheyCal = breakfastCalories * 0.40
        val wheyScoops = ((wheyCal / 120.0) * 2).roundToInt() / 2.0 // round to nearest 0.5 scoop
        val wheyGrams = (wheyScoops * 30).roundToInt()
        val wheyActualCal = (wheyScoops * 120).roundToInt()
        val wheyP = (wheyScoops * 24).roundToInt()
        val wheyC = (wheyScoops * 3).roundToInt()
        val wheyF = (wheyScoops * 1.5).roundToInt()

        val breakfastList = listOf(
            SuggestedMeal("Oatmeal", "${oatmealGrams}g", oatmealCal.roundToInt(), oatmealP, oatmealC, oatmealF),
            SuggestedMeal("Whey Protein", "${wheyScoops} scoop(s) (${wheyGrams}g)", wheyActualCal, wheyP, wheyC, wheyF)
        )

        // 2. Lunch (Chicken Breast & White Rice & Broccoli)
        // Chicken (1.65 kcal/g, 0.31g P, 0g C, 0.036g F)
        // White Rice (1.30 kcal/g, 0.027g P, 0.28g C, 0.003g F)
        // Broccoli (0.34 kcal/g, 0.028g P, 0.066g C, 0.003g F)
        val chickenCal = lunchCalories * 0.50
        val chickenGrams = ((chickenCal / 1.65) / 5).roundToInt() * 5
        val chickenP = (chickenGrams * 0.31).roundToInt()
        val chickenC = 0
        val chickenF = (chickenGrams * 0.036).roundToInt()

        val riceCal = lunchCalories * 0.40
        val riceGrams = ((riceCal / 1.30) / 10).roundToInt() * 10
        val riceP = (riceGrams * 0.027).roundToInt()
        val riceC = (riceGrams * 0.28).roundToInt()
        val riceF = (riceGrams * 0.003).roundToInt()

        val broccoliCal = lunchCalories * 0.10
        val broccoliGrams = ((broccoliCal / 0.34) / 10).roundToInt() * 10
        val broccoliP = (broccoliGrams * 0.028).roundToInt()
        val broccoliC = (broccoliGrams * 0.066).roundToInt()
        val broccoliF = (broccoliGrams * 0.003).roundToInt()

        val lunchList = listOf(
            SuggestedMeal("Chicken Breast", "${chickenGrams}g", chickenCal.roundToInt(), chickenP, chickenC, chickenF),
            SuggestedMeal("White Rice", "${riceGrams}g", riceCal.roundToInt(), riceP, riceC, riceF),
            SuggestedMeal("Steamed Broccoli", "${broccoliGrams}g", broccoliCal.roundToInt(), broccoliP, broccoliC, broccoliF)
        )

        // 3. Dinner (Salmon Fillet & Sweet Potato)
        // Salmon (2.08 kcal/g, 0.20g P, 0g C, 0.13g F)
        // Sweet Potato (0.86 kcal/g, 0.016g P, 0.20g C, 0.001g F)
        val salmonCal = dinnerCalories * 0.60
        val salmonGrams = ((salmonCal / 2.08) / 5).roundToInt() * 5
        val salmonP = (salmonGrams * 0.20).roundToInt()
        val salmonC = 0
        val salmonF = (salmonGrams * 0.13).roundToInt()

        val sweetPotatoCal = dinnerCalories * 0.40
        val sweetPotatoGrams = ((sweetPotatoCal / 0.86) / 10).roundToInt() * 10
        val sweetPotatoP = (sweetPotatoGrams * 0.016).roundToInt()
        val sweetPotatoC = (sweetPotatoGrams * 0.20).roundToInt()
        val sweetPotatoF = (sweetPotatoGrams * 0.001).roundToInt()

        val dinnerList = listOf(
            SuggestedMeal("Salmon Fillet", "${salmonGrams}g", salmonCal.roundToInt(), salmonP, salmonC, salmonF),
            SuggestedMeal("Sweet Potato", "${sweetPotatoGrams}g", sweetPotatoCal.roundToInt(), sweetPotatoP, sweetPotatoC, sweetPotatoF)
        )

        // 4. Snacks (Almonds & Apple)
        // Almonds (5.79 kcal/g, 0.211g P, 0.216g C, 0.499g F)
        // Apple (0.52 kcal/g, 0.003g P, 0.138g C, 0.002g F)
        val almondsCal = snackCalories * 0.65
        val almondsGrams = ((almondsCal / 5.79) / 5).roundToInt() * 5
        val almondsP = (almondsGrams * 0.211).roundToInt()
        val almondsC = (almondsGrams * 0.216).roundToInt()
        val almondsF = (almondsGrams * 0.499).roundToInt()

        val appleCal = snackCalories * 0.35
        val appleGrams = ((appleCal / 0.52) / 10).roundToInt() * 10
        val appleP = (appleGrams * 0.003).roundToInt()
        val appleC = (appleGrams * 0.138).roundToInt()
        val appleF = (appleGrams * 0.002).roundToInt()

        val snackList = listOf(
            SuggestedMeal("Almonds", "${almondsGrams}g", almondsCal.roundToInt(), almondsP, almondsC, almondsF),
            SuggestedMeal("Red Apple", "${appleGrams}g", appleCal.roundToInt(), appleP, appleC, appleF)
        )

        return SuggestedMealPlan(
            goalName = goal,
            targetCalories = totalCalories,
            breakfast = breakfastList,
            lunch = lunchList,
            dinner = dinnerList,
            snacks = snackList
        )
    }
}
