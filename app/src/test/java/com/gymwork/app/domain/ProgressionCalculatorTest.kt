package com.gymwork.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressionCalculatorTest {
    private fun sets(w: Double, vararg reps: Int) = reps.map { LoggedSet(w, it) }

    @Test fun noHistory() {
        assertEquals(Suggestion.NoHistory, ProgressionCalculator.suggest(20.0, 3, 12, 2.5, emptyList()))
    }

    @Test fun allSetsAtTop_increase() {
        assertEquals(
            Suggestion.Increase(20.0, 22.5),
            ProgressionCalculator.suggest(20.0, 3, 12, 2.5, sets(20.0, 12, 12, 12)),
        )
    }

    @Test fun oneSetShort_keep() {
        assertEquals(
            Suggestion.Keep(5.0),
            ProgressionCalculator.suggest(5.0, 3, 12, 2.5, sets(5.0, 12, 12, 7)),
        )
    }

    @Test fun dropSetDoesNotCount() {
        // 10kg×12, 10kg×6, 7.5kg×6 → 只有 2 組工作組但第二組未達標
        val logged = sets(10.0, 12, 6) + sets(7.5, 6)
        assertEquals(Suggestion.Keep(10.0), ProgressionCalculator.suggest(10.0, 2, 12, 2.5, logged))
    }

    @Test fun tooFewSets_keep() {
        assertEquals(Suggestion.Keep(25.0), ProgressionCalculator.suggest(25.0, 3, 12, 2.5, sets(25.0, 12, 12)))
    }

    @Test fun exceedingRepsAlsoCounts() {
        assertEquals(
            Suggestion.Increase(10.0, 11.25),
            ProgressionCalculator.suggest(10.0, 2, 12, 1.25, sets(10.0, 13, 12)),
        )
    }

    @Test fun formatKg_trimsZeros() {
        assertEquals("20", formatKg(20.0))
        assertEquals("7.5", formatKg(7.5))
        assertEquals("11.25", formatKg(11.25))
    }

    @Test fun formatKg_ignoresDefaultLocale() {
        val prev = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY)
            assertEquals("22.5", formatKg(22.5))
            assertEquals("11.25", formatKg(11.25))
        } finally {
            java.util.Locale.setDefault(prev)
        }
    }

    @Test fun parseKg_acceptsCommaAndDot() {
        assertEquals(22.5, parseKg("22,5")!!, 1e-9)
        assertEquals(22.5, parseKg("22.5")!!, 1e-9)
        assertEquals(null, parseKg(""))
    }

    @Test fun workingWeight_singleHeavySetDoesNotRaise() {
        assertEquals(50.0, ProgressionCalculator.workingWeight(listOf(50.0, 50.0, 55.0), 3)!!, 1e-9)
    }

    @Test fun workingWeight_allSameWeight() {
        assertEquals(20.0, ProgressionCalculator.workingWeight(listOf(20.0, 20.0, 20.0), 3)!!, 1e-9)
    }

    @Test fun workingWeight_fewerSetsThanTarget_usesLightest() {
        assertEquals(40.0, ProgressionCalculator.workingWeight(listOf(45.0, 40.0), 3)!!, 1e-9)
    }

    @Test fun workingWeight_extraSetsAboveTarget() {
        // 4 組 60、2 組 50，目標 3 組 → 60
        assertEquals(60.0, ProgressionCalculator.workingWeight(listOf(60.0, 60.0, 60.0, 60.0, 50.0, 50.0), 3)!!, 1e-9)
    }

    @Test fun workingWeight_empty() {
        assertEquals(null, ProgressionCalculator.workingWeight(emptyList(), 3))
    }
}
