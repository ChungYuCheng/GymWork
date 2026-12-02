package com.gymwork.app.domain

import com.gymwork.app.data.db.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedSyncTest {
    private val v1Exercises = SeedData.exercises.filter { it.since == 1 }.map { it.key }.toSet()
    private val v1Combos = SeedData.combos.filter { it.since == 1 }.map { it.key }.toSet()

    @Test fun freshInstall_getsEverything() {
        val plan = SeedSync.plan(0, emptySet(), emptySet())
        assertEquals(SeedData.exercises.size, plan.exercises.size)
        assertEquals(SeedData.combos.size, plan.combos.size)
    }

    /** v1 使用者升級：舊內容已在資料庫（migration 補了 seedKey），只補新的，不重複 */
    @Test fun upgradeFromV1_addsOnlyNewContent() {
        val plan = SeedSync.plan(0, v1Exercises, v1Combos)
        assertTrue(plan.exercises.isNotEmpty() && plan.exercises.all { it.key !in v1Exercises })
        assertTrue(plan.combos.isNotEmpty() && plan.combos.all { it.key !in v1Combos })
    }

    /** 使用者刪掉內建組合後，下次啟動不能又冒出來 */
    @Test fun alreadySynced_deletedComboIsNotRestored() {
        val remaining = SeedData.combos.map { it.key }.toSet() - "push_b"
        val plan = SeedSync.plan(SeedData.VERSION, SeedData.exercises.map { it.key }.toSet(), remaining)
        assertTrue(plan.combos.isEmpty())
        assertTrue(plan.exercises.isEmpty())
    }
}
