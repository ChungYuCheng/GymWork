package com.gymwork.app.domain

import com.gymwork.app.data.db.WorkoutDay
import org.junit.Assert.assertEquals
import org.junit.Test

class ComboRecommenderTest {
    private fun combo(id: Long, category: String) =
        WorkoutDay(id = id, name = "C$id", subtitle = "", colorHex = 0, sortOrder = id.toInt(), category = category)

    private val pushA = combo(1, "推")
    private val pushB = combo(2, "推")
    private val pullA = combo(3, "拉")
    private val legsA = combo(4, "腿臀")
    private val all = listOf(pushA, pushB, pullA, legsA)

    @Test fun noHistory_followsListOrder_oneCategoryEach() =
        assertEquals(listOf(pushA, pullA), ComboRecommender.recommend(all, emptyMap()))

    /** 剛練過推，就不該再推薦推；最久沒練的類型排在最前面 */
    @Test fun recentlyTrainedCategory_isSkipped() =
        assertEquals(listOf(legsA, pullA), ComboRecommender.recommend(all, mapOf(1L to 30L, 3L to 20L, 4L to 10L)))

    /** 同類型中挑沒練過的那套，讓組合輪流變化而不是一直練同一套 */
    @Test fun withinCategory_picksLeastRecentCombo() =
        assertEquals(pushB, ComboRecommender.recommend(all, mapOf(1L to 5L, 3L to 20L, 4L to 30L), count = 1).single())

    /** 類型的「最近訓練」看該類型任一套，練過推 B 也算練過推 */
    @Test fun categoryRecency_usesAnyComboInCategory() =
        assertEquals(listOf(pullA), ComboRecommender.recommend(all, mapOf(2L to 30L, 4L to 30L), count = 1))

    @Test fun empty_returnsEmpty() = assertEquals(emptyList<WorkoutDay>(), ComboRecommender.recommend(emptyList(), emptyMap()))
}
