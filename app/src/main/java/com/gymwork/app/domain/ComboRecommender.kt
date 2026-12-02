package com.gymwork.app.domain

import com.gymwork.app.data.db.WorkoutDay

/** 首頁「推薦」：建議最久沒練到的類型中，最久沒練的那套組合。只是建議，不強制順序。 */
object ComboRecommender {
    /**
     * @param combos 可推薦的組合（呼叫端應排除沒有動作的組合）
     * @param lastTrained 組合 id → 最近一次訓練的 epochDay；沒有紀錄的組合不在 map 中
     * @param count 最多推薦幾套，每個類型最多一套
     */
    fun recommend(combos: List<WorkoutDay>, lastTrained: Map<Long, Long>, count: Int = 2): List<WorkoutDay> {
        fun last(d: WorkoutDay) = lastTrained[d.id] ?: Long.MIN_VALUE
        return combos.groupBy { it.category }.values
            .map { group ->
                val categoryLast = group.maxOf(::last)
                val pick = group.minWith(compareBy<WorkoutDay>(::last).thenBy { it.sortOrder })
                categoryLast to pick
            }
            .sortedWith(compareBy<Pair<Long, WorkoutDay>> { it.first }.thenBy { it.second.sortOrder })
            .take(count)
            .map { it.second }
    }
}
