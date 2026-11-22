package com.gymwork.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkoutDay::class, Exercise::class, PlanItem::class, Session::class, SetLog::class],
    version = 1,
    exportSchema = true,
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao

    companion object {
        fun build(context: Context): GymDatabase =
            Room.databaseBuilder(context, GymDatabase::class.java, "gymwork.db").build()
    }
}
