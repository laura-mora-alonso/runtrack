package es.lauramora.runtrack

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class Run(val id: String, val date: LocalDate, val km: Double, val minutes: Double)
data class Summary(val count: Int, val km: Double, val minutes: Double, val pace: String)

object Training {
    val raceDate: LocalDate = LocalDate.of(2027, 4, 4)
    fun valid(km: Double, minutes: Double) = km.isFinite() && minutes.isFinite() &&
        km > 0 && km <= 100 && minutes > 0 && minutes <= 1440
    fun pace(minutes: Double, km: Double): String {
        if (km <= 0) return "—"
        val seconds = (minutes * 60 / km).roundToInt()
        return "${seconds / 60}:" + (seconds % 60).toString().padStart(2, '0')
    }
    fun summary(runs: List<Run>): Summary {
        val km = runs.sumOf { it.km }
        val minutes = runs.sumOf { it.minutes }
        return Summary(runs.size, km, minutes, pace(minutes, km))
    }
    fun daysUntil(today: LocalDate, date: LocalDate = raceDate): Long =
        ChronoUnit.DAYS.between(today, date).coerceAtLeast(0)
}
