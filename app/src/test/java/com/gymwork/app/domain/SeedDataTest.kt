package com.gymwork.app.domain

import com.gymwork.app.data.db.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 內建內容寫錯 key 會讓啟動時的同步在使用者手機上失敗，所以在這裡先擋下來。 */
class SeedDataTest {
    private val exKeys = SeedData.exercises.map { it.key }

    @Test fun keysAreUnique() {
        assertEquals(exKeys.size, exKeys.toSet().size)
        assertEquals(SeedData.combos.size, SeedData.combos.map { it.key }.toSet().size)
    }

    @Test fun comboItemsReferenceExistingExercises_withoutDuplicates() = SeedData.combos.forEach { c ->
        c.items.forEach { assertTrue("${c.key} → ${it.exKey}", it.exKey in exKeys) }
        assertEquals(c.key, c.items.size, c.items.map { it.exKey }.toSet().size)
        assertTrue(c.key, c.items.all { it.repMin <= it.repMax && it.sets > 0 })
    }

    /** 新組合不能用到比它更新的動作，否則舊版升級時動作還沒寫入 */
    @Test fun combosOnlyUseExercisesFromSameOrOlderVersion() {
        val since = SeedData.exercises.associate { it.key to it.since }
        SeedData.combos.forEach { c -> c.items.forEach { assertTrue("${c.key} → ${it.exKey}", since.getValue(it.exKey) <= c.since) } }
    }

    @Test fun groupsAndCategoriesAreKnown() {
        SeedData.exercises.forEach { assertTrue(it.key, it.group in SeedData.muscleGroups) }
        SeedData.combos.forEach { assertTrue(it.key, it.category in SeedData.categories) }
        assertEquals(SeedData.categories.toSet(), SeedData.categoryColors.keys)
    }

    @Test fun versionCoversAllContent() {
        assertTrue((SeedData.exercises.map { it.since } + SeedData.combos.map { it.since }).all { it in 1..SeedData.VERSION })
    }

    /** migration 依舊名稱對應的組合必須是 v1 就有的內容 */
    @Test fun legacyDayNamesMapToV1Combos() {
        val v1 = SeedData.combos.filter { it.since == 1 }.map { it.key }.toSet()
        assertEquals(v1, SeedData.legacyDayNames.map { it.second }.toSet())
    }

    /** 範例紀錄引用的組合與動作都要存在 */
    @Test fun sampleLogsReferenceExistingContent() = SeedData.logs.forEach { log ->
        assertTrue(log.comboKey, SeedData.combos.any { it.key == log.comboKey })
        log.sets.forEach { assertTrue(it.first, it.first in exKeys) }
    }

    /** 每個內建動作都要有示意圖 drawable（ex_<key>），新增動作時別忘了補圖 */
    @Test fun everyExerciseHasIllustration() {
        val dir = java.io.File("src/main/res/drawable-nodpi")
        val names = dir.listFiles().orEmpty().map { it.nameWithoutExtension }.toSet()
        val missing = exKeys.filter { "ex_$it" !in names }
        assertTrue("缺少示意圖：$missing", missing.isEmpty())
    }
}
