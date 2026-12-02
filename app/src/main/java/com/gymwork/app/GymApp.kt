package com.gymwork.app

import android.app.Application
import com.gymwork.app.data.db.GymDatabase
import com.gymwork.app.data.repo.WorkoutRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GymApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var repository: WorkoutRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WorkoutRepository(GymDatabase.build(this))
        val prefs = getSharedPreferences("seed", MODE_PRIVATE)
        appScope.launch {
            val v = repository.syncSeedData(prefs.getInt("version", 0))
            prefs.edit().putInt("version", v).apply()
        }
    }
}
