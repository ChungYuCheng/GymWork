package com.gymwork.app.domain

import com.gymwork.app.data.db.SeedData

/** 決定這次啟動要補進資料庫的內建動作與組合。 */
object SeedSync {
    data class Plan(val exercises: List<SeedData.ExSeed>, val combos: List<SeedData.ComboSeed>)

    /**
     * @param appliedVersion 上次同步完成時的 [SeedData.VERSION]；從未同步為 0
     * @param existingExerciseKeys / existingComboKeys 資料庫中已有的 seedKey
     *
     * 只補「比 appliedVersion 新」且資料庫中還沒有的項目：
     * 使用者刪掉的內建組合不會在下次啟動又冒出來，已有的也不會重複。
     */
    fun plan(
        appliedVersion: Int,
        existingExerciseKeys: Set<String>,
        existingComboKeys: Set<String>,
        exercises: List<SeedData.ExSeed> = SeedData.exercises,
        combos: List<SeedData.ComboSeed> = SeedData.combos,
    ) = Plan(
        exercises = exercises.filter { it.since > appliedVersion && it.key !in existingExerciseKeys },
        combos = combos.filter { it.since > appliedVersion && it.key !in existingComboKeys },
    )
}
