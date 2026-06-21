package com.example.gymapp.ui.workouts

import android.content.Context
import android.os.CountDownTimer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymapp.data.DataRepository
import com.example.gymapp.data.Exercise
import com.example.gymapp.data.LoggedWorkout
import com.example.gymapp.data.OverloadEngine
import com.example.gymapp.data.OverloadSuggestion
import com.example.gymapp.data.UserProfile
import com.example.gymapp.data.TrainingGenerator
import com.example.gymapp.data.WorkoutRoutineSuggestion
import com.example.gymapp.data.RecoveryEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ExerciseViewModel(private val repository: DataRepository) : ViewModel() {
    
    val searchQuery = MutableStateFlow("")
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val exercises: StateFlow<List<Exercise>> = searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.exercises
            } else {
                repository.searchExercises(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val suggestedWorkoutRoutine: StateFlow<WorkoutRoutineSuggestion?> = combine(
        repository.userProfile,
        repository.exercises,
        repository.loggedWorkouts
    ) { profile, exercisesList, logs ->
        if (profile != null && exercisesList.isNotEmpty()) {
            val fatigueMap = RecoveryEngine.calculateMuscleSetsInPast48Hours(logs, exercisesList)
            TrainingGenerator.generateRoutine(profile, exercisesList, fatigueMap)
        } else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Rest Timer State
    val timerRunning = MutableStateFlow(false)
    val timerTimeRemaining = MutableStateFlow(0)
    private var countDownTimer: CountDownTimer? = null
        
    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }
    
    fun addExercise(exercise: Exercise) {
        viewModelScope.launch {
            repository.insertExercise(exercise)
        }
    }

    // Workout Logging
    fun getLogsForExercise(exerciseId: Int): Flow<List<LoggedWorkout>> {
        return repository.getLogsForExercise(exerciseId)
    }

    fun getOverloadSuggestion(exerciseId: Int): Flow<OverloadSuggestion> {
        val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
        return repository.getLogsForExercise(exerciseId).map { logs ->
            val recentLogs = logs.filter { it.timestamp >= oneWeekAgo }
            OverloadEngine.calculateSuggestion(recentLogs)
        }
    }

    fun logSet(exerciseId: Int, weight: Double, reps: Int, setNumber: Int, durationSeconds: Int, restTimeSeconds: Int) {
        viewModelScope.launch {
            val loggedSet = LoggedWorkout(
                exerciseId = exerciseId,
                weight = weight,
                reps = reps,
                setNumber = setNumber,
                durationSeconds = durationSeconds,
                restTimeSeconds = restTimeSeconds,
                timestamp = System.currentTimeMillis()
            )
            repository.logWorkoutSet(loggedSet)
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
        }
    }

    // Rest Timer operations
    fun startRestTimer(seconds: Int, context: Context) {
        countDownTimer?.cancel()
        timerTimeRemaining.value = seconds
        timerRunning.value = true

        countDownTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                timerTimeRemaining.value = (millisUntilFinished / 1000L).toInt()
            }

            override fun onFinish() {
                timerTimeRemaining.value = 0
                timerRunning.value = false
                com.example.gymapp.utils.NotificationHelper.showTimerFinishedNotification(context)
            }
        }.start()
    }

    fun stopRestTimer() {
        countDownTimer?.cancel()
        timerRunning.value = false
        timerTimeRemaining.value = 0
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }
}

class ExerciseViewModelFactory(private val repository: DataRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExerciseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExerciseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
