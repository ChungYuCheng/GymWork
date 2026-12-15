package com.gymwork.app.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gymwork.app.data.db.Exercise
import com.gymwork.app.data.db.SeedData
import com.gymwork.app.data.repo.WorkoutRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** exerciseId = 0 → 新增動作（並可直接加入 addToDayId 的菜單） */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseEditScreen(repo: WorkoutRepository, exerciseId: Long, addToDayId: Long?, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    var loaded by rememberSaveable { mutableStateOf(exerciseId == 0L) }
    var original by androidx.compose.runtime.remember { mutableStateOf<Exercise?>(null) }
    var nameZh by rememberSaveable { mutableStateOf("") }
    var nameEn by rememberSaveable { mutableStateOf("") }
    var equipment by rememberSaveable { mutableStateOf("") }
    var muscles by rememberSaveable { mutableStateOf("") }
    var cues by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("") }
    var saving by androidx.compose.runtime.remember { mutableStateOf(false) }

    LaunchedEffect(exerciseId) {
        if (exerciseId != 0L) {
            val e = repo.exercise(exerciseId).first() ?: return@LaunchedEffect
            original = e
            if (!loaded) {
                nameZh = e.nameZh; nameEn = e.nameEn; equipment = e.equipment; muscles = e.primaryMuscles; cues = e.cuesText; group = e.muscleGroup
                loaded = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (exerciseId == 0L) "新增動作" else "編輯動作") },
                navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
                actions = {
                    TextButton(enabled = nameZh.isNotBlank() && !saving, onClick = {
                        saving = true
                        scope.launch {
                            if (exerciseId != 0L) {
                                // 旋轉後 original 可能尚未重新載入，直接從 DB 取，避免誤走新增分支
                                val o = original ?: repo.exercise(exerciseId).first()
                                if (o != null) {
                                    repo.updateExercise(o.copy(nameZh = nameZh.trim(), nameEn = nameEn.trim(), equipment = equipment.trim(), primaryMuscles = muscles.trim(), cuesText = cues.trim(), muscleGroup = group))
                                }
                            } else {
                                val id = repo.createExercise(Exercise(nameZh = nameZh.trim(), nameEn = nameEn.trim(), equipment = equipment.trim(), primaryMuscles = muscles.trim(), cuesText = cues.trim(), muscleGroup = group))
                                addToDayId?.let { repo.addPlanItem(it, id) }
                            }
                            onDone()
                        }
                    }) { Text("儲存") }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(nameZh, { nameZh = it }, label = { Text("中文名稱 *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(nameEn, { nameEn = it }, label = { Text("英文名稱") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(equipment, { equipment = it }, label = { Text("器材") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(muscles, { muscles = it }, label = { Text("主要肌群") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("部位分類", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SeedData.muscleGroups.forEach { g ->
                    FilterChip(selected = group == g, onClick = { group = if (group == g) "" else g }, label = { Text(g) })
                }
            }
            OutlinedTextField(
                cues, { cues = it },
                label = { Text("動作要點（每行一點）") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
            )
            if (addToDayId != null) Text("儲存後會自動加入目前菜單（預設 3 組 × 8–12 下，可在菜單頁調整）", style = MaterialTheme.typography.bodySmall)
        }
    }
}
