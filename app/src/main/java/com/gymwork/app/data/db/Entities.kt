package com.gymwork.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** 菜單組合（沿用原本「訓練日」資料表）。 */
@Entity(tableName = "workout_day")
data class WorkoutDay(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,          // e.g. "Day 1 Push"
    val subtitle: String,      // e.g. "胸＋三頭肌"
    @Deprecated("不再使用：訓練日改為依課表順序輪替。保留欄位以避免 Room migration 重建資料表造成 CASCADE 刪除。")
    val weekday: Int? = null,
    val colorHex: Long,        // ARGB
    val sortOrder: Int,
    val category: String = "", // 組合類型，見 SeedData.categories
    val seedKey: String? = null, // 內建組合的穩定 key；使用者自建為 null
)

@Entity(tableName = "exercise")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameZh: String,
    val nameEn: String,
    val equipment: String,
    val primaryMuscles: String,
    val cuesText: String,      // 動作要點，每行一點
    val imageKey: String? = null, // drawable 名稱，例如 "ex_chest_press"；null 或找不到 → placeholder
    val muscleGroup: String = "", // 部位分類，見 SeedData.muscleGroups；空字串 = 未分類
    val seedKey: String? = null,  // 內建動作的穩定 key；使用者自建為 null
)

@Entity(
    tableName = "plan_item",
    foreignKeys = [
        ForeignKey(entity = WorkoutDay::class, parentColumns = ["id"], childColumns = ["dayId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("dayId"), Index("exerciseId")],
)
data class PlanItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: Long,
    val exerciseId: Long,
    val sortOrder: Int,
    val targetSets: Int,
    val repMin: Int,
    val repMax: Int,
    val currentWeightKg: Double,
    val weightIncrementKg: Double = 2.5,
    val note: String = "",
)

@Entity(
    tableName = "session",
    foreignKeys = [
        ForeignKey(entity = WorkoutDay::class, parentColumns = ["id"], childColumns = ["dayId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("dayId")],
)
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayId: Long,
    val dateEpochDay: Long,    // LocalDate.toEpochDay()
    val startedAt: Long,
    val finishedAt: Long?,
    val note: String = "",
)

@Entity(
    tableName = "set_log",
    foreignKeys = [
        ForeignKey(entity = Session::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("sessionId"), Index("exerciseId")],
)
data class SetLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val setIndex: Int,
    val weightKg: Double,
    val reps: Int,
    val rir: Int? = null,
)

/** PlanItem joined with its Exercise. */
data class PlanItemWithExercise(
    @androidx.room.Embedded val item: PlanItem,
    @androidx.room.Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: Exercise,
)

/** A set log with the session's date, for history/trend views. */
data class SetLogWithDate(
    @androidx.room.Embedded val log: SetLog,
    val dateEpochDay: Long,
)
