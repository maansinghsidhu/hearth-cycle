package com.northfield.hearthcycle.domain.engine

import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.ServiceEvent
import com.northfield.hearthcycle.domain.model.SystemZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvCodecTest {
    @Test
    fun `sanitizeCell neutralizes spreadsheet formula prefixes`() {
        assertEquals("\"'=CMD('calc')\"", CsvCodec.sanitizeCell("=CMD('calc')"))
        assertEquals("\"'+1+2\"", CsvCodec.sanitizeCell("+1+2"))
        assertEquals("\"'-10\"", CsvCodec.sanitizeCell("-10"))
        assertEquals("\"'@SUM(A1)\"", CsvCodec.sanitizeCell("@SUM(A1)"))
        assertEquals("\"'\tbad\"", CsvCodec.sanitizeCell("\tbad"))
        assertEquals("\"16x25x1 \"\"MERV 11\"\"\"", CsvCodec.sanitizeCell("16x25x1 \"MERV 11\""))
    }

    @Test
    fun `exportSystemsAndTasksCsv includes header and escaped rows`() {
        val sys =
            HomeSystem(
                id = "s1",
                propertyId = "p1",
                name = "=Furnace",
                zone = SystemZone.HVAC,
                manufacturer = "Trane",
                modelNumber = "M1",
                serialNumber = "S1",
                consumableSpec = "16x25x1",
                installYear = 2021,
                expectedLifespanYears = 18,
                replacementCostUsd = 6500,
                warrantyNote = "",
                lastServicedEpochDay = null,
                notes = "",
            )
        val task =
            MaintenanceTask(
                id = "t1",
                propertyId = "p1",
                systemId = "s1",
                title = "Swap Filter",
                zone = SystemZone.HVAC,
                season = Season.SPRING,
                consumableSpec = "16x25x1",
                intervalMonths = 3,
                nextDueEpochDay = 20000L,
                lastCompletedEpochDay = null,
                completedCount = 0,
                reminderEnabled = true,
            )
        val evt =
            ServiceEvent(
                id = "e1",
                propertyId = "p1",
                systemId = "s1",
                title = "Tune Up",
                performedEpochDay = 19950L,
                costUsd = 145,
                notes = "+Verified",
            )

        val csv = CsvCodec.exportSystemsAndTasksCsv("Home", listOf(sys), listOf(task), listOf(evt))
        assertTrue(csv.contains("record_type,property,zone_or_season"))
        assertTrue(csv.contains("\"'=Furnace\""))
        assertTrue(csv.contains("\"'+Verified\""))
    }
}
