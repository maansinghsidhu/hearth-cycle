package com.northfield.hearthcycle.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Season {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER,
}

@Serializable
enum class SystemZone {
    HVAC,
    PLUMBING,
    EXTERIOR,
    SAFETY,
}

@Serializable
enum class SystemHealthBand {
    HEALTHY,
    WATCH,
    URGENT,
}

@Serializable
enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class SyncState {
    OFFLINE_LOCAL,
    SIGNED_OUT,
    SYNCING,
    SYNCED,
    ERROR,
}

@Serializable
data class PropertyProfile(
    val id: String,
    val name: String,
    val addressLabel: String,
    val yearBuilt: Int,
    val createdEpochDay: Long,
)

@Serializable
data class HomeSystem(
    val id: String,
    val propertyId: String,
    val name: String,
    val zone: SystemZone,
    val manufacturer: String,
    val modelNumber: String,
    val serialNumber: String,
    val consumableSpec: String,
    val installYear: Int,
    val expectedLifespanYears: Int,
    val replacementCostUsd: Int,
    val warrantyNote: String,
    val lastServicedEpochDay: Long?,
    val notes: String,
)

@Serializable
data class MaintenanceTask(
    val id: String,
    val propertyId: String,
    val systemId: String?,
    val title: String,
    val zone: SystemZone,
    val season: Season,
    val consumableSpec: String,
    val intervalMonths: Int,
    val nextDueEpochDay: Long,
    val lastCompletedEpochDay: Long?,
    val completedCount: Int,
    val reminderEnabled: Boolean,
)

@Serializable
data class ServiceEvent(
    val id: String,
    val propertyId: String,
    val systemId: String?,
    val title: String,
    val performedEpochDay: Long,
    val costUsd: Int,
    val notes: String,
)

@Serializable
data class NameplateScanResult(
    val equipmentType: String,
    val manufacturer: String,
    val modelNumber: String,
    val serialNumber: String,
    val manufactureYear: Int?,
    val consumableSpec: String,
    val zone: SystemZone,
    val confidenceNote: String,
    val usedLiveAi: Boolean,
)

@Serializable
data class CapExForecastItem(
    val systemId: String,
    val systemName: String,
    val propertyId: String,
    val replacementYear: Int,
    val yearsRemaining: Int,
    val estimatedCostUsd: Int,
    val rulPercent: Int,
)

@Serializable
data class HearthCycleBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtIso: String,
    val properties: List<PropertyProfile>,
    val systems: List<HomeSystem>,
    val tasks: List<MaintenanceTask>,
    val serviceEvents: List<ServiceEvent>,
)
