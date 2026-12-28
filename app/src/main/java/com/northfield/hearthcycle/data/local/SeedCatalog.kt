package com.northfield.hearthcycle.data.local

import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.PropertyProfile
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.ServiceEvent
import com.northfield.hearthcycle.domain.model.SystemZone
import java.time.LocalDate

object SeedCatalog {
    const val DEFAULT_PROPERTY_ID = "prop-main-craftsman"

    fun defaultProperty(today: LocalDate = LocalDate.now()): PropertyProfile =
        PropertyProfile(
            id = DEFAULT_PROPERTY_ID,
            name = "Cedar Lane Residence",
            addressLabel = "1942 Craftsman Bungalow",
            yearBuilt = 1942,
            createdEpochDay = today.toEpochDay(),
        )

    fun defaultSystems(today: LocalDate = LocalDate.now()): List<HomeSystem> {
        val year = today.year
        val todayEpoch = today.toEpochDay()
        return listOf(
            HomeSystem(
                id = "sys-hvac-furnace",
                propertyId = DEFAULT_PROPERTY_ID,
                name = "High-Efficiency Gas Furnace",
                zone = SystemZone.HVAC,
                manufacturer = "Trane",
                modelNumber = "S9V2B080U4PSBA",
                serialNumber = "21345K891L",
                consumableSpec = "16x25x1 MERV 11 Pleated Filter",
                installYear = (year - 5).coerceAtLeast(2005),
                expectedLifespanYears = 18,
                replacementCostUsd = 6800,
                warrantyNote = "10-yr heat exchanger warranty",
                lastServicedEpochDay = todayEpoch - 75L,
                notes = "Blower capacitor checked; condensate drain line cleared.",
            ),
            HomeSystem(
                id = "sys-water-heater",
                propertyId = DEFAULT_PROPERTY_ID,
                name = "50-Gal Gas Water Heater",
                zone = SystemZone.PLUMBING,
                manufacturer = "Rheem",
                modelNumber = "XG50T12DM40U0",
                serialNumber = "Q481920411",
                consumableSpec = "44\" Magnesium Anode Rod (3/4\" NPT)",
                installYear = (year - 7).coerceAtLeast(2005),
                expectedLifespanYears = 11,
                replacementCostUsd = 2250,
                warrantyNote = "12-yr tank warranty (anode due)",
                lastServicedEpochDay = todayEpoch - 320L,
                notes = "Flush 3 gal from sediment valve every autumn.",
            ),
            HomeSystem(
                id = "sys-roof-shingles",
                propertyId = DEFAULT_PROPERTY_ID,
                name = "Architectural Asphalt Roof",
                zone = SystemZone.EXTERIOR,
                manufacturer = "GAF",
                modelNumber = "Timberline HDZ Charcoal",
                serialNumber = "LOT-2016-44B",
                consumableSpec = "Zinc Moss Strip & Elastomeric Flashing Sealant",
                installYear = (year - 10).coerceAtLeast(2000),
                expectedLifespanYears = 25,
                replacementCostUsd = 14500,
                warrantyNote = "25-yr limited shingle warranty",
                lastServicedEpochDay = todayEpoch - 180L,
                notes = "Inspect chimney counter-flashing and ridge vent.",
            ),
            HomeSystem(
                id = "sys-sump-pump",
                propertyId = DEFAULT_PROPERTY_ID,
                name = "Cast-Iron Basement Sump Pump",
                zone = SystemZone.SAFETY,
                manufacturer = "Zoeller",
                modelNumber = "M53 Mighty-Mate 1/3 HP",
                serialNumber = "Z53-882914",
                consumableSpec = "1.5\" Silent Check Valve + Marine Backup Battery",
                installYear = (year - 8).coerceAtLeast(2010),
                expectedLifespanYears = 10,
                replacementCostUsd = 950,
                warrantyNote = "3-yr manufacturer warranty",
                lastServicedEpochDay = todayEpoch - 120L,
                notes = "Test float switch with 5-gal bucket before spring thaw.",
            ),
        )
    }

    fun defaultTasks(today: LocalDate = LocalDate.now()): List<MaintenanceTask> {
        val epoch = today.toEpochDay()
        return listOf(
            MaintenanceTask(
                id = "task-hvac-filter",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-hvac-furnace",
                title = "Replace HVAC Air Filter",
                zone = SystemZone.HVAC,
                season = Season.SPRING,
                consumableSpec = "16x25x1 MERV 11",
                intervalMonths = 3,
                nextDueEpochDay = epoch + 2L,
                lastCompletedEpochDay = epoch - 88L,
                completedCount = 4,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-sump-float",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-sump-pump",
                title = "Test Sump Pump & Backup Battery",
                zone = SystemZone.SAFETY,
                season = Season.SPRING,
                consumableSpec = "12V Deep-Cycle AGM Terminal Check",
                intervalMonths = 6,
                nextDueEpochDay = epoch + 5L,
                lastCompletedEpochDay = epoch - 175L,
                completedCount = 2,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-gutters-spring",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-roof-shingles",
                title = "Clear Roof Gutters & Downspouts",
                zone = SystemZone.EXTERIOR,
                season = Season.SPRING,
                consumableSpec = "5\" Aluminum Gutter Sealant",
                intervalMonths = 6,
                nextDueEpochDay = epoch + 11L,
                lastCompletedEpochDay = epoch - 169L,
                completedCount = 3,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-ac-condenser",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-hvac-furnace",
                title = "Rinse Exterior AC Condenser Coils",
                zone = SystemZone.HVAC,
                season = Season.SUMMER,
                consumableSpec = "Non-acidic Coil Cleaner + 3/4\" Drain Brush",
                intervalMonths = 12,
                nextDueEpochDay = epoch + 28L,
                lastCompletedEpochDay = epoch - 337L,
                completedCount = 2,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-hose-bibs",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-water-heater",
                title = "Inspect Exterior Hose Bib Vacuum Breakers",
                zone = SystemZone.PLUMBING,
                season = Season.SUMMER,
                consumableSpec = "1/2\" EPDM Washer Kit",
                intervalMonths = 12,
                nextDueEpochDay = epoch + 42L,
                lastCompletedEpochDay = epoch - 320L,
                completedCount = 1,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-anode-rod",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-water-heater",
                title = "Inspect Water Heater Anode Rod",
                zone = SystemZone.PLUMBING,
                season = Season.AUTUMN,
                consumableSpec = "44\" Magnesium Anode Rod (1-1/16\" Socket)",
                intervalMonths = 24,
                nextDueEpochDay = epoch + 64L,
                lastCompletedEpochDay = epoch - 660L,
                completedCount = 1,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-roof-flashing",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-roof-shingles",
                title = "Inspect Roof Boot Flashing & Caulk",
                zone = SystemZone.EXTERIOR,
                season = Season.AUTUMN,
                consumableSpec = "3\" Neoprene Pipe Boot Collar",
                intervalMonths = 12,
                nextDueEpochDay = epoch + 78L,
                lastCompletedEpochDay = epoch - 280L,
                completedCount = 2,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-smoke-co",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-sump-pump",
                title = "Test Smoke, CO & GFCI Breakers",
                zone = SystemZone.SAFETY,
                season = Season.WINTER,
                consumableSpec = "9V Lithium Backup Cells (x4)",
                intervalMonths = 6,
                nextDueEpochDay = epoch + 95L,
                lastCompletedEpochDay = epoch - 85L,
                completedCount = 5,
                reminderEnabled = true,
            ),
            MaintenanceTask(
                id = "task-winterize-valves",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-water-heater",
                title = "Bleed Outdoor Frost-Free Silcocks",
                zone = SystemZone.PLUMBING,
                season = Season.WINTER,
                consumableSpec = "Foam Faucet Covers (x2)",
                intervalMonths = 12,
                nextDueEpochDay = epoch + 110L,
                lastCompletedEpochDay = epoch - 255L,
                completedCount = 3,
                reminderEnabled = true,
            ),
        )
    }

    fun defaultServiceEvents(today: LocalDate = LocalDate.now()): List<ServiceEvent> {
        val epoch = today.toEpochDay()
        return listOf(
            ServiceEvent(
                id = "evt-furnace-tune",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-hvac-furnace",
                title = "Annual Combustion & Static Pressure Tune-Up",
                performedEpochDay = epoch - 75L,
                costUsd = 145,
                notes = "0.48 in WC total static pressure; flame sensor cleaned.",
            ),
            ServiceEvent(
                id = "evt-wh-flush",
                propertyId = DEFAULT_PROPERTY_ID,
                systemId = "sys-water-heater",
                title = "Tank Sediment Flush & T&P Valve Test",
                performedEpochDay = epoch - 320L,
                costUsd = 0,
                notes = "Minimal scale buildup; T&P lever snapped cleanly.",
            ),
        )
    }
}
