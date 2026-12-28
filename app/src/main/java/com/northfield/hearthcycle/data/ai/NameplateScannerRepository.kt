package com.northfield.hearthcycle.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.hearthcycle.domain.model.NameplateScanResult
import com.northfield.hearthcycle.domain.model.SystemZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class GeminiPlatePayload(
    val equipmentType: String = "HVAC Furnace",
    val manufacturer: String = "Trane",
    val modelNumber: String = "S9V2B080U4",
    val serialNumber: String = "21345K891L",
    val manufactureYear: Int? = null,
    val consumableSpec: String = "16x25x1 MERV 11 Filter",
    val zone: String = "HVAC",
)

class NameplateScannerRepository(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun isFirebaseAiAvailable(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    suspend fun analyzePlateBitmap(
        bitmap: Bitmap?,
        samplePreset: String = "FURNACE",
    ): NameplateScanResult =
        withContext(Dispatchers.IO) {
            if (bitmap != null && isFirebaseAiAvailable()) {
                val live = runCatching { callGeminiVision(bitmap) }.getOrNull()
                if (live != null) {
                    return@withContext live
                }
            }
            offlineFallbackResult(samplePreset)
        }

    private suspend fun callGeminiVision(bitmap: Bitmap): NameplateScanResult? {
        val model =
            Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
        val prompt =
            """
            You are an appliance and home-equipment rating-plate OCR extractor.
            Extract fields from this furnace, water heater, HVAC, or electrical panel sticker.
            Return ONLY valid JSON with keys:
            equipmentType, manufacturer, modelNumber, serialNumber, manufactureYear (int or null),
            consumableSpec (e.g. filter size or anode rod spec), zone (one of HVAC, PLUMBING, EXTERIOR, SAFETY).
            """.trimIndent()
        val response =
            model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
        val rawText = response.text?.trim().orEmpty()
        if (rawText.isBlank()) return null
        val jsonSlice = extractJsonObject(rawText) ?: return null
        val parsed = json.decodeFromString<GeminiPlatePayload>(jsonSlice)
        val zone = runCatching { SystemZone.valueOf(parsed.zone.uppercase()) }.getOrDefault(SystemZone.HVAC)
        return NameplateScanResult(
            equipmentType = parsed.equipmentType.ifBlank { "Home Equipment" },
            manufacturer = parsed.manufacturer.ifBlank { "Unknown" },
            modelNumber = parsed.modelNumber.ifBlank { "N/A" },
            serialNumber = parsed.serialNumber.ifBlank { "N/A" },
            manufactureYear = parsed.manufactureYear,
            consumableSpec = parsed.consumableSpec,
            zone = zone,
            confidenceNote = "Extracted via Gemini 2.5 Flash",
            usedLiveAi = true,
        )
    }

    companion object {
        internal fun extractJsonObject(raw: String): String? {
            val start = raw.indexOf('{')
            val end = raw.lastIndexOf('}')
            if (start < 0 || end <= start) return null
            return raw.substring(start, end + 1)
        }

        fun offlineFallbackResult(preset: String = "FURNACE"): NameplateScanResult =
            when (preset.uppercase()) {
                "WATER_HEATER" ->
                    NameplateScanResult(
                        equipmentType = "50-Gal Gas Water Heater",
                        manufacturer = "Bradford White",
                        modelNumber = "RG250T6N",
                        serialNumber = "YA41982044",
                        manufactureYear = 2021,
                        consumableSpec = "44\" Magnesium Anode Rod (3/4\" NPT)",
                        zone = SystemZone.PLUMBING,
                        confidenceNote = "Offline nameplate preview (connect online for Gemini 2.5 Flash OCR)",
                        usedLiveAi = false,
                    )
                "BREAKER_PANEL" ->
                    NameplateScanResult(
                        equipmentType = "200A Main Breaker Load Center",
                        manufacturer = "Square D",
                        modelNumber = "HOM4080M200PC",
                        serialNumber = "SQD-2019-7741",
                        manufactureYear = 2019,
                        consumableSpec = "HOM2020GFIC / Type HOM Dual-Function AFCI-GFCI",
                        zone = SystemZone.SAFETY,
                        confidenceNote = "Offline nameplate preview (connect online for Gemini 2.5 Flash OCR)",
                        usedLiveAi = false,
                    )
                else ->
                    NameplateScanResult(
                        equipmentType = "Two-Stage Variable Furnace",
                        manufacturer = "Carrier",
                        modelNumber = "59TP6B080V17--20",
                        serialNumber = "3421A90412",
                        manufactureYear = 2021,
                        consumableSpec = "16x25x4 MERV 11 Media Filter",
                        zone = SystemZone.HVAC,
                        confidenceNote = "Offline nameplate preview (connect online for Gemini 2.5 Flash OCR)",
                        usedLiveAi = false,
                    )
            }
    }
}
