package com.gymwork.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WorkoutDay::class, Exercise::class, PlanItem::class, Session::class, SetLog::class],
    version = 2,
    exportSchema = true,
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao

    companion object {
        fun build(context: Context): GymDatabase =
            Room.databaseBuilder(context, GymDatabase::class.java, "gymwork.db")
                .addMigrations(MIGRATION_1_2)
                .build()

        /**
         * v2：訓練日改為「菜單組合」，動作加上部位分類。
         * 只用 ADD COLUMN，不重建資料表，避免 CASCADE 刪掉訓練紀錄。
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_day ADD COLUMN category TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE workout_day ADD COLUMN seedKey TEXT")
                db.execSQL("ALTER TABLE exercise ADD COLUMN muscleGroup TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercise ADD COLUMN seedKey TEXT")
                // v1 內建動作的 imageKey 都是 "ex_<key>"；使用者自建的動作 imageKey 為 null
                db.execSQL("UPDATE exercise SET seedKey = substr(imageKey, 4) WHERE imageKey LIKE 'ex!_%' ESCAPE '!'")
                // v1 的四個訓練日 App 內無法改名，可用原名稱對應到內建組合
                SeedData.legacyDayNames.forEach { (oldName, key) ->
                    val c = SeedData.combos.first { it.key == key }
                    db.execSQL(
                        "UPDATE workout_day SET seedKey = ?, category = ?, name = ?, subtitle = ? WHERE name = ? AND seedKey IS NULL",
                        arrayOf(c.key, c.category, c.name, c.subtitle, oldName),
                    )
                }
            }
        }
    }
}
