package com.northfield.grainspec.data.remote

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.grainspec.domain.catalog.XylariumCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class TimberAiDiagnosis(
    val primarySpeciesId: String,
    val primarySpeciesName: String,
    val confidenceLabel: String,
    val poreObservation: String,
    val lookalikeComparison: String,
    val sensitizerAlert: String,
    val defectSeverity: String,
    val poweredByGemini: Boolean,
)

class TimberVisionAiRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyzeLumberPhoto(
        bitmap: Bitmap?,
        macroHintSpeciesId: String,
        isProActive: Boolean,
    ): TimberAiDiagnosis = withContext(Dispatchers.IO) {
        val fallbackSpecies = XylariumCatalog.findById(macroHintSpeciesId)
            ?: XylariumCatalog.allSpecies.first()

        val firebaseInitialized = runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        }.getOrDefault(false)

        if (!isProActive || !firebaseInitialized || bitmap == null) {
            return@withContext buildOfflineMacroDiagnosis(fallbackSpecies, poweredByGemini = false)
        }

        val aiResult = runCatching {
            val model = Firebase.ai.generativeModel("gemini-2.5-flash")
            val prompt = buildString {
                append("You are an expert wood anatomist inspecting a lumber end-grain or face-grain photo. ")
                append("Return ONLY compact JSON matching: ")
                append("{\"primarySpeciesId\":\"snake_case_id\",\"primarySpeciesName\":\"Name\",")
                append("\"confidenceLabel\":\"High|Medium\",\"poreObservation\":\"...\",")
                append("\"lookalikeComparison\":\"...\",\"sensitizerAlert\":\"...\",")
                append("\"defectSeverity\":\"None|Minor Check|Cull\"}. ")
                append("Hint candidate from macroscopic key: ${fallbackSpecies.commonName} ")
                append("(${fallbackSpecies.scientificName}).")
            }
            val response = model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
            val rawText = response.text?.trim().orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = json.decodeFromString<TimberAiDiagnosis>(rawText)
            parsed.copy(poweredByGemini = true)
        }

        aiResult.getOrElse {
            buildOfflineMacroDiagnosis(fallbackSpecies, poweredByGemini = false)
        }
    }

    private fun buildOfflineMacroDiagnosis(
        species: com.northfield.grainspec.domain.model.WoodSpecies,
        poweredByGemini: Boolean,
    ): TimberAiDiagnosis {
        val lookalikeNames = species.lookalikeIds
            .mapNotNull { XylariumCatalog.findById(it)?.commonName }
            .joinToString(", ")
            .ifBlank { "White Ash, European White Oak" }

        return TimberAiDiagnosis(
            primarySpeciesId = species.id,
            primarySpeciesName = species.commonName,
            confidenceLabel = "Macro Loupe Match",
            poreObservation = species.macroSummary,
            lookalikeComparison = "Compare carefully against: $lookalikeNames.",
            sensitizerAlert = "${species.sensitizerLevel.name}: ${species.sensitizerNotes}",
            defectSeverity = "Inspect end-grain for end-check & ring shake before milling.",
            poweredByGemini = poweredByGemini,
        )
    }
}
