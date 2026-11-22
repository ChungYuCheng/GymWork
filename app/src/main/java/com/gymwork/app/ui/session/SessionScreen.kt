package com.gymwork.app.ui.session

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.Suggestion
import com.gymwork.app.ui.components.SuggestionBadge
import com.gymwork.app.ui.components.dayColor
import com.gymwork.app.ui.theme.Good
import com.gymwork.app.ui.today.summarizeSets
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    repo: WorkoutRepository,
    dayId: Long,
    sessionId: Long?,
    onBack: () -> Unit,
    onExercise: (Long) -> Unit,
) {
    val vm: SessionViewModel = viewModel(
        key = "session-$dayId-$sessionId",
        factory = viewModelFactory { initializer { SessionViewModel(repo, dayId, sessionId) } },
    )
    var showDate by remember { mutableStateOf(false) }
    var confirmSave by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(vm.day?.name ?: "", fontWeight = FontWeight.Bold)
                        Text(if (vm.isEditing) "編輯紀錄" else "訓練紀錄", style = MaterialTheme.typography.bodySmall)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
                actions = {
                    TextButton(onClick = { showDate = true }) {
                        Icon(Icons.Filled.CalendarMonth, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${vm.date.monthValue}/${vm.date.dayOfMonth}")
                    }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = { confirmSave = true },
                enabled = !vm.loading && !vm.saving,
                modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.width(6.dp))
                Text(if (vm.isEditing) "儲存修改" else "完成訓練並儲存")
            }
        },
    ) { pad ->
        LazyColumn(
            // pad 已含 bottomBar（含 imePadding）的高度，不能再加一次 imePadding，否則鍵盤開啟時列表高度會被扣成 0
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "提示：只會儲存有填「次數」的組。沒做的組留空或刪除即可。",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(vm.blocks, key = { b -> b.planItem?.let { "p${it.id}" } ?: "e${b.exercise.id}" }) { b ->
                BlockCard(vm, b, dayColor(vm.day?.colorHex ?: 0xFF4FC3F7), onExercise)
            }
            item {
                OutlinedTextField(
                    value = vm.note, onValueChange = { vm.note = it },
                    label = { Text("備註（狀態、感受…）") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = vm.date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { vm.date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    showDate = false
                }) { Text("確定") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("取消") } },
        ) { DatePicker(state) }
    }

    if (confirmSave) {
        val n = vm.loggedSetCount()
        AlertDialog(
            onDismissRequest = { confirmSave = false },
            title = { Text(if (vm.isEditing) "儲存修改？" else "完成訓練？") },
            text = {
                Text(
                    if (n == 0) "目前沒有任何填寫次數的組，確定要儲存空白紀錄？"
                    else "將儲存 $n 組（日期 ${vm.date}）。" + if (!vm.isEditing) "\n菜單的目前重量會更新為本次各動作完成目標組數的工作重量。" else "",
                )
            },
            confirmButton = { TextButton(onClick = { confirmSave = false; vm.save(onBack) }) { Text("儲存") } },
            dismissButton = { TextButton(onClick = { confirmSave = false }) { Text("取消") } },
        )
    }
}

@Composable
private fun BlockCard(vm: SessionViewModel, b: ExerciseBlock, color: androidx.compose.ui.graphics.Color, onExercise: (Long) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable { onExercise(b.exercise.id) }) {
                    Text(b.exercise.nameZh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
                    b.planItem?.let {
                        Text(
                            "目標 ${it.targetSets} 組 × ${it.repMin}–${it.repMax} 下" + (if (it.note.isNotBlank()) "（${it.note}）" else ""),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (b.lastSummary.isNotEmpty()) {
                        Text("上次：" + summarizeSets(b.lastSummary), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = { onExercise(b.exercise.id) }) { Icon(Icons.Filled.Info, "動作要點", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            if (b.suggestion is Suggestion.Increase) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    SuggestionBadge(b.suggestion)
                    TextButton(onClick = { vm.applySuggestion(b) }) { Text("套用") }
                }
            }
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                HeaderCell("組", 0.5f); HeaderCell("重量 kg", 1.3f); HeaderCell("次數", 1f); HeaderCell("RIR", 0.8f)
                Spacer(Modifier.width(80.dp))
            }
            b.rows.forEachIndexed { i, r ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${i + 1}", Modifier.weight(0.5f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                    NumField(r.weight, { r.weight = it }, Modifier.weight(1.3f), decimal = true)
                    NumField(r.reps, { r.reps = it }, Modifier.weight(1f), placeholder = b.planItem?.let { "${it.repMin}-${it.repMax}" } ?: "")
                    NumField(r.rir, { r.rir = it }, Modifier.weight(0.8f), placeholder = "-")
                    IconButton(onClick = { r.done = !r.done }, modifier = Modifier.size(36.dp)) {
                        if (r.done) Icon(Icons.Filled.CheckCircle, "已完成", tint = Good) else Icon(Icons.Outlined.Circle, "未完成", tint = MaterialTheme.colorScheme.outline)
                    }
                    IconButton(onClick = { vm.removeRow(b, r) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Close, "刪除這組", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            TextButton(onClick = { vm.addRow(b) }) {
                Icon(Icons.Filled.Add, null, Modifier.size(18.dp)); Text("加一組")
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.HeaderCell(text: String, w: Float) {
    Text(text, Modifier.weight(w), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun NumField(value: String, onChange: (String) -> Unit, modifier: Modifier, decimal: Boolean = false, placeholder: String = "") {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            // 部分語系的小數鍵盤會送出逗號，統一轉成小數點
            val v = if (decimal) raw.replace(',', '.') else raw
            if (v.isEmpty() || v.matches(Regex(if (decimal) "\\d{0,4}(\\.\\d{0,2})?" else "\\d{0,3}"))) onChange(v) },
        modifier = modifier,
        singleLine = true,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold),
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
    )
}
