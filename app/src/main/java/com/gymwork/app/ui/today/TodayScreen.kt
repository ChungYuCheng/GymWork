package com.gymwork.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymwork.app.data.db.PlanItem
import com.gymwork.app.data.db.PlanItemWithExercise
import com.gymwork.app.data.db.SeedData
import com.gymwork.app.data.db.WorkoutDay
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.LoggedSet
import com.gymwork.app.domain.ComboRecommender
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

/** 首頁：依類型列出所有菜單組合，自由挑選；頂部推薦最久沒練的組合。 */
@Composable
fun TodayScreen(repo: WorkoutRepository, onOpenCombo: (Long) -> Unit) {
    val days by repo.days.collectAsStateWithLifecycle(emptyList())
    val sessions by repo.sessions.collectAsStateWithLifecycle(emptyList())
    val planItems by repo.allPlanItems.collectAsStateWithLifecycle(emptyList())

    val lastTrained = sessions.groupBy { it.dayId }.mapValues { (_, list) -> list.maxOf { it.dateEpochDay } }
    val itemsByDay = planItems.groupBy { it.dayId }
    val recommended = ComboRecommender.recommend(days.filter { itemsByDay[it.id].orEmpty().isNotEmpty() }, lastTrained)
    val latest = sessions.firstOrNull()
    val latestDay = days.firstOrNull { it.id == latest?.dayId }
    val categories = (SeedData.categories + days.map { it.category }).distinct()

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("今天想練哪一套？", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                if (latest != null && latestDay != null) "上次練：${latestDay.name}（${LocalDate.ofEpochDay(latest.dateEpochDay)}）" else "尚未開始訓練",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (recommended.isNotEmpty()) {
            item { SectionTitle("推薦（最久沒練）") }
            items(recommended, key = { "rec_${it.id}" }) { d ->
                ComboCard(d, itemsByDay[d.id].orEmpty(), lastTrained[d.id], highlighted = true) { onOpenCombo(d.id) }
            }
        }
        categories.forEach { cat ->
            val inCat = days.filter { it.category == cat }
            if (inCat.isNotEmpty()) {
                item(key = "cat_$cat") { SectionTitle(cat.ifBlank { "其他" }) }
                items(inCat, key = { it.id }) { d ->
                    ComboCard(d, itemsByDay[d.id].orEmpty(), lastTrained[d.id], highlighted = false) { onOpenCombo(d.id) }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun ComboCard(day: WorkoutDay, items: List<PlanItem>, lastEpochDay: Long?, highlighted: Boolean, onClick: () -> Unit) {
    val color = dayColor(day.colorHex)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 6.dp, height = 44.dp).clip(RoundedCornerShape(3.dp)).background(color))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${day.name}｜${day.subtitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${items.size} 個動作 · ${items.sumOf { it.targetSets }} 組 · " +
                        (lastEpochDay?.let { "上次 ${LocalDate.ofEpochDay(it)}" } ?: "尚未練過"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** 單一組合的內容與「開始訓練」。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboScreen(repo: WorkoutRepository, dayId: Long, onBack: () -> Unit, onStart: (Long) -> Unit, onExercise: (Long) -> Unit) {
    val days by repo.days.collectAsStateWithLifecycle(emptyList())
    val day = days.firstOrNull { it.id == dayId }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(day?.name ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
            )
        },
        floatingActionButton = {
            if (day != null) ExtendedFloatingActionButton(
                onClick = { onStart(day.id) },
                icon = { Icon(Icons.Filled.PlayArrow, null) },
                text = { Text("開始訓練") },
                containerColor = dayColor(day.colorHex),
                contentColor = Color.White,
            )
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            if (day != null) DayPlan(repo, day, onExercise)
        }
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
