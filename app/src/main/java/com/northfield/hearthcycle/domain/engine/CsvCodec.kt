package com.northfield.hearthcycle.domain.engine

import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.ServiceEvent
import java.time.LocalDate

object CsvCodec {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 2000

    private val trimmedFormulaPrefixes = setOf('=', '+', '-', '@')
    private val leadingControlPrefixes = setOf('\t', '\r')

    fun sanitizeCell(raw: String): String {
        val rawFirst = raw.firstOrNull()
        val trimmedFirst = raw.trimStart().firstOrNull()
        val neutralized =
            if ((rawFirst != null && rawFirst in leadingControlPrefixes) ||
                (trimmedFirst != null && trimmedFirst in trimmedFormulaPrefixes)
            ) {
                "'$raw"
            } else {
                raw
            }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportSystemsAndTasksCsv(
        propertyName: String,
        systems: List<HomeSystem>,
        tasks: List<MaintenanceTask>,
        events: List<ServiceEvent>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "record_type,property,zone_or_season,name,manufacturer,model,serial,spec_or_notes,year_or_due,cost_usd",
        )
        systems.forEach { sys ->
            sb.appendLine(
                listOf(
                    "SYSTEM",
                    propertyName,
                    sys.zone.name,
                    sys.name,
                    sys.manufacturer,
                    sys.modelNumber,
                    sys.serialNumber,
                    sys.consumableSpec,
                    sys.installYear.toString(),
                    sys.replacementCostUsd.toString(),
                ).joinToString(",") { sanitizeCell(it) },
            )
        }
        tasks.forEach { task ->
            val dueIso = LocalDate.ofEpochDay(task.nextDueEpochDay).toString()
            sb.appendLine(
                listOf(
                    "TASK",
                    propertyName,
                    "${task.season.name}/${task.zone.name}",
                    task.title,
                    "",
                    "",
                    "",
                    task.consumableSpec,
                    dueIso,
                    "0",
                ).joinToString(",") { sanitizeCell(it) },
            )
        }
        events.forEach { evt ->
            val dateIso = LocalDate.ofEpochDay(evt.performedEpochDay).toString()
            sb.appendLine(
                listOf(
                    "SERVICE",
                    propertyName,
                    "",
                    evt.title,
                    "",
                    "",
                    "",
                    evt.notes,
                    dateIso,
                    evt.costUsd.toString(),
                ).joinToString(",") { sanitizeCell(it) },
            )
        }
        return sb.toString()
    }
}
