package com.gymwork.app.ui.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymwork.app.data.db.Exercise
import com.gymwork.app.data.db.PlanItem
import com.gymwork.app.data.db.WorkoutDay
import com.gymwork.app.data.repo.SetInput
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.LoggedSet
import com.gymwork.app.domain.ProgressionCalculator
import com.gymwork.app.domain.Suggestion
import com.gymwork.app.domain.formatKg
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class SetRow(weight: String, reps: String, rir: String = "", done: Boolean = false) {
    var weight by mutableStateOf(weight)
    var reps by mutableStateOf(reps)
    var rir by mutableStateOf(rir)
    var done by mutableStateOf(done)
}

class ExerciseBlock(
    val exercise: Exercise,
    val planItem: PlanItem?,
    val suggestion: Suggestion,
    val lastSummary: List<Pair<Double, Int>>,
    rows: List<SetRow>,
) {
    val rows: SnapshotStateList<SetRow> = mutableStateListOf<SetRow>().apply { addAll(rows) }
}

class SessionViewModel(
    private val repo: WorkoutRepository,
    private val dayId: Long,
    private val sessionId: Long?,
) : ViewModel() {
    var day by mutableStateOf<WorkoutDay?>(null); private set
    var date by mutableStateOf(LocalDate.now())
    var note by mutableStateOf("")
    var loading by mutableStateOf(true); private set
    val blocks = mutableStateListOf<ExerciseBlock>()
    val isEditing get() = sessionId != null

    init {
        viewModelScope.launch {
            day = repo.getDay(dayId)
            val plan = repo.getPlan(dayId)
            if (sessionId == null) {
                plan.forEach { p ->
                    val last = repo.getLastSets(p.exercise.id)
                    val sug = ProgressionCalculator.suggest(
                        p.item.currentWeightKg, p.item.targetSets, p.item.repMax, p.item.weightIncrementKg,
                        last.map { LoggedSet(it.weightKg, it.reps) },
                    )
                    val w = formatKg(p.item.currentWeightKg)
                    val rows = (0 until p.item.targetSets).map { i ->
                        // 次數預填上次同組的次數（若有），方便快速修改
                        SetRow(weight = w, reps = last.getOrNull(i)?.reps?.toString() ?: "")
                    }
                    blocks += ExerciseBlock(p.exercise, p.item, sug, last.map { it.weightKg to it.reps }, rows)
                }
            } else {
                val s = repo.getSession(sessionId)
                if (s != null) {
                    date = LocalDate.ofEpochDay(s.dateEpochDay)
                    note = s.note
                }
                val logs = repo.getSetLogs(sessionId).groupBy { it.exerciseId }
                val planExIds = plan.map { it.exercise.id }
                plan.forEach { p ->
                    val rows = logs[p.exercise.id].orEmpty().map { SetRow(formatKg(it.weightKg), it.reps.toString(), it.rir?.toString() ?: "", done = true) }
                    blocks += ExerciseBlock(p.exercise, p.item, Suggestion.NoHistory, emptyList(), rows)
                }
                // 已從菜單移除但當時有做的動作
                val exMap = repo.exercises.first().associateBy { it.id }
                logs.keys.filter { it !in planExIds }.forEach { exId ->
                    val ex = exMap[exId] ?: return@forEach
                    val rows = logs.getValue(exId).map { SetRow(formatKg(it.weightKg), it.reps.toString(), it.rir?.toString() ?: "", done = true) }
                    blocks += ExerciseBlock(ex, null, Suggestion.NoHistory, emptyList(), rows)
                }
            }
            loading = false
        }
    }

    fun applySuggestion(b: ExerciseBlock) {
        val s = b.suggestion as? Suggestion.Increase ?: return
        b.rows.forEach { it.weight = formatKg(s.toKg) }
    }

    fun addRow(b: ExerciseBlock) {
        val last = b.rows.lastOrNull()
        b.rows += SetRow(last?.weight ?: b.planItem?.let { formatKg(it.currentWeightKg) } ?: "0", "")
    }

    fun removeRow(b: ExerciseBlock, row: SetRow) { b.rows.remove(row) }

    fun loggedSetCount(): Int = blocks.sumOf { b -> b.rows.count { (it.reps.toIntOrNull() ?: 0) > 0 } }

    fun save(onSaved: () -> Unit) {
        val inputs = blocks.flatMap { b ->
            b.rows.mapNotNull { r ->
                val reps = r.reps.toIntOrNull() ?: return@mapNotNull null
                if (reps <= 0) return@mapNotNull null
                SetInput(b.exercise.id, r.weight.toDoubleOrNull() ?: 0.0, reps, r.rir.toIntOrNull())
            }
        }
        viewModelScope.launch {
            repo.saveSession(sessionId, dayId, date, inputs, note, updateWeights = sessionId == null)
            onSaved()
        }
    }
}
