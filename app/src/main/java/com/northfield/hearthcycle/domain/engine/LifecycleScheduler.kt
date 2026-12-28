package com.northfield.hearthcycle.domain.engine

import com.northfield.hearthcycle.domain.model.CapExForecastItem
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.SystemHealthBand
import java.time.LocalDate
import kotlin.math.roundToInt

object LifecycleScheduler {
    fun seasonForMonth(monthValue: Int): Season =
        when (monthValue) {
            3, 4, 5 -> Season.SPRING
            6, 7, 8 -> Season.SUMMER
            9, 10, 11 -> Season.AUTUMN
            else -> Season.WINTER
        }

    fun remainingUsefulLifePercent(
        installYear: Int,
        expectedLifespanYears: Int,
        currentYear: Int = LocalDate.now().year,
    ): Int {
        if (expectedLifespanYears <= 0) return 0
        val ageYears = (currentYear - installYear).coerceAtLeast(0)
        val remaining = (expectedLifespanYears - ageYears).coerceAtLeast(0)
        return ((remaining.toDouble() / expectedLifespanYears.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun healthBand(rulPercent: Int): SystemHealthBand =
        when {
            rulPercent >= 45 -> SystemHealthBand.HEALTHY
            rulPercent >= 20 -> SystemHealthBand.WATCH
            else -> SystemHealthBand.URGENT
        }

    fun estimatedReplacementYear(
        installYear: Int,
        expectedLifespanYears: Int,
    ): Int = installYear + expectedLifespanYears.coerceAtLeast(1)

    fun daysUntilDue(
        nextDueEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): Long = nextDueEpochDay - todayEpochDay

    fun completeTaskAndAdvance(
        task: MaintenanceTask,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): MaintenanceTask {
        val safeMonths = task.intervalMonths.coerceIn(1, 120)
        val nextDate = LocalDate.ofEpochDay(todayEpochDay).plusMonths(safeMonths.toLong())
        return task.copy(
            lastCompletedEpochDay = todayEpochDay,
            nextDueEpochDay = nextDate.toEpochDay(),
            completedCount = task.completedCount + 1,
        )
    }

    fun snoozeTaskByDays(
        task: MaintenanceTask,
        days: Int = 7,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): MaintenanceTask {
        val baseline = maxOf(task.nextDueEpochDay, todayEpochDay)
        return task.copy(nextDueEpochDay = baseline + days.coerceAtLeast(1))
    }

    fun seasonCompletionPercent(
        tasks: List<MaintenanceTask>,
        season: Season,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): Int {
        val seasonal = tasks.filter { it.season == season }
        if (seasonal.isEmpty()) return 100
        val notDueCount = seasonal.count { it.nextDueEpochDay > todayEpochDay + 14L }
        return ((notDueCount.toDouble() / seasonal.size.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun nextUpcomingTasks(
        tasks: List<MaintenanceTask>,
        limit: Int = 3,
    ): List<MaintenanceTask> =
        tasks.sortedWith(
            compareBy<MaintenanceTask> { it.nextDueEpochDay }.thenBy { it.title },
        ).take(limit.coerceAtLeast(0))

    fun buildCapExTimeline(
        systems: List<HomeSystem>,
        currentYear: Int = LocalDate.now().year,
        horizonYears: Int = 10,
    ): List<CapExForecastItem> {
        val maxYear = currentYear + horizonYears.coerceAtLeast(1)
        return systems.map { sys ->
            val replaceYear = estimatedReplacementYear(sys.installYear, sys.expectedLifespanYears)
            val rul = remainingUsefulLifePercent(sys.installYear, sys.expectedLifespanYears, currentYear)
            CapExForecastItem(
                systemId = sys.id,
                systemName = sys.name,
                propertyId = sys.propertyId,
                replacementYear = replaceYear,
                yearsRemaining = (replaceYear - currentYear).coerceAtLeast(0),
                estimatedCostUsd = sys.replacementCostUsd.coerceAtLeast(0),
                rulPercent = rul,
            )
        }.filter { it.replacementYear <= maxYear }
            .sortedWith(compareBy<CapExForecastItem> { it.replacementYear }.thenByDescending { it.estimatedCostUsd })
    }
}
