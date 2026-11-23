package com.gymwork.app.domain

import com.gymwork.app.data.db.WorkoutDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextDayResolverTest {
    private val days = (1L..4L).map { WorkoutDay(id = it, name = "Day $it", subtitle = "", colorHex = 0, sortOrder = it.toInt()) }

    @Test fun noHistory_returnsFirst() = assertEquals(1L, NextDayResolver.next(days, null)?.id)
    @Test fun middle_returnsFollowing() = assertEquals(3L, NextDayResolver.next(days, 2L)?.id)
    @Test fun last_wrapsToFirst() = assertEquals(1L, NextDayResolver.next(days, 4L)?.id)
    @Test fun unknownDay_returnsFirst() = assertEquals(1L, NextDayResolver.next(days, 99L)?.id)
    @Test fun single_returnsSame() = assertEquals(1L, NextDayResolver.next(days.take(1), 1L)?.id)
    @Test fun empty_returnsNull() = assertNull(NextDayResolver.next(emptyList(), null))
}
