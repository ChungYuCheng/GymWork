package com.gymwork.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {
    // ---- Days ----
    @Query("SELECT * FROM workout_day ORDER BY sortOrder")
    fun observeDays(): Flow<List<WorkoutDay>>

    @Query("SELECT * FROM workout_day WHERE id = :id")
    suspend fun getDay(id: Long): WorkoutDay?

    @Query("SELECT * FROM workout_day")
    suspend fun getDays(): List<WorkoutDay>

    @Insert
    suspend fun insertDay(day: WorkoutDay): Long

    @Update
    suspend fun updateDay(day: WorkoutDay)

    @Delete
    suspend fun deleteDay(day: WorkoutDay)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM workout_day")
    suspend fun maxDaySortOrder(): Int

    // ---- Exercises ----
    @Query("SELECT * FROM exercise ORDER BY nameZh")
    fun observeExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercise WHERE id = :id")
    fun observeExercise(id: Long): Flow<Exercise?>

    @Query("SELECT * FROM exercise")
    suspend fun getExercises(): List<Exercise>

    @Insert
    suspend fun insertExercise(e: Exercise): Long

    @Update
    suspend fun updateExercise(e: Exercise)

    // ---- Plan items ----
    @Transaction
    @Query("SELECT * FROM plan_item WHERE dayId = :dayId ORDER BY sortOrder")
    fun observePlan(dayId: Long): Flow<List<PlanItemWithExercise>>

    @Transaction
    @Query("SELECT * FROM plan_item WHERE dayId = :dayId ORDER BY sortOrder")
    suspend fun getPlan(dayId: Long): List<PlanItemWithExercise>

    @Query("SELECT * FROM plan_item WHERE exerciseId = :exerciseId")
    fun observePlanItemsForExercise(exerciseId: Long): Flow<List<PlanItem>>

    @Query("SELECT * FROM plan_item")
    fun observeAllPlanItems(): Flow<List<PlanItem>>

    @Query("SELECT * FROM plan_item WHERE exerciseId IN (:exerciseIds)")
    suspend fun getPlanItemsForExercises(exerciseIds: List<Long>): List<PlanItem>

    @Insert
    suspend fun insertPlanItem(item: PlanItem): Long

    @Update
    suspend fun updatePlanItem(item: PlanItem)

    @Update
    suspend fun updatePlanItems(items: List<PlanItem>)

    @Delete
    suspend fun deletePlanItem(item: PlanItem)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM plan_item WHERE dayId = :dayId")
    suspend fun maxSortOrder(dayId: Long): Int

    // ---- Sessions ----
    @Insert
    suspend fun insertSession(s: Session): Long

    @Update
    suspend fun updateSession(s: Session)

    @Delete
    suspend fun deleteSession(s: Session)

    @Query("SELECT COUNT(*) FROM session WHERE dayId = :dayId")
    suspend fun countSessionsForDay(dayId: Long): Int

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun getSession(id: Long): Session?

    @Query("SELECT * FROM session ORDER BY dateEpochDay DESC, startedAt DESC")
    fun observeSessions(): Flow<List<Session>>

    @Query("SELECT * FROM session WHERE dayId = :dayId ORDER BY dateEpochDay DESC, startedAt DESC LIMIT 1")
    fun observeLastSessionForDay(dayId: Long): Flow<Session?>

    @Query("SELECT * FROM session ORDER BY dateEpochDay DESC, startedAt DESC, id DESC LIMIT 1")
    fun observeLatestSession(): Flow<Session?>

    // ---- Set logs ----
    @Insert
    suspend fun insertSetLogs(logs: List<SetLog>)

    @Query("DELETE FROM set_log WHERE sessionId = :sessionId")
    suspend fun deleteSetLogsForSession(sessionId: Long)

    @Query("SELECT * FROM set_log WHERE sessionId = :sessionId ORDER BY id")
    suspend fun getSetLogs(sessionId: Long): List<SetLog>

    @Query("SELECT * FROM set_log WHERE sessionId = :sessionId ORDER BY id")
    fun observeSetLogs(sessionId: Long): Flow<List<SetLog>>

    @Query("SELECT set_log.*, session.dateEpochDay AS dateEpochDay FROM set_log JOIN session ON set_log.sessionId = session.id WHERE set_log.exerciseId = :exerciseId ORDER BY session.dateEpochDay DESC, session.startedAt DESC, set_log.setIndex")
    fun observeExerciseHistory(exerciseId: Long): Flow<List<SetLogWithDate>>

    /** All set logs from the most recent session that contains this exercise. */
    @Query("SELECT * FROM set_log WHERE exerciseId = :exerciseId AND sessionId = (SELECT s.id FROM session s JOIN set_log l ON l.sessionId = s.id WHERE l.exerciseId = :exerciseId ORDER BY s.dateEpochDay DESC, s.startedAt DESC LIMIT 1) ORDER BY setIndex")
    fun observeLastSetsForExercise(exerciseId: Long): Flow<List<SetLog>>

    @Query("SELECT * FROM set_log WHERE exerciseId = :exerciseId AND sessionId = (SELECT s.id FROM session s JOIN set_log l ON l.sessionId = s.id WHERE l.exerciseId = :exerciseId ORDER BY s.dateEpochDay DESC, s.startedAt DESC LIMIT 1) ORDER BY setIndex")
    suspend fun getLastSetsForExercise(exerciseId: Long): List<SetLog>

    @Query("SELECT * FROM set_log")
    fun observeAllSetLogs(): Flow<List<SetLog>>
}
