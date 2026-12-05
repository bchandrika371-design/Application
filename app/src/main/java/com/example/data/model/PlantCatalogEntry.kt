package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PlantCatalogEntry(
    val id: Int,
    val commonName: String,
    val hindiName: String,
    val botanicalName: String,
    val category: String,
    val region: String,
    val soilType: String,
    val fertilizer: String,
    val sunlight: String,
    val wateringDays: Int,
    val rainBehavior: String,
    val isOutdoor: Boolean,
    val difficulty: String,
    val growingGuide: String,
    val careTips: List<String>,
    val visualKeywords: List<String>
)
