package com.example.gymapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "logged_workouts")
data class LoggedWorkout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Int,
    val weight: Double,
    val reps: Int,
    val setNumber: Int,
    val durationSeconds: Int,
    val restTimeSeconds: Int,
    val timestamp: Long
)
