package com.example.gymapp

import android.app.Application
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.DefaultDataRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class GymApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())
    
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    
    val repository by lazy { 
        DefaultDataRepository(
            database.userProfileDao(), 
            database.exerciseDao(),
            database.loggedWorkoutDao(),
            database.nutritionDao()
        ) 
    }

    override fun onCreate() {
        super.onCreate()
        com.example.gymapp.utils.NotificationHelper.createNotificationChannel(this)
    }
}
