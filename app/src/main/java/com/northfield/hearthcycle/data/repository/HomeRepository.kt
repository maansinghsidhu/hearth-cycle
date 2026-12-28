package com.northfield.hearthcycle.data.repository

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.hearthcycle.data.local.HearthCycleDatabase
import com.northfield.hearthcycle.data.local.SeedCatalog
import com.northfield.hearthcycle.data.local.toDomain
import com.northfield.hearthcycle.data.local.toEntity
import com.northfield.hearthcycle.domain.engine.CsvCodec
import com.northfield.hearthcycle.domain.engine.LifecycleScheduler
import com.northfield.hearthcycle.domain.model.HearthCycleBackupBundle
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.PropertyProfile
import com.northfield.hearthcycle.domain.model.ServiceEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant
import java.time.LocalDate

class HomeRepository(
    private val context: Context,
    private val db: HearthCycleDatabase = HearthCycleDatabase.getInstance(context),
) {
    private val dao = db.dao()
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun observeProperties(): Flow<List<PropertyProfile>> =
        dao.observeProperties().map { list -> list.map { it.toDomain() } }

    fun observeSystemsForProperty(propertyId: String): Flow<List<HomeSystem>> =
        dao.observeSystemsForProperty(propertyId).map { list -> list.map { it.toDomain() } }

    fun observeAllSystems(): Flow<List<HomeSystem>> =
        dao.observeAllSystems().map { list -> list.map { it.toDomain() } }

    fun observeTasksForProperty(propertyId: String): Flow<List<MaintenanceTask>> =
        dao.observeTasksForProperty(propertyId).map { list -> list.map { it.toDomain() } }

    fun observeAllTasks(): Flow<List<MaintenanceTask>> =
        dao.observeAllTasks().map { list -> list.map { it.toDomain() } }

    fun observeServiceEventsForProperty(propertyId: String): Flow<List<ServiceEvent>> =
        dao.observeServiceEventsForProperty(propertyId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() =
        withContext(Dispatchers.IO) {
            if (dao.countProperties() == 0) {
                val today = LocalDate.now()
                dao.upsertProperty(SeedCatalog.defaultProperty(today).toEntity())
                dao.upsertSystems(SeedCatalog.defaultSystems(today).map { it.toEntity() })
                dao.upsertTasks(SeedCatalog.defaultTasks(today).map { it.toEntity() })
                dao.upsertServiceEvents(SeedCatalog.defaultServiceEvents(today).map { it.toEntity() })
            }
        }

    suspend fun upsertProperty(property: PropertyProfile) =
        withContext(Dispatchers.IO) {
            dao.upsertProperty(property.toEntity())
        }

    suspend fun upsertSystem(system: HomeSystem) =
        withContext(Dispatchers.IO) {
            dao.upsertSystem(system.toEntity())
        }

    suspend fun deleteSystem(systemId: String) =
        withContext(Dispatchers.IO) {
            dao.deleteSystem(systemId)
        }

    suspend fun upsertTask(task: MaintenanceTask) =
        withContext(Dispatchers.IO) {
            dao.upsertTask(task.toEntity())
        }

    suspend fun deleteTask(taskId: String) =
        withContext(Dispatchers.IO) {
            dao.deleteTask(taskId)
        }

    suspend fun completeTask(taskId: String): MaintenanceTask? =
        withContext(Dispatchers.IO) {
            val existing = dao.getTaskById(taskId)?.toDomain() ?: return@withContext null
            val todayEpoch = LocalDate.now().toEpochDay()
            val updated = LifecycleScheduler.completeTaskAndAdvance(existing, todayEpoch)
            dao.upsertTask(updated.toEntity())
            val event =
                ServiceEvent(
                    id = "evt-${System.currentTimeMillis()}-${taskId.take(8)}",
                    propertyId = updated.propertyId,
                    systemId = updated.systemId,
                    title = updated.title,
                    performedEpochDay = todayEpoch,
                    costUsd = 0,
                    notes = updated.consumableSpec,
                )
            dao.upsertServiceEvent(event.toEntity())
            updated
        }

    suspend fun snoozeTask(
        taskId: String,
        days: Int = 7,
    ): MaintenanceTask? =
        withContext(Dispatchers.IO) {
            val existing = dao.getTaskById(taskId)?.toDomain() ?: return@withContext null
            val updated = LifecycleScheduler.snoozeTaskByDays(existing, days, LocalDate.now().toEpochDay())
            dao.upsertTask(updated.toEntity())
            updated
        }

    suspend fun logSystemService(
        systemId: String,
        title: String,
        costUsd: Int,
        notes: String,
    ): HomeSystem? =
        withContext(Dispatchers.IO) {
            val existing = dao.getSystemById(systemId)?.toDomain() ?: return@withContext null
            val todayEpoch = LocalDate.now().toEpochDay()
            val updated = existing.copy(lastServicedEpochDay = todayEpoch)
            dao.upsertSystem(updated.toEntity())
            dao.upsertServiceEvent(
                ServiceEvent(
                    id = "evt-${System.currentTimeMillis()}",
                    propertyId = existing.propertyId,
                    systemId = existing.id,
                    title = title,
                    performedEpochDay = todayEpoch,
                    costUsd = costUsd.coerceAtLeast(0),
                    notes = notes,
                ).toEntity(),
            )
            updated
        }

    suspend fun exportCsvToShareUri(propertyId: String): android.net.Uri =
        withContext(Dispatchers.IO) {
            val property = dao.getAllProperties().firstOrNull { it.id == propertyId }?.toDomain()
            val systems = dao.getAllSystems().filter { it.propertyId == propertyId }.map { it.toDomain() }
            val tasks = dao.getAllTasks().filter { it.propertyId == propertyId }.map { it.toDomain() }
            val events = dao.getAllServiceEvents().filter { it.propertyId == propertyId }.map { it.toDomain() }
            val csvText = CsvCodec.exportSystemsAndTasksCsv(property?.name ?: "HearthCycle", systems, tasks, events)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "hearthcycle-binder.csv")
            file.writeText(csvText, Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    suspend fun exportJsonBackupToShareUri(): android.net.Uri =
        withContext(Dispatchers.IO) {
            val bundle = buildBackupBundle()
            val payload = json.encodeToString(bundle)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "hearthcycle-backup.json")
            file.writeText(payload, Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

    suspend fun importJsonBackup(bytes: ByteArray): Result<Pair<Int, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(bytes.size <= CsvCodec.MAX_IMPORT_BYTES) { "Backup exceeds 2 MB limit" }
                val bundle = json.decodeFromString<HearthCycleBackupBundle>(bytes.decodeToString())
                val totalRecords =
                    bundle.properties.size + bundle.systems.size + bundle.tasks.size + bundle.serviceEvents.size
                require(totalRecords <= CsvCodec.MAX_IMPORT_RECORDS) { "Too many records in backup" }
                if (bundle.properties.isNotEmpty()) {
                    dao.upsertProperties(bundle.properties.map { it.toEntity() })
                }
                if (bundle.systems.isNotEmpty()) {
                    dao.upsertSystems(bundle.systems.map { it.toEntity() })
                }
                if (bundle.tasks.isNotEmpty()) {
                    dao.upsertTasks(bundle.tasks.map { it.toEntity() })
                }
                if (bundle.serviceEvents.isNotEmpty()) {
                    dao.upsertServiceEvents(bundle.serviceEvents.map { it.toEntity() })
                }
                bundle.systems.size to bundle.tasks.size
            }
        }

    suspend fun exportPdfDossierToShareUri(propertyId: String): android.net.Uri =
        withContext(Dispatchers.IO) {
            val property = dao.getAllProperties().firstOrNull { it.id == propertyId }?.toDomain()
            val systems = dao.getAllSystems().filter { it.propertyId == propertyId }.map { it.toDomain() }
            val events = dao.getAllServiceEvents().filter { it.propertyId == propertyId }.map { it.toDomain() }

            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(194, 65, 12)
                textSize = 20f
                isFakeBoldText = true
            }
            val subPaint = Paint().apply {
                color = Color.rgb(45, 106, 79)
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(30, 27, 24)
                textSize = 11f
            }

            var y = 48f
            canvas.drawText("HearthCycle — Home Service & System Dossier", 40f, y, headerPaint)
            y += 22f
            canvas.drawText(
                "Property: ${property?.name ?: "Primary Home"} (${property?.addressLabel ?: ""}) · Built ${property?.yearBuilt ?: 2000}",
                40f,
                y,
                bodyPaint,
            )
            y += 24f
            canvas.drawText("Installed Equipment & Remaining Lifespan", 40f, y, subPaint)
            y += 18f

            val currentYear = LocalDate.now().year
            systems.take(12).forEach { sys ->
                val rul = LifecycleScheduler.remainingUsefulLifePercent(
                    sys.installYear,
                    sys.expectedLifespanYears,
                    currentYear,
                )
                val line = "${sys.name} · ${sys.manufacturer} ${sys.modelNumber} · SN: ${sys.serialNumber} · $rul% RUL"
                canvas.drawText(line.take(92), 40f, y, bodyPaint)
                y += 16f
                if (sys.consumableSpec.isNotBlank()) {
                    canvas.drawText("   Spec: ${sys.consumableSpec}".take(92), 40f, y, bodyPaint)
                    y += 16f
                }
            }

            y += 12f
            canvas.drawText("Recent Logged Service History", 40f, y, subPaint)
            y += 18f
            events.take(10).forEach { evt ->
                val dateStr = LocalDate.ofEpochDay(evt.performedEpochDay).toString()
                val line = "$dateStr · ${evt.title} (\$${evt.costUsd})"
                canvas.drawText(line.take(92), 40f, y, bodyPaint)
                y += 16f
            }

            doc.finishPage(page)
            val dossierDir = File(context.filesDir, "dossiers").apply { mkdirs() }
            val pdfFile = File(dossierDir, "hearthcycle-home-dossier.pdf")
            pdfFile.outputStream().use { out -> doc.writeTo(out) }
            doc.close()

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        }

    suspend fun buildBackupBundle(): HearthCycleBackupBundle =
        withContext(Dispatchers.IO) {
            HearthCycleBackupBundle(
                exportedAtIso = Instant.now().toString(),
                properties = dao.getAllProperties().map { it.toDomain() },
                systems = dao.getAllSystems().map { it.toDomain() },
                tasks = dao.getAllTasks().map { it.toDomain() },
                serviceEvents = dao.getAllServiceEvents().map { it.toDomain() },
            )
        }

    suspend fun getAllTasksSnapshot(): List<MaintenanceTask> =
        withContext(Dispatchers.IO) {
            dao.getAllTasks().map { it.toDomain() }
        }
}
