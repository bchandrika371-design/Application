package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.model.PlantCatalogEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class PlantRecognitionMatch(
    val plant: PlantCatalogEntry,
    val confidencePercent: Int,
    val matchReason: String
)

data class PlantRecognitionResult(
    val matches: List<PlantRecognitionMatch>,
    val detectedDominantTone: String,
    val isPlaceholderSample: Boolean = true,
    val noticeMessage: String = "AI visual recognition uses sample on-device matching because Firebase was not enabled. Connect Firebase AI Logic for live Gemini Vision identification."
)

interface AiPlantRecognitionRepository {
    suspend fun identifyPlant(
        bitmap: Bitmap?,
        hintQuery: String,
        catalog: List<PlantCatalogEntry>
    ): PlantRecognitionResult
}

class LocalPlantRecognitionRepository : AiPlantRecognitionRepository {

    override suspend fun identifyPlant(
        bitmap: Bitmap?,
        hintQuery: String,
        catalog: List<PlantCatalogEntry>
    ): PlantRecognitionResult = withContext(Dispatchers.Default) {
        delay(450)
        val tone = analyzeBitmapColorTone(bitmap)
        val tokens = hintQuery.trim().lowercase().split(Regex("[\\s,]+")).filter { it.length >= 2 }

        val scored = catalog.map { entry ->
            var score = 0
            val searchable = (entry.commonName + " " + entry.hindiName + " " + entry.botanicalName + " " + entry.category + " " + entry.visualKeywords.joinToString(" ")).lowercase()

            tokens.forEach { token ->
                if (entry.commonName.lowercase().contains(token)) score += 35
                else if (entry.hindiName.lowercase().contains(token)) score += 30
                else if (entry.botanicalName.lowercase().contains(token)) score += 25
                else if (searchable.contains(token)) score += 15
            }

            when (tone) {
                "Vibrant Red / Pink Bloom" -> if (entry.category == "Flowering" || searchable.contains("hibiscus") || searchable.contains("rose") || searchable.contains("lotus") || searchable.contains("bougainvillea")) score += 22
                "Deep Emerald Foliage" -> if (entry.category == "Sacred & Medicinal" || entry.category == "Indoor & Foliage" || entry.category == "Vegetables & Herbs") score += 18
                "Golden / Warm Yellow" -> if (searchable.contains("marigold") || searchable.contains("genda") || searchable.contains("amaltas") || searchable.contains("sunflower") || searchable.contains("lemon")) score += 20
                "Silvery / Succulent Hue" -> if (entry.category == "Succulents & Cacti" || searchable.contains("aloe") || searchable.contains("jade")) score += 20
            }

            if (tokens.isEmpty()) {
                // Highlight iconic Indian household plants when no text hint is typed
                val iconicNames = listOf("tulsi", "gudhal", "money plant", "neem", "kadi patta", "mogra", "aloe", "kamal")
                if (iconicNames.any { entry.commonName.lowercase().contains(it) }) score += 24
            }

            entry to score
        }
            .sortedByDescending { it.second }
            .take(5)

        val topMatches = scored.mapIndexed { index, (plant, rawScore) ->
            val confidence = (92 - index * 9 + (rawScore.coerceAtMost(40) / 8)).coerceIn(58, 96)
            val reason = if (tokens.isNotEmpty()) {
                "Sample match for '$hintQuery' & $tone across ${catalog.size} Indian species"
            } else {
                "Sample match from $tone profile across ${catalog.size} Indian species"
            }
            PlantRecognitionMatch(
                plant = plant,
                confidencePercent = confidence,
                matchReason = reason
            )
        }

        PlantRecognitionResult(
            matches = topMatches,
            detectedDominantTone = tone,
            isPlaceholderSample = true
        )
    }

    private fun analyzeBitmapColorTone(bitmap: Bitmap?): String {
        if (bitmap == null) return "Deep Emerald Foliage"
        val scaled = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        val total = scaled.width * scaled.height
        for (x in 0 until scaled.width) {
            for (y in 0 until scaled.height) {
                val p = scaled.getPixel(x, y)
                rSum += Color.red(p)
                gSum += Color.green(p)
                bSum += Color.blue(p)
            }
        }
        val r = (rSum / total).toInt()
        val g = (gSum / total).toInt()
        val b = (bSum / total).toInt()

        return when {
            r > g + 25 && r > b + 20 -> "Vibrant Red / Pink Bloom"
            r > 150 && g > 130 && b < 110 -> "Golden / Warm Yellow"
            g >= r && g >= b && g > 95 -> "Deep Emerald Foliage"
            else -> "Silvery / Succulent Hue"
        }
    }
}
