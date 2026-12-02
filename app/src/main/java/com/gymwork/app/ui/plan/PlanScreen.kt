package com.gymwork.app.ui.plan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymwork.app.data.db.PlanItem
import com.gymwork.app.data.db.PlanItemWithExercise
import com.gymwork.app.data.db.SeedData
import com.gymwork.app.data.db.WorkoutDay
import com.gymwork.app.data.repo.WorkoutRepository
import com.gymwork.app.domain.formatKg
import com.gymwork.app.ui.components.dayColor
import kotlinx.coroutines.launch

@Composable
fun PlanScreen(repo: WorkoutRepository, onExercise: (Long) -> Unit, onNewExercise: (Long) -> Unit) {
    val days by repo.days.collectAsStateWithLifecycle(emptyList())
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(days) { if (days.none { it.id == selectedId }) selectedId = days.firstOrNull()?.id }
    val day = days.firstOrNull { it.id == selectedId }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<PlanItemWithExercise?>(null) }
    var deleting by remember { mutableStateOf<PlanItemWithExercise?>(null) }
    var picking by remember { mutableStateOf(false) }
    var comboDialog by remember { mutableStateOf<ComboDialogMode?>(null) }
    var deletingCombo by remember { mutableStateOf(false) }
    var deleteBlocked by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (day != null) ExtendedFloatingActionButton(
                onClick = { picking = true },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("新增動作") },
            )
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(top = pad.calculateTopPadding())) {
            Text("組合編輯", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days, key = { it.id }) { d ->
                    FilterChip(
                        selected = d.id == selectedId, onClick = { selectedId = d.id },
                        label = { Text(d.name) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = dayColor(d.colorHex), selectedLabelColor = Color.White),
                    )
                }
                item {
                    AssistChip(onClick = { comboDialog = ComboDialogMode.Create }, label = { Text("＋ 新組合") })
                }
            }
            if (day != null) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${day.category.ifBlank { "其他" }}｜${day.subtitle}",
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { comboDialog = ComboDialogMode.Edit(day) }) { Text("編輯") }
                    TextButton(onClick = { deletingCombo = true }) { Text("刪除") }
                }
                val plan by remember(day.id) { repo.plan(day.id) }.collectAsStateWithLifecycle(emptyList())
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        Text("點動作可修改組數／次數／重量；箭頭調整順序", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    itemsIndexed(plan, key = { _, p -> p.item.id }) { i, p ->
                        Card(
                            onClick = { editing = p },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${i + 1}. ${p.exercise.nameZh}", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${p.item.targetSets}×${p.item.repMin}–${p.item.repMax} · ${formatKg(p.item.currentWeightKg)}kg · 每次加 ${formatKg(p.item.weightIncrementKg)}kg" +
                                            (if (p.item.note.isNotBlank()) " · ${p.item.note}" else ""),
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onExercise(p.exercise.id) }, Modifier.size(36.dp)) { Icon(Icons.Filled.Info, "動作要點") }
                                IconButton(onClick = { scope.launch { repo.move(day.id, p.item.id, -1) } }, Modifier.size(36.dp), enabled = i > 0) { Icon(Icons.Filled.KeyboardArrowUp, "上移") }
                                IconButton(onClick = { scope.launch { repo.move(day.id, p.item.id, 1) } }, Modifier.size(36.dp), enabled = i < plan.lastIndex) { Icon(Icons.Filled.KeyboardArrowDown, "下移") }
                                IconButton(onClick = { deleting = p }, Modifier.size(36.dp)) { Icon(Icons.Filled.Delete, "移除") }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { p ->
        PlanItemDialog(p, onDismiss = { editing = null }, onSave = { scope.launch { repo.updatePlanItem(it) }; editing = null })
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("從菜單移除？") },
            text = { Text("將「${p.exercise.nameZh}」從 ${day?.name} 移除。過去的訓練紀錄會保留。") },
            confirmButton = { TextButton(onClick = { scope.launch { repo.deletePlanItem(p.item) }; deleting = null }) { Text("移除") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("取消") } },
        )
    }
    comboDialog?.let { mode ->
        ComboDialog(
            initial = (mode as? ComboDialogMode.Edit)?.day,
            onDismiss = { comboDialog = null },
            onSave = { name, subtitle, category ->
                val target = (mode as? ComboDialogMode.Edit)?.day
                scope.launch {
                    if (target != null) {
                        repo.updateCombo(target.copy(name = name, subtitle = subtitle, category = category))
                    } else {
                        selectedId = repo.createCombo(name, subtitle, category)
                    }
                }
                comboDialog = null
            },
        )
    }
    if (deletingCombo && day != null) {
        AlertDialog(
            onDismissRequest = { deletingCombo = false },
            title = { Text("刪除組合？") },
            text = { Text("將刪除「${day.name}」與其中的動作設定。動作本身會保留在動作庫。") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { if (!repo.deleteCombo(day)) deleteBlocked = true }
                    deletingCombo = false
                }) { Text("刪除") }
            },
            dismissButton = { TextButton(onClick = { deletingCombo = false }) { Text("取消") } },
        )
    }
    if (deleteBlocked) {
        AlertDialog(
            onDismissRequest = { deleteBlocked = false },
            title = { Text("無法刪除") },
            text = { Text("這套組合已有訓練紀錄，刪除會連同紀錄一起消失，所以不提供刪除。") },
            confirmButton = { TextButton(onClick = { deleteBlocked = false }) { Text("知道了") } },
        )
    }
    if (picking && day != null) {
        val all by repo.exercises.collectAsStateWithLifecycle(emptyList())
        val plan by remember(day.id) { repo.plan(day.id) }.collectAsStateWithLifecycle(emptyList())
        val inCombo = plan.map { it.exercise.id }.toSet()
        var group by rememberSaveable { mutableStateOf<String?>(null) }
        val groups = SeedData.muscleGroups + (if (all.any { it.muscleGroup.isBlank() }) listOf("") else emptyList())
        val shown = all.filter { group == null || it.muscleGroup == group }
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text("加入動作到 ${day.name}") },
            text = {
                LazyColumn(Modifier.heightIn(max = 480.dp)) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item { FilterChip(selected = group == null, onClick = { group = null }, label = { Text("全部") }) }
                            items(groups) { g ->
                                FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g.ifBlank { "未分類" }) })
                            }
                        }
                    }
                    item {
                        Text(
                            "＋ 建立新動作", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().clickable { picking = false; onNewExercise(day.id) }.padding(vertical = 12.dp),
                        )
                        HorizontalDivider()
                    }
                    items(shown, key = { it.id }) { e ->
                        val added = e.id in inCombo
                        Column(
                            Modifier.fillMaxWidth()
                                .clickable(enabled = !added) { scope.launch { repo.addPlanItem(day.id, e.id) }; picking = false }
                                .padding(vertical = 10.dp),
                        ) {
                            Text(
                                e.nameZh + if (added) "（已在組合中）" else "",
                                color = if (added) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified,
                            )
                            Text(e.nameEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picking = false }) { Text("關閉") } },
        )
    }
}

private sealed interface ComboDialogMode {
    data object Create : ComboDialogMode
    data class Edit(val day: WorkoutDay) : ComboDialogMode
}

@Composable
private fun ComboDialog(initial: WorkoutDay?, onDismiss: () -> Unit, onSave: (name: String, subtitle: String, category: String) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var category by remember { mutableStateOf(initial?.category?.takeIf { it.isNotBlank() } ?: SeedData.categories.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "新組合" else "編輯組合") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("名稱 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(subtitle, { subtitle = it }, label = { Text("說明（如：胸＋三頭）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("類型", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SeedData.categories) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onSave(name.trim(), subtitle.trim(), category) }) { Text("儲存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun PlanItemDialog(p: PlanItemWithExercise, onDismiss: () -> Unit, onSave: (PlanItem) -> Unit) {
    var sets by remember { mutableStateOf(p.item.targetSets.toString()) }
    var repMin by remember { mutableStateOf(p.item.repMin.toString()) }
    var repMax by remember { mutableStateOf(p.item.repMax.toString()) }
    var weight by remember { mutableStateOf(formatKg(p.item.currentWeightKg)) }
    var inc by remember { mutableStateOf(formatKg(p.item.weightIncrementKg)) }
    var note by remember { mutableStateOf(p.item.note) }
    val valid = sets.toIntOrNull()?.let { it > 0 } == true && repMin.toIntOrNull() != null && repMax.toIntOrNull() != null &&
        (repMin.toIntOrNull() ?: 0) <= (repMax.toIntOrNull() ?: 0) && weight.toDoubleOrNull() != null && inc.toDoubleOrNull() != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(p.exercise.nameZh) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Num("組數", sets, { sets = it }, Modifier.weight(1f))
                    Num("最少次數", repMin, { repMin = it }, Modifier.weight(1f))
                    Num("最多次數", repMax, { repMax = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Num("目前重量 kg", weight, { weight = it }, Modifier.weight(1f), decimal = true)
                    Num("加重幅度 kg", inc, { inc = it }, Modifier.weight(1f), decimal = true)
                }
                OutlinedTextField(note, { note = it }, label = { Text("備註（如：每側、空槓）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(
                    p.item.copy(
                        targetSets = sets.toInt(), repMin = repMin.toInt(), repMax = repMax.toInt(),
                        currentWeightKg = weight.toDouble(), weightIncrementKg = inc.toDouble(), note = note.trim(),
                    )
                )
            }) { Text("儲存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun Num(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier, decimal: Boolean = false) {
    OutlinedTextField(
        value, { raw ->
            val v = if (decimal) raw.replace(',', '.') else raw
            if (v.isEmpty() || v.matches(Regex(if (decimal) "\\d{0,4}(\\.\\d{0,2})?" else "\\d{0,3}"))) onChange(v) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true, modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
    )
}
