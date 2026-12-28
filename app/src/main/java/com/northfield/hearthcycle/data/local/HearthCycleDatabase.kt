package com.northfield.hearthcycle.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.PropertyProfile
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.ServiceEvent
import com.northfield.hearthcycle.domain.model.SystemZone
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val addressLabel: String,
    val yearBuilt: Int,
    val createdEpochDay: Long,
)

@Entity(
    tableName = "home_systems",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("propertyId")],
)
data class HomeSystemEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val name: String,
    val zone: String,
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

@Entity(
    tableName = "maintenance_tasks",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("propertyId"), Index("systemId")],
)
data class MaintenanceTaskEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val systemId: String?,
    val title: String,
    val zone: String,
    val season: String,
    val consumableSpec: String,
    val intervalMonths: Int,
    val nextDueEpochDay: Long,
    val lastCompletedEpochDay: Long?,
    val completedCount: Int,
    val reminderEnabled: Boolean,
)

@Entity(
    tableName = "service_events",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("propertyId"), Index("systemId")],
)
data class ServiceEventEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val systemId: String?,
    val title: String,
    val performedEpochDay: Long,
    val costUsd: Int,
    val notes: String,
)

@Dao
interface HearthCycleDao {
    @Query("SELECT * FROM properties ORDER BY createdEpochDay ASC")
    fun observeProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties ORDER BY createdEpochDay ASC")
    suspend fun getAllProperties(): List<PropertyEntity>

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun countProperties(): Int

    @Upsert
    suspend fun upsertProperty(entity: PropertyEntity)

    @Upsert
    suspend fun upsertProperties(entities: List<PropertyEntity>)

    @Query("SELECT * FROM home_systems WHERE propertyId = :propertyId ORDER BY name ASC")
    fun observeSystemsForProperty(propertyId: String): Flow<List<HomeSystemEntity>>

    @Query("SELECT * FROM home_systems ORDER BY name ASC")
    fun observeAllSystems(): Flow<List<HomeSystemEntity>>

    @Query("SELECT * FROM home_systems ORDER BY name ASC")
    suspend fun getAllSystems(): List<HomeSystemEntity>

    @Query("SELECT * FROM home_systems WHERE id = :id LIMIT 1")
    suspend fun getSystemById(id: String): HomeSystemEntity?

    @Upsert
    suspend fun upsertSystem(entity: HomeSystemEntity)

    @Upsert
    suspend fun upsertSystems(entities: List<HomeSystemEntity>)

    @Query("DELETE FROM home_systems WHERE id = :id")
    suspend fun deleteSystem(id: String)

    @Query("SELECT * FROM maintenance_tasks WHERE propertyId = :propertyId ORDER BY nextDueEpochDay ASC")
    fun observeTasksForProperty(propertyId: String): Flow<List<MaintenanceTaskEntity>>

    @Query("SELECT * FROM maintenance_tasks ORDER BY nextDueEpochDay ASC")
    fun observeAllTasks(): Flow<List<MaintenanceTaskEntity>>

    @Query("SELECT * FROM maintenance_tasks ORDER BY nextDueEpochDay ASC")
    suspend fun getAllTasks(): List<MaintenanceTaskEntity>

    @Query("SELECT * FROM maintenance_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): MaintenanceTaskEntity?

    @Upsert
    suspend fun upsertTask(entity: MaintenanceTaskEntity)

    @Upsert
    suspend fun upsertTasks(entities: List<MaintenanceTaskEntity>)

    @Query("DELETE FROM maintenance_tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("SELECT * FROM service_events WHERE propertyId = :propertyId ORDER BY performedEpochDay DESC")
    fun observeServiceEventsForProperty(propertyId: String): Flow<List<ServiceEventEntity>>

    @Query("SELECT * FROM service_events ORDER BY performedEpochDay DESC")
    suspend fun getAllServiceEvents(): List<ServiceEventEntity>

    @Upsert
    suspend fun upsertServiceEvent(entity: ServiceEventEntity)

    @Upsert
    suspend fun upsertServiceEvents(entities: List<ServiceEventEntity>)
}

@Database(
    entities = [
        PropertyEntity::class,
        HomeSystemEntity::class,
        MaintenanceTaskEntity::class,
        ServiceEventEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class HearthCycleDatabase : RoomDatabase() {
    abstract fun dao(): HearthCycleDao

    companion object {
        @Volatile
        private var instance: HearthCycleDatabase? = null

        fun getInstance(context: Context): HearthCycleDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HearthCycleDatabase::class.java,
                    "hearth_cycle.db",
                ).build().also { instance = it }
            }
    }
}

fun PropertyEntity.toDomain(): PropertyProfile =
    PropertyProfile(
        id = id,
        name = name,
        addressLabel = addressLabel,
        yearBuilt = yearBuilt,
        createdEpochDay = createdEpochDay,
    )

fun PropertyProfile.toEntity(): PropertyEntity =
    PropertyEntity(
        id = id,
        name = name,
        addressLabel = addressLabel,
        yearBuilt = yearBuilt,
        createdEpochDay = createdEpochDay,
    )

fun HomeSystemEntity.toDomain(): HomeSystem =
    HomeSystem(
        id = id,
        propertyId = propertyId,
        name = name,
        zone = runCatching { SystemZone.valueOf(zone) }.getOrDefault(SystemZone.HVAC),
        manufacturer = manufacturer,
        modelNumber = modelNumber,
        serialNumber = serialNumber,
        consumableSpec = consumableSpec,
        installYear = installYear,
        expectedLifespanYears = expectedLifespanYears,
        replacementCostUsd = replacementCostUsd,
        warrantyNote = warrantyNote,
        lastServicedEpochDay = lastServicedEpochDay,
        notes = notes,
    )

fun HomeSystem.toEntity(): HomeSystemEntity =
    HomeSystemEntity(
        id = id,
        propertyId = propertyId,
        name = name,
        zone = zone.name,
        manufacturer = manufacturer,
        modelNumber = modelNumber,
        serialNumber = serialNumber,
        consumableSpec = consumableSpec,
        installYear = installYear,
        expectedLifespanYears = expectedLifespanYears,
        replacementCostUsd = replacementCostUsd,
        warrantyNote = warrantyNote,
        lastServicedEpochDay = lastServicedEpochDay,
        notes = notes,
    )

fun MaintenanceTaskEntity.toDomain(): MaintenanceTask =
    MaintenanceTask(
        id = id,
        propertyId = propertyId,
        systemId = systemId,
        title = title,
        zone = runCatching { SystemZone.valueOf(zone) }.getOrDefault(SystemZone.HVAC),
        season = runCatching { Season.valueOf(season) }.getOrDefault(Season.SPRING),
        consumableSpec = consumableSpec,
        intervalMonths = intervalMonths,
        nextDueEpochDay = nextDueEpochDay,
        lastCompletedEpochDay = lastCompletedEpochDay,
        completedCount = completedCount,
        reminderEnabled = reminderEnabled,
    )

fun MaintenanceTask.toEntity(): MaintenanceTaskEntity =
    MaintenanceTaskEntity(
        id = id,
        propertyId = propertyId,
        systemId = systemId,
        title = title,
        zone = zone.name,
        season = season.name,
        consumableSpec = consumableSpec,
        intervalMonths = intervalMonths,
        nextDueEpochDay = nextDueEpochDay,
        lastCompletedEpochDay = lastCompletedEpochDay,
        completedCount = completedCount,
        reminderEnabled = reminderEnabled,
    )

fun ServiceEventEntity.toDomain(): ServiceEvent =
    ServiceEvent(
        id = id,
        propertyId = propertyId,
        systemId = systemId,
        title = title,
        performedEpochDay = performedEpochDay,
        costUsd = costUsd,
        notes = notes,
    )

fun ServiceEvent.toEntity(): ServiceEventEntity =
    ServiceEventEntity(
        id = id,
        propertyId = propertyId,
        systemId = systemId,
        title = title,
        performedEpochDay = performedEpochDay,
        costUsd = costUsd,
        notes = notes,
    )
