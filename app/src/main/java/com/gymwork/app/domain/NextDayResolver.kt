package com.gymwork.app.domain

import com.gymwork.app.data.db.WorkoutDay

/** 依課表順序循環，決定下一個要訓練的日子。 */
object NextDayResolver {
    /**
     * @param days 依 sortOrder 排序的訓練日
     * @param lastDayId 最近一次完成的訓練日 id；無紀錄或已不存在時回到第一天
     */
    fun next(days: List<WorkoutDay>, lastDayId: Long?): WorkoutDay? {
        if (days.isEmpty()) return null
        val i = days.indexOfFirst { it.id == lastDayId }
        return if (i < 0) days.first() else days[(i + 1) % days.size]
    }
}
