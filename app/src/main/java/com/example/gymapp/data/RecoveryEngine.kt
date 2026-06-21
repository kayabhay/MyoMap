package com.example.gymapp.data

import java.util.Calendar
import java.util.TimeZone

object RecoveryEngine {

    fun calculateStreak(logs: List<LoggedWorkout>): Int {
        if (logs.isEmpty()) return 0
        
        val tz = TimeZone.getDefault()
        
        // Convert log timestamps to unique date strings in local timezone: "YYYY-MM-DD"
        val logDates = logs.map { log ->
            val cal = Calendar.getInstance(tz).apply { timeInMillis = log.timestamp }
            String.format("%04d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        }.toSet()

        val today = Calendar.getInstance(tz)
        val todayStr = String.format("%04d-%02d-%02d", today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH))
        
        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayStr = String.format("%04d-%02d-%02d", yesterday.get(Calendar.YEAR), yesterday.get(Calendar.MONTH) + 1, yesterday.get(Calendar.DAY_OF_MONTH))

        // If user didn't log anything today AND didn't log anything yesterday, the streak is broken (0)
        if (!logDates.contains(todayStr) && !logDates.contains(yesterdayStr)) {
            return 0
        }

        // Start checking backwards from either today or yesterday depending on which one has logs
        val startCheck = if (logDates.contains(todayStr)) today else yesterday
        var streak = 0
        val checkDate = startCheck.clone() as Calendar

        while (true) {
            val dateStr = String.format("%04d-%02d-%02d", checkDate.get(Calendar.YEAR), checkDate.get(Calendar.MONTH) + 1, checkDate.get(Calendar.DAY_OF_MONTH))
            if (logDates.contains(dateStr)) {
                streak++
                checkDate.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    /**
     * Calculates the number of sets completed per muscle group in the past 48 hours.
     * Returns a map of normalized muscle name (lowercase: chest, back, legs, core, arms) to sets completed.
     */
    fun calculateMuscleSetsInPast48Hours(
        logs: List<LoggedWorkout>,
        exercises: List<Exercise>
    ): Map<String, Int> {
        val minTimestamp = System.currentTimeMillis() - (48 * 60 * 60 * 1000)
        val recentLogs = logs.filter { it.timestamp >= minTimestamp }
        val exerciseMap = exercises.associateBy { it.id }

        val muscleSets = mutableMapOf<String, Int>(
            "chest" to 0,
            "back" to 0,
            "legs" to 0,
            "core" to 0,
            "arms" to 0
        )

        for (log in recentLogs) {
            val exercise = exerciseMap[log.exerciseId]
            if (exercise != null) {
                val muscleKey = when (exercise.targetMuscle.trim().lowercase()) {
                    "chest" -> "chest"
                    "back" -> "back"
                    "legs" -> "legs"
                    "abs", "core" -> "core"
                    "arms", "biceps", "triceps" -> "arms"
                    else -> null
                }
                if (muscleKey != null) {
                    muscleSets[muscleKey] = (muscleSets[muscleKey] ?: 0) + 1
                }
            }
        }

        return muscleSets
    }
}
