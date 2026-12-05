package com.example.data.local

import android.content.Context
import com.example.data.model.PlantCatalogEntry
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlantCatalogLoader(private val context: Context) {

    @Volatile
    private var cachedPlants: List<PlantCatalogEntry>? = null

    suspend fun loadCatalog(): List<PlantCatalogEntry> {
        cachedPlants?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedPlants?.let { return@withContext it }
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            val type = Types.newParameterizedType(List::class.java, PlantCatalogEntry::class.java)
            val adapter = moshi.adapter<List<PlantCatalogEntry>>(type)
            val json = context.assets.open("indian_plants.json").bufferedReader().use { it.readText() }
            val parsed = adapter.fromJson(json).orEmpty()
            cachedPlants = parsed
            parsed
        }
    }
}
