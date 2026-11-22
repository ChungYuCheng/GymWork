package com.gymwork.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymwork.app.data.db.PlanItemWithExercise
import com.gymwork.app.data.db.WorkoutDay
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.LoggedSet
import com.gymwork.app.domain.ProgressionCalculator
import com.gymwork.app.domain.formatKg
import com.gymwork.app.ui.components.ExerciseImage
import com.gymwork.app.ui.components.SuggestionBadge
import com.gymwork.app.ui.components.dayColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val zhTw = Locale.TRADITIONAL_CHINESE

@Composable
fun TodayScreen(repo: WorkoutRepository, onStart: (Long) -> Unit, onExercise: (Long) -> Unit) {
    val days by repo.days.collectAsStateWithLifecycle(emptyList())
    var today by remember { mutableStateOf(LocalDate.now()) }
    // 跨過午夜後回到 App 時重新取得今天日期
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }
    val todayDay = days.firstOrNull { it.weekday == today.dayOfWeek.value }
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(days) {
        if (selectedId == null && days.isNotEmpty()) {
            selectedId = (todayDay ?: nextTrainingDay(days, today.dayOfWeek))?.id
        }
    }
    val selected = days.firstOrNull { it.id == selectedId }

    Scaffold(
        floatingActionButton = {
            if (selected != null) ExtendedFloatingActionButton(
                onClick = { onStart(selected.id) },
                icon = { Icon(Icons.Filled.PlayArrow, null) },
                text = { Text("開始訓練／輸入紀錄") },
                containerColor = dayColor(selected.colorHex),
                contentColor = Color.White,
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(top = pad.calculateTopPadding())) {
            Header(today, todayDay)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(days, key = { it.id }) { d ->
                    val c = dayColor(d.colorHex)
                    FilterChip(
                        selected = d.id == selectedId,
                        onClick = { selectedId = d.id },
                        label = { Text("${d.name}${d.weekday?.let { " · 週" + weekdayZh(it) } ?: ""}") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = c, selectedLabelColor = Color.White),
                    )
                }
            }
            if (selected != null) DayPlan(repo, selected, onExercise)
        }
    }
}

@Composable
private fun Header(today: LocalDate, todayDay: WorkoutDay?) {
    Column(Modifier.padding(16.dp)) {
        Text(
            "${today.monthValue}月${today.dayOfMonth}日 星期${weekdayZh(today.dayOfWeek.value)}",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            if (todayDay != null) "今天：${todayDay.name}｜${todayDay.subtitle}" else "今天是休息日 😌",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
        )
        if (todayDay == null) Text("可以選擇下方任一天查看或補登紀錄", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DayPlan(repo: WorkoutRepository, day: WorkoutDay, onExercise: (Long) -> Unit) {
    val plan by remember(day.id) { repo.plan(day.id) }.collectAsStateWithLifecycle(emptyList())
    val lastSession by remember(day.id) { repo.lastSessionForDay(day.id) }.collectAsStateWithLifecycle(null)
    val totalSets = plan.sumOf { it.item.targetSets }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(dayColor(day.colorHex)))
                Spacer(Modifier.width(8.dp))
                Text("${day.subtitle} · ${plan.size} 個動作 · $totalSets 組", style = MaterialTheme.typography.titleSmall)
            }
            Text(
                lastSession?.let { "上次訓練：" + LocalDate.ofEpochDay(it.dateEpochDay) } ?: "尚無訓練紀錄",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 18.dp, top = 2.dp),
            )
        }
        itemsIndexed(plan, key = { _, p -> p.item.id }) { i, p ->
            PlanCard(repo, i + 1, p, dayColor(day.colorHex), onExercise)
        }
    }
}

@Composable
private fun PlanCard(repo: WorkoutRepository, index: Int, p: PlanItemWithExercise, color: Color, onExercise: (Long) -> Unit) {
    val lastSets by remember(p.exercise.id) { repo.lastSetsForExercise(p.exercise.id) }.collectAsStateWithLifecycle(emptyList())
    val suggestion = ProgressionCalculator.suggest(
        p.item.currentWeightKg, p.item.targetSets, p.item.repMax, p.item.weightIncrementKg,
        lastSets.map { LoggedSet(it.weightKg, it.reps) },
    )
    Card(
        onClick = { onExercise(p.exercise.id) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                Text("$index", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            ExerciseImage(p.exercise.imageKey, p.exercise.nameZh, Modifier.size(52.dp), compact = true)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.exercise.nameZh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(p.exercise.nameEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${p.item.targetSets} 組 × ${p.item.repMin}–${p.item.repMax} 下 ｜ ${formatKg(p.item.currentWeightKg)} kg" +
                        (if (p.item.note.isNotBlank()) "（${p.item.note}）" else ""),
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                )
                if (lastSets.isNotEmpty()) {
                    Text(
                        "上次：" + summarizeSets(lastSets.map { it.weightKg to it.reps }),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SuggestionBadge(suggestion, Modifier.padding(top = 4.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "動作要點", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 20kg×12/12/12, 7.5kg×6 */
fun summarizeSets(sets: List<Pair<Double, Int>>): String {
    val groups = mutableListOf<Pair<Double, MutableList<Int>>>()
    sets.forEach { (w, r) ->
        if (groups.isNotEmpty() && groups.last().first == w) groups.last().second.add(r) else groups.add(w to mutableListOf(r))
    }
    return groups.joinToString("，") { (w, reps) -> "${formatKg(w)}kg×${reps.joinToString("/")}" }
}

fun weekdayZh(v: Int): String = DayOfWeek.of(v).getDisplayName(TextStyle.NARROW, zhTw)

private fun nextTrainingDay(days: List<WorkoutDay>, from: DayOfWeek): WorkoutDay? {
    for (offset in 1..7) {
        val wd = from.plus(offset.toLong()).value
        days.firstOrNull { it.weekday == wd }?.let { return it }
    }
    return days.firstOrNull()
}
