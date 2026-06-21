package com.example.gymapp.data

import java.util.Locale

data class RecommendedExercise(
    val id: Int,
    val name: String,
    val sets: Int,
    val reps: Int,
    val description: String,
    val targetMuscle: String
)

data class WorkoutRoutineSuggestion(
    val goalName: String,
    val routineName: String,
    val exercises: List<RecommendedExercise>,
    val reasoning: String
)

object TrainingGenerator {

    fun generateRoutine(
        profile: UserProfile,
        allExercises: List<Exercise>,
        fatigueMap: Map<String, Int>
    ): WorkoutRoutineSuggestion {
        val goal = profile.fitnessGoals.trim().lowercase(Locale.ROOT)
        
        // 1. Determine sets/reps parameters based on goal
        val isGainMuscle = goal.contains("gain") || goal.contains("bulk") || goal.contains("muscle") || goal.contains("strength")
        val isLoseWeight = goal.contains("lose") || goal.contains("fat") || goal.contains("cut") || goal.contains("weight")

        val (defaultSets, defaultReps, goalLabel) = when {
            isGainMuscle -> Triple(3, 8, "Strength & Hypertrophy")
            isLoseWeight -> Triple(3, 12, "Caloric Burn & Endurance")
            else -> Triple(3, 10, "Balanced Conditioning")
        }

        // 2. Identify fatigued muscles (Red: sets >= 4 in last 48h)
        val fatiguedMuscles = fatigueMap.filter { it.value >= 4 }.keys

        // If all major muscle groups are fatigued, recommend active recovery
        val majorMuscleKeys = listOf("chest", "back", "legs", "core", "arms")
        val fatiguedCount = majorMuscleKeys.count { fatiguedMuscles.contains(it) }

        if (fatiguedCount >= 4 || allExercises.isEmpty()) {
            // Find a flexibility / full body exercise like Yoga Stretch
            val recoveryExercise = allExercises.find { it.category.lowercase(Locale.ROOT) == "flexibility" }
                ?: Exercise(name = "Yoga Stretch", category = "Flexibility", description = "Relaxing full body stretch routine for flexibility and mindfulness.", targetMuscle = "Full Body", equipment = "None")
            
            return WorkoutRoutineSuggestion(
                goalName = profile.fitnessGoals,
                routineName = "Active Recovery & Mobility",
                exercises = listOf(
                    RecommendedExercise(
                        id = recoveryExercise.id,
                        name = recoveryExercise.name,
                        sets = 1,
                        reps = 1,
                        description = "Perform a light stretching routine. Hold each pose for 30-45 seconds.",
                        targetMuscle = recoveryExercise.targetMuscle
                    )
                ),
                reasoning = "All your major muscle groups are fatigued (sets >= 4 in the past 48h). Recommending active recovery and stretching today to prevent overtraining and promote tissue repair."
            )
        }

        // 3. Filter exercises to exclude fatigued muscles
        val availableExercises = allExercises.filter { exercise ->
            val muscle = when (exercise.targetMuscle.trim().lowercase(Locale.ROOT)) {
                "chest" -> "chest"
                "back" -> "back"
                "legs" -> "legs"
                "abs", "core" -> "core"
                "arms", "biceps", "triceps" -> "arms"
                else -> null
            }
            muscle == null || !fatiguedMuscles.contains(muscle)
        }

        // 4. Select exercises to build today's routine
        val selected = mutableListOf<RecommendedExercise>()

        // Helper to select one exercise of a specific category or target muscle
        fun addExerciseByMuscle(muscleName: String) {
            val ex = availableExercises.find { it.targetMuscle.equals(muscleName, ignoreCase = true) }
            if (ex != null && selected.none { it.id == ex.id }) {
                selected.add(
                    RecommendedExercise(
                        id = ex.id,
                        name = ex.name,
                        sets = defaultSets,
                        reps = defaultReps,
                        description = ex.description,
                        targetMuscle = ex.targetMuscle
                    )
                )
            }
        }

        // Goal-specific routine composition:
        if (isLoseWeight) {
            // Lose Weight: Prefer Cardio (Running) + Core (Plank) + a lower body or upper body compound
            val runningEx = availableExercises.find { it.category.lowercase(Locale.ROOT) == "cardio" }
            if (runningEx != null) {
                selected.add(
                    RecommendedExercise(
                        id = runningEx.id,
                        name = runningEx.name,
                        sets = 1,
                        reps = 20, // 20 minutes run
                        description = "Log 20 minutes of steady-state cardio to build heart health and burn fat.",
                        targetMuscle = runningEx.targetMuscle
                    )
                )
            }
            addExerciseByMuscle("Abs")
            addExerciseByMuscle("Chest")
            addExerciseByMuscle("Legs")
        } else if (isGainMuscle) {
            // Gain Muscle: Focus on major strength categories (Squats, Pull-ups, Push-ups, Bicep Curl)
            addExerciseByMuscle("Chest")
            addExerciseByMuscle("Legs")
            addExerciseByMuscle("Back")
            addExerciseByMuscle("Arms")
        } else {
            // Balanced: Core + Upper + Lower
            addExerciseByMuscle("Abs")
            addExerciseByMuscle("Chest")
            addExerciseByMuscle("Legs")
        }

        // Fallback: If we couldn't select anything because of strict filtering, select the first 2 available exercises
        if (selected.isEmpty() && availableExercises.isNotEmpty()) {
            availableExercises.take(2).forEach { ex ->
                selected.add(
                    RecommendedExercise(
                        id = ex.id,
                        name = ex.name,
                        sets = defaultSets,
                        reps = defaultReps,
                        description = ex.description,
                        targetMuscle = ex.targetMuscle
                    )
                )
            }
        }

        // Create descriptive reasoning
        val freshMuscles = majorMuscleKeys.filter { !fatiguedMuscles.contains(it) }.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }
        val fatigueWarning = if (fatiguedMuscles.isNotEmpty()) {
            " Skipping fatigued muscle groups (${fatiguedMuscles.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }}) to allow recovery."
        } else ""

        val reasoningText = "Custom routine for ${profile.fitnessGoals} ($goalLabel). Focusing on fresh muscle groups: $freshMuscles.$fatigueWarning"

        return WorkoutRoutineSuggestion(
            goalName = profile.fitnessGoals,
            routineName = "$goalLabel Workout Split",
            exercises = selected.take(3), // recommend maximum 3 exercises for a simple daily routine
            reasoning = reasoningText
        )
    }
}
