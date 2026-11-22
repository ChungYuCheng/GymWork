package com.gymwork.app.ui.history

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymwork.app.data.db.Session
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.formatKg
import com.gymwork.app.ui.components.dayColor
import com.gymwork.app.ui.today.weekdayZh
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun HistoryScreen(repo: WorkoutRepository, onOpen: (Session) -> Unit) {
    val sessions by repo.sessions.collectAsStateWithLifecycle(emptyList())
    val days by repo.days.collectAsStateWithLifecycle(emptyList())
    val logs by repo.allSetLogs.collectAsStateWithLifecycle(emptyList())
    val logsBySession = remember(logs) { logs.groupBy { it.sessionId } }
    val dayMap = days.associateBy { it.id }
    val scope = rememberCoroutineScope()
    var toDelete by remember { mutableStateOf<Session?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text("訓練紀錄", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        if (sessions.isEmpty()) item { Text("還沒有紀錄", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(sessions, key = { it.id }) { s ->
            val day = dayMap[s.dayId]
            val sl = logsBySession[s.id].orEmpty()
            val date = LocalDate.ofEpochDay(s.dateEpochDay)
            val volume = sl.sumOf { it.weightKg * it.reps }
            Card(
                onClick = { onOpen(s) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(Modifier.padding(start = 0.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(6.dp).height(72.dp).background(day?.let { dayColor(it.colorHex) } ?: MaterialTheme.colorScheme.outline))
                    Column(Modifier.weight(1f).padding(12.dp)) {
                        Text("$date（${weekdayZh(date.dayOfWeek.value)}）", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(day?.let { "${it.name}｜${it.subtitle}" } ?: "（已刪除的訓練日）", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${sl.map { it.exerciseId }.distinct().size} 個動作 · ${sl.size} 組 · 總量 ${formatKg(volume)} kg" +
                                (if (s.note.isNotBlank()) "\n備註：${s.note}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    IconButton(onClick = { toDelete = s }) { Icon(Icons.Filled.Delete, "刪除", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("刪除這筆紀錄？") },
            text = { Text("${LocalDate.ofEpochDay(s.dateEpochDay)} 的紀錄將被永久刪除，無法復原。") },
            confirmButton = { TextButton(onClick = { scope.launch { repo.deleteSession(s.id) }; toDelete = null }) { Text("刪除") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("取消") } },
        )
    }
}
