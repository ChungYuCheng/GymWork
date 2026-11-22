package com.gymwork.app.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymwork.app.data.db.SetLogWithDate
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.formatKg
import com.gymwork.app.ui.components.ExerciseImage
import com.gymwork.app.ui.theme.Accent
import com.gymwork.app.ui.today.summarizeSets
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(repo: WorkoutRepository, exerciseId: Long, onBack: () -> Unit, onEdit: () -> Unit) {
    val ex by remember(exerciseId) { repo.exercise(exerciseId) }.collectAsStateWithLifecycle(null)
    val history by remember(exerciseId) { repo.exerciseHistory(exerciseId) }.collectAsStateWithLifecycle(emptyList())
    val bySession = remember(history) { history.groupBy { it.log.sessionId }.values.toList() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ex?.nameZh ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
                actions = { IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "編輯動作") } },
            )
        },
    ) { pad ->
        val e = ex ?: return@Scaffold
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { ExerciseImage(e.imageKey, e.nameZh, Modifier.fillMaxWidth().aspectRatio(16f / 10f)) }
            item {
                Text(e.nameEn, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                InfoRow("器材", e.equipment)
                InfoRow("主要肌群", e.primaryMuscles)
            }
            item {
                SectionCard("動作要點") {
                    e.cuesText.lines().filter { it.isNotBlank() }.forEachIndexed { i, line ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
                                Text("${i + 1}", color = Color.Black, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(line, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
            if (history.isNotEmpty()) {
                item {
                    val best = history.maxBy { it.log.weightKg }
                    SectionCard("進步趨勢（每次最高重量）") {
                        Text(
                            "最佳：${formatKg(best.log.weightKg)} kg × ${best.log.reps}（${LocalDate.ofEpochDay(best.dateEpochDay)}）",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        TrendChart(history)
                    }
                }
                item { Text("歷史紀錄", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(bySession) { sets ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text(LocalDate.ofEpochDay(sets.first().dateEpochDay).toString(), Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(summarizeSets(sets.map { it.log.weightKg to it.log.reps }))
                    }
                }
            } else {
                item { Text("尚無這個動作的訓練紀錄", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text(label, Modifier.width(80.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value)
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun TrendChart(history: List<SetLogWithDate>) {
    // 依日期取每次 session 的最高重量，舊 → 新
    val points = remember(history) {
        history.groupBy { it.log.sessionId }.values
            .map { s -> s.first().dateEpochDay to s.maxOf { it.log.weightKg } }
            .sortedBy { it.first }
    }
    if (points.size < 2) {
        Text("累積兩次以上紀錄後會顯示趨勢圖", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val minW = points.minOf { it.second }
    val maxW = points.maxOf { it.second }
    val gridColor = MaterialTheme.colorScheme.outline
    Column {
        Canvas(Modifier.fillMaxWidth().height(140.dp)) {
            val range = (maxW - minW).takeIf { it > 0 } ?: 1.0
            val stepX = size.width / (points.size - 1)
            fun y(w: Double) = (size.height - 8.dp.toPx()) - ((w - minW) / range).toFloat() * (size.height - 16.dp.toPx())
            for (g in 0..2) {
                val gy = size.height * g / 2f
                drawLine(gridColor.copy(alpha = 0.4f), Offset(0f, gy), Offset(size.width, gy), 1f)
            }
            val path = Path()
            points.forEachIndexed { i, (_, w) ->
                val p = Offset(i * stepX, y(w))
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            drawPath(path, Accent, style = Stroke(width = 3.dp.toPx()))
            points.forEachIndexed { i, (_, w) -> drawCircle(Accent, 4.dp.toPx(), Offset(i * stepX, y(w))) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(LocalDate.ofEpochDay(points.first().first).toString(), style = MaterialTheme.typography.labelSmall)
            Text("${formatKg(minW)}–${formatKg(maxW)} kg", style = MaterialTheme.typography.labelSmall)
            Text(LocalDate.ofEpochDay(points.last().first).toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
