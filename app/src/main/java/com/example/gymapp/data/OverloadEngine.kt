package com.example.gymapp.data

import kotlin.math.roundToInt

data class OverloadSuggestion(
    val recommendedWeight: Double,
    val recommendedReps: Int,
    val reason: String
)

object OverloadEngine {
    fun calculateSuggestion(previousSets: List<LoggedWorkout>): OverloadSuggestion {
        if (previousSets.isEmpty()) {
            return OverloadSuggestion(
                recommendedWeight = 10.0,
                recommendedReps = 10,
                reason = "No previous history found. Start with a light, comfortable weight to find your baseline."
            )
        }

        // Find the set with the highest weight. If weight is same, find the one with highest reps.
        val bestSet = previousSets.sortedWith(
            compareByDescending<LoggedWorkout> { it.weight }.thenByDescending { it.reps }
        ).first()

        return when {
            bestSet.reps >= 10 -> {
                // Progressive weight overload: Increase weight by ~5%, rounded to nearest 0.5 kg, min +2.5 kg.
                val percentageIncrease = bestSet.weight * 0.05
                val rawNewWeight = bestSet.weight + maxOf(2.5, (percentageIncrease * 2).roundToInt() / 2.0)
                val newWeight = (rawNewWeight * 2.0).roundToInt() / 2.0
                OverloadSuggestion(
                    recommendedWeight = newWeight,
                    recommendedReps = 8,
                    reason = "You completed ${bestSet.reps} reps at ${bestSet.weight} kg. Suggesting weight increase to ${newWeight} kg for 8 reps to build strength."
                )
            }
            else -> {
                // Progressive volume overload: Increase reps by 1 at the same weight.
                val newReps = bestSet.reps + 1
                OverloadSuggestion(
                    recommendedWeight = bestSet.weight,
                    recommendedReps = newReps,
                    reason = "You completed ${bestSet.reps} reps at ${bestSet.weight} kg. Suggesting to increase volume to ${newReps} reps before increasing weight."
                )
            }
        }
    }
}
