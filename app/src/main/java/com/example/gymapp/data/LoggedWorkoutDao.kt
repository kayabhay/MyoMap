package com.example.gymapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoggedWorkoutDao {
    @Query("SELECT * FROM logged_workouts ORDER BY timestamp DESC, id DESC")
    fun getAllLogs(): Flow<List<LoggedWorkout>>

    @Query("SELECT * FROM logged_workouts WHERE exerciseId = :exerciseId ORDER BY timestamp DESC, id DESC")
    fun getLogsForExercise(exerciseId: Int): Flow<List<LoggedWorkout>>

    @Query("SELECT * FROM logged_workouts WHERE exerciseId = :exerciseId AND timestamp >= :minTimestamp ORDER BY weight DESC, reps DESC")
    suspend fun getHighestSetsForExerciseAfter(exerciseId: Int, minTimestamp: Long): List<LoggedWorkout>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoggedWorkout(loggedWorkout: LoggedWorkout)

    @Query("DELETE FROM logged_workouts")
    suspend fun clearAllLogs()
}
