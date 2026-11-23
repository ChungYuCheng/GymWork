package com.gymwork.app.data.repo

import androidx.room.withTransaction
import com.gymwork.app.data.db.Exercise
import com.gymwork.app.data.db.GymDatabase
import com.gymwork.app.data.db.PlanItem
import com.gymwork.app.data.db.PlanItemWithExercise
import com.gymwork.app.data.db.SeedData
import com.gymwork.app.data.db.Session
import com.gymwork.app.data.db.SetLog
import com.gymwork.app.data.db.WorkoutDay
import com.gymwork.app.domain.ProgressionCalculator
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

/** 使用者在訓練畫面輸入的一組資料 */
data class SetInput(val exerciseId: Long, val weightKg: Double, val reps: Int, val rir: Int?)

class WorkoutRepository(private val db: GymDatabase) {
    private val dao = db.dao()

    val days = dao.observeDays()
    val exercises = dao.observeExercises()
    val sessions = dao.observeSessions()
    val latestSession = dao.observeLatestSession()
    val allSetLogs = dao.observeAllSetLogs()

    fun plan(dayId: Long) = dao.observePlan(dayId)
    fun exercise(id: Long) = dao.observeExercise(id)
    fun exerciseHistory(exerciseId: Long) = dao.observeExerciseHistory(exerciseId)
    fun lastSetsForExercise(exerciseId: Long) = dao.observeLastSetsForExercise(exerciseId)
    fun lastSessionForDay(dayId: Long) = dao.observeLastSessionForDay(dayId)
    fun setLogs(sessionId: Long) = dao.observeSetLogs(sessionId)

    suspend fun getDay(id: Long) = dao.getDay(id)
    suspend fun getPlan(dayId: Long) = dao.getPlan(dayId)
    suspend fun getSession(id: Long) = dao.getSession(id)
    suspend fun getSetLogs(sessionId: Long) = dao.getSetLogs(sessionId)
    suspend fun getLastSets(exerciseId: Long) = dao.getLastSetsForExercise(exerciseId)

    suspend fun seedIfEmpty() {
        if (dao.observeDays().first().isNotEmpty()) return
        db.withTransaction {
            val exIds = SeedData.exercises.associate { e ->
                e.key to dao.insertExercise(
                    Exercise(
                        nameZh = e.nameZh, nameEn = e.nameEn, equipment = e.equipment,
                        primaryMuscles = e.muscles, cuesText = e.cues.joinToString("\n"),
                        imageKey = "ex_${e.key}",
                    )
                )
            }
            val dayIds = SeedData.days.mapIndexed { i, d ->
                val dayId = dao.insertDay(WorkoutDay(name = d.name, subtitle = d.subtitle, colorHex = d.color, sortOrder = i))
                d.items.forEachIndexed { j, it ->
                    dao.insertPlanItem(
                        PlanItem(
                            dayId = dayId, exerciseId = exIds.getValue(it.exKey), sortOrder = j,
                            targetSets = it.sets, repMin = it.repMin, repMax = it.repMax,
                            currentWeightKg = it.weight, weightIncrementKg = it.increment, note = it.note,
                        )
                    )
                }
                dayId
            }
            SeedData.logs.forEach { log ->
                val start = log.date.atTime(19, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val sid = dao.insertSession(Session(dayId = dayIds[log.dayIndex], dateEpochDay = log.date.toEpochDay(), startedAt = start, finishedAt = start + 60 * 60_000))
                val counters = mutableMapOf<String, Int>()
                dao.insertSetLogs(log.sets.map { (key, w, rr) ->
                    val idx = counters.merge(key, 1, Int::plus)!!
                    SetLog(sessionId = sid, exerciseId = exIds.getValue(key), setIndex = idx, weightKg = w, reps = rr.first, rir = rr.second)
                })
            }
        }
    }

    /**
     * 儲存（或覆寫）一次訓練。sessionId 為 null 時新增。
     * updateWeights = true 時，把該日菜單的目前重量更新為每個動作的工作重量
     * （至少完成目標組數的最高重量，見 [ProgressionCalculator.workingWeight]）。
     */
    suspend fun saveSession(
        sessionId: Long?,
        dayId: Long,
        date: LocalDate,
        sets: List<SetInput>,
        note: String,
        updateWeights: Boolean,
    ): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        // 編輯中的紀錄若已被刪除，改為新增一筆，避免資料遺失或崩潰
        val old = sessionId?.let { dao.getSession(it) }
        val id = if (old == null) {
            dao.insertSession(Session(dayId = dayId, dateEpochDay = date.toEpochDay(), startedAt = now, finishedAt = now, note = note))
        } else {
            dao.updateSession(old.copy(dateEpochDay = date.toEpochDay(), note = note, finishedAt = old.finishedAt ?: now))
            dao.deleteSetLogsForSession(old.id)
            old.id
        }
        val counters = mutableMapOf<Long, Int>()
        dao.insertSetLogs(sets.map {
            SetLog(sessionId = id, exerciseId = it.exerciseId, setIndex = counters.merge(it.exerciseId, 1, Int::plus)!!, weightKg = it.weightKg, reps = it.reps, rir = it.rir)
        })
        if (updateWeights) {
            val weightsByEx = sets.filter { it.reps > 0 }.groupBy({ it.exerciseId }, { it.weightKg })
            val updated = dao.getPlan(dayId).mapNotNull { p ->
                val w = weightsByEx[p.item.exerciseId]?.let { ProgressionCalculator.workingWeight(it, p.item.targetSets) }
                w?.let { p.item.copy(currentWeightKg = it) }
            }
            if (updated.isNotEmpty()) dao.updatePlanItems(updated)
        }
        id
    }

    suspend fun deleteSession(id: Long) {
        dao.getSession(id)?.let { dao.deleteSession(it) }
    }

    // ---- 菜單編輯 ----
    suspend fun updatePlanItem(item: PlanItem) = dao.updatePlanItem(item)
    suspend fun deletePlanItem(item: PlanItem) = dao.deletePlanItem(item)

    /** 加入動作到菜單；同一天已有此動作時不重複加入，回傳是否有加入。 */
    suspend fun addPlanItem(dayId: Long, exerciseId: Long): Boolean = db.withTransaction {
        if (dao.getPlan(dayId).any { it.item.exerciseId == exerciseId }) return@withTransaction false
        dao.insertPlanItem(
            PlanItem(dayId = dayId, exerciseId = exerciseId, sortOrder = dao.maxSortOrder(dayId) + 1, targetSets = 3, repMin = 8, repMax = 12, currentWeightKg = 0.0)
        )
        true
    }

    suspend fun move(dayId: Long, itemId: Long, delta: Int) {
        val list = dao.getPlan(dayId).map(PlanItemWithExercise::item).toMutableList()
        val i = list.indexOfFirst { it.id == itemId }
        val j = i + delta
        if (i < 0 || j !in list.indices) return
        list.add(j, list.removeAt(i))
        dao.updatePlanItems(list.mapIndexed { idx, p -> p.copy(sortOrder = idx) })
    }

    suspend fun createExercise(e: Exercise): Long = dao.insertExercise(e)
    suspend fun updateExercise(e: Exercise) = dao.updateExercise(e)
}
