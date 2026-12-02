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
import com.gymwork.app.domain.SeedSync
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

    /**
     * 補上內建動作與組合（見 [SeedSync]），回傳同步後的版本，由呼叫端保存。
     * 首次安裝（資料庫為空）時另外寫入範例紀錄。
     */
    suspend fun syncSeedData(appliedVersion: Int): Int = db.withTransaction {
        val existingEx = dao.getExercises()
        val existingDays = dao.getDays()
        val fresh = existingEx.isEmpty() && existingDays.isEmpty()
        val plan = SeedSync.plan(
            appliedVersion,
            existingEx.mapNotNull { it.seedKey }.toSet(),
            existingDays.mapNotNull { it.seedKey }.toSet(),
        )
        val exIds = existingEx.filter { it.seedKey != null }.associate { it.seedKey!! to it.id }.toMutableMap()

        // 從 v1 升級時，舊的內建動作補上部位分類（只填空白，不覆蓋使用者改過的）
        val groups = SeedData.exercises.associate { it.key to it.group }
        if (appliedVersion < 2) existingEx.forEach { e ->
            val g = e.seedKey?.let { groups[it] } ?: return@forEach
            if (e.muscleGroup.isBlank()) dao.updateExercise(e.copy(muscleGroup = g))
        }

        plan.exercises.forEach { e ->
            exIds[e.key] = dao.insertExercise(
                Exercise(
                    nameZh = e.nameZh, nameEn = e.nameEn, equipment = e.equipment,
                    primaryMuscles = e.muscles, cuesText = e.cues.joinToString("\n"),
                    imageKey = "ex_${e.key}", muscleGroup = e.group, seedKey = e.key,
                )
            )
        }

        // 新組合中已在其他組合練過的動作，沿用目前重量，不從 0 開始
        val knownWeights = dao.getPlanItemsForExercises(exIds.values.toList())
            .groupBy { it.exerciseId }.mapValues { (_, items) -> items.maxOf { it.currentWeightKg } }
        var order = dao.maxDaySortOrder()
        val comboIds = existingDays.filter { it.seedKey != null }.associate { it.seedKey!! to it.id }.toMutableMap()
        plan.combos.forEach { c ->
            val dayId = dao.insertDay(
                WorkoutDay(name = c.name, subtitle = c.subtitle, colorHex = c.color, sortOrder = ++order, category = c.category, seedKey = c.key)
            )
            comboIds[c.key] = dayId
            c.items.mapNotNull { seed -> exIds[seed.exKey]?.let { seed to it } }.forEachIndexed { j, (seed, exId) ->
                dao.insertPlanItem(
                    PlanItem(
                        dayId = dayId, exerciseId = exId, sortOrder = j,
                        targetSets = seed.sets, repMin = seed.repMin, repMax = seed.repMax,
                        currentWeightKg = knownWeights[exId] ?: seed.weight, weightIncrementKg = seed.increment, note = seed.note,
                    )
                )
            }
        }

        if (fresh) SeedData.logs.forEach { log ->
            val dayId = comboIds[log.comboKey] ?: return@forEach
            val start = log.date.atTime(19, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val sid = dao.insertSession(Session(dayId = dayId, dateEpochDay = log.date.toEpochDay(), startedAt = start, finishedAt = start + 60 * 60_000))
            val counters = mutableMapOf<String, Int>()
            dao.insertSetLogs(log.sets.map { (key, w, rr) ->
                val idx = counters.merge(key, 1, Int::plus)!!
                SetLog(sessionId = sid, exerciseId = exIds.getValue(key), setIndex = idx, weightKg = w, reps = rr.first, rir = rr.second)
            })
        }
        SeedData.VERSION
    }

    /**
     * 儲存（或覆寫）一次訓練。sessionId 為 null 時新增。
     * updateWeights = true 時，把所有組合中這些動作的目前重量更新為工作重量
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
            // 同一動作可能出現在多個組合，全部同步成這次的工作重量
            val updated = dao.getPlanItemsForExercises(weightsByEx.keys.toList()).map { item ->
                item.copy(currentWeightKg = ProgressionCalculator.workingWeight(weightsByEx.getValue(item.exerciseId), item.targetSets)!!)
            }
            if (updated.isNotEmpty()) dao.updatePlanItems(updated)
        }
        id
    }

    suspend fun deleteSession(id: Long) {
        dao.getSession(id)?.let { dao.deleteSession(it) }
    }

    // ---- 組合管理 ----
    val allPlanItems = dao.observeAllPlanItems()

    suspend fun createCombo(name: String, subtitle: String, category: String): Long = db.withTransaction {
        dao.insertDay(
            WorkoutDay(
                name = name, subtitle = subtitle, category = category,
                colorHex = SeedData.categoryColors[category] ?: 0xFF4FC3F7, sortOrder = dao.maxDaySortOrder() + 1,
            )
        )
    }

    suspend fun updateCombo(day: WorkoutDay) = dao.updateDay(day)

    /** 有訓練紀錄的組合不刪（session 會被 CASCADE 一起刪掉），回傳是否已刪除。 */
    suspend fun deleteCombo(day: WorkoutDay): Boolean = db.withTransaction {
        if (dao.countSessionsForDay(day.id) > 0) return@withTransaction false
        dao.deleteDay(day)
        true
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
