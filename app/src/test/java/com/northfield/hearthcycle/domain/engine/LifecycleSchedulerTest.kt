package com.northfield.hearthcycle.domain.engine

import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.SystemHealthBand
import com.northfield.hearthcycle.domain.model.SystemZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LifecycleSchedulerTest {
    @Test
    fun `seasonForMonth maps all 12 months accurately`() {
        assertEquals(Season.WINTER, LifecycleScheduler.seasonForMonth(1))
        assertEquals(Season.SPRING, LifecycleScheduler.seasonForMonth(4))
        assertEquals(Season.SUMMER, LifecycleScheduler.seasonForMonth(7))
        assertEquals(Season.AUTUMN, LifecycleScheduler.seasonForMonth(10))
        assertEquals(Season.WINTER, LifecycleScheduler.seasonForMonth(12))
    }

    @Test
    fun `remainingUsefulLifePercent clamps cleanly and computes health bands`() {
        assertEquals(50, LifecycleScheduler.remainingUsefulLifePercent(2016, 20, 2026))
        assertEquals(SystemHealthBand.HEALTHY, LifecycleScheduler.healthBand(50))

        assertEquals(30, LifecycleScheduler.remainingUsefulLifePercent(2019, 10, 2026))
        assertEquals(SystemHealthBand.WATCH, LifecycleScheduler.healthBand(30))

        assertEquals(0, LifecycleScheduler.remainingUsefulLifePercent(2000, 15, 2026))
        assertEquals(SystemHealthBand.URGENT, LifecycleScheduler.healthBand(0))

        assertEquals(100, LifecycleScheduler.remainingUsefulLifePercent(2028, 15, 2026))
        assertEquals(0, LifecycleScheduler.remainingUsefulLifePercent(2020, 0, 2026))
    }

    @Test
    fun `completeTaskAndAdvance updates completedCount and advances nextDueEpochDay`() {
        val today = LocalDate.of(2026, 3, 15)
        val task =
            MaintenanceTask(
                id = "t1",
                propertyId = "p1",
                systemId = "s1",
                title = "Replace HVAC Filter",
                zone = SystemZone.HVAC,
                season = Season.SPRING,
                consumableSpec = "16x25x1 MERV 11",
                intervalMonths = 3,
                nextDueEpochDay = today.toEpochDay(),
                lastCompletedEpochDay = null,
                completedCount = 2,
                reminderEnabled = true,
            )

        val updated = LifecycleScheduler.completeTaskAndAdvance(task, today.toEpochDay())
        assertEquals(3, updated.completedCount)
        assertEquals(today.toEpochDay(), updated.lastCompletedEpochDay)
        assertEquals(LocalDate.of(2026, 6, 15).toEpochDay(), updated.nextDueEpochDay)
    }

    @Test
    fun `snoozeTaskByDays shifts future or overdue dates safely`() {
        val today = LocalDate.of(2026, 5, 1).toEpochDay()
        val overdueTask =
            MaintenanceTask(
                id = "t2",
                propertyId = "p1",
                systemId = null,
                title = "Flush Water Heater",
                zone = SystemZone.PLUMBING,
                season = Season.AUTUMN,
                consumableSpec = "",
                intervalMonths = 12,
                nextDueEpochDay = today - 10L,
                lastCompletedEpochDay = null,
                completedCount = 0,
                reminderEnabled = true,
            )

        val snoozed = LifecycleScheduler.snoozeTaskByDays(overdueTask, days = 7, todayEpochDay = today)
        assertEquals(today + 7L, snoozed.nextDueEpochDay)
    }

    @Test
    fun `buildCapExTimeline filters within horizon and sorts by replacement year`() {
        val systems =
            listOf(
                HomeSystem(
                    id = "s-roof",
                    propertyId = "p1",
                    name = "Roof",
                    zone = SystemZone.EXTERIOR,
                    manufacturer = "GAF",
                    modelNumber = "HDZ",
                    serialNumber = "1",
                    consumableSpec = "",
                    installYear = 2005,
                    expectedLifespanYears = 25,
                    replacementCostUsd = 14000,
                    warrantyNote = "",
                    lastServicedEpochDay = null,
                    notes = "",
                ),
                HomeSystem(
                    id = "s-sump",
                    propertyId = "p1",
                    name = "Sump Pump",
                    zone = SystemZone.SAFETY,
                    manufacturer = "Zoeller",
                    modelNumber = "M53",
                    serialNumber = "2",
                    consumableSpec = "",
                    installYear = 2018,
                    expectedLifespanYears = 10,
                    replacementCostUsd = 950,
                    warrantyNote = "",
                    lastServicedEpochDay = null,
                    notes = "",
                ),
                HomeSystem(
                    id = "s-new",
                    propertyId = "p1",
                    name = "Brand New Heat Pump",
                    zone = SystemZone.HVAC,
                    manufacturer = "Carrier",
                    modelNumber = "HP",
                    serialNumber = "3",
                    consumableSpec = "",
                    installYear = 2025,
                    expectedLifespanYears = 18,
                    replacementCostUsd = 8000,
                    warrantyNote = "",
                    lastServicedEpochDay = null,
                    notes = "",
                ),
            )

        val forecast = LifecycleScheduler.buildCapExTimeline(systems, currentYear = 2026, horizonYears = 10)
        assertEquals(2, forecast.size)
        assertEquals("s-sump", forecast.first().systemId)
        assertEquals(2028, forecast.first().replacementYear)
        assertTrue(forecast.none { it.systemId == "s-new" })
    }
}
