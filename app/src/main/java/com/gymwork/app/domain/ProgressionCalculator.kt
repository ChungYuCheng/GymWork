package com.gymwork.app.domain

data class LoggedSet(val weightKg: Double, val reps: Int)

sealed interface Suggestion {
    /** 尚無紀錄 */
    data object NoHistory : Suggestion
    /** 維持重量，繼續累積次數 */
    data class Keep(val weightKg: Double) : Suggestion
    /** 每組都達上限 → 建議加重 */
    data class Increase(val fromKg: Double, val toKg: Double) : Suggestion
}

/**
 * 雙重漸進：先把每組次數做到上限，所有組都達上限後再加重。
 */
object ProgressionCalculator {
    fun suggest(
        currentWeightKg: Double,
        targetSets: Int,
        repMax: Int,
        incrementKg: Double,
        lastSets: List<LoggedSet>,
    ): Suggestion {
        if (lastSets.isEmpty()) return Suggestion.NoHistory
        // 只看以「目前重量」（或更重）完成的工作組，降重組不計入
        val workSets = lastSets.filter { it.weightKg >= currentWeightKg - 1e-6 }
        val allHitTop = workSets.size >= targetSets && workSets.take(targetSets).all { it.reps >= repMax }
        return if (allHitTop && incrementKg > 0) {
            Suggestion.Increase(currentWeightKg, currentWeightKg + incrementKg)
        } else {
            Suggestion.Keep(currentWeightKg)
        }
    }
}

fun formatKg(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toInt().toString() else "%.2f".format(kg).trimEnd('0').trimEnd('.')
