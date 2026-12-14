package com.ogrencitasarruf.app.data.seed

import android.content.Context
import com.ogrencitasarruf.app.data.local.AppDatabase
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationScenarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SeedCategory(
    val id: String,
    val name: String,
    val type: String,
    val iconKey: String,
    val colorKey: String,
    val sortOrder: Int
)

@Serializable
data class SeedEducationCard(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val tip: String,
    val category: String,
    val sortOrder: Int
)

@Serializable
data class SeedSimulationScenario(
    val id: String,
    val name: String,
    val description: String,
    val annualRateBp: Int,
    val note: String
)

@Serializable
data class SeedTipRule(
    val id: String,
    val title: String,
    val template: String,
    val category: String
)

class SeedLoader(
    private val context: Context,
    private val database: AppDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val categoriesJson = context.assets.open("seed/categories.json").bufferedReader().use { it.readText() }
        val seedCategories = json.decodeFromString<List<SeedCategory>>(categoriesJson)
        database.categoryDao().insertAllIgnore(
            seedCategories.map {
                CategoryEntity(
                    id = it.id,
                    name = it.name,
                    type = it.type,
                    iconKey = it.iconKey,
                    colorKey = it.colorKey,
                    isDefault = true,
                    isActive = true,
                    sortOrder = it.sortOrder
                )
            }
        )

        val eduJson = context.assets.open("seed/education_cards.json").bufferedReader().use { it.readText() }
        val seedEdu = json.decodeFromString<List<SeedEducationCard>>(eduJson)
        database.educationCardDao().insertAllIgnore(
            seedEdu.map {
                EducationCardEntity(
                    id = it.id,
                    title = it.title,
                    summary = it.summary,
                    body = it.body,
                    tip = it.tip,
                    category = it.category,
                    sortOrder = it.sortOrder,
                    isRead = false
                )
            }
        )

        val simJson = context.assets.open("seed/simulation_scenarios.json").bufferedReader().use { it.readText() }
        val seedSim = json.decodeFromString<List<SeedSimulationScenario>>(simJson)
        database.simulationDao().insertScenariosIgnore(
            seedSim.map {
                SimulationScenarioEntity(
                    id = it.id,
                    name = it.name,
                    description = it.description,
                    annualRateBp = it.annualRateBp,
                    note = it.note
                )
            }
        )
    }

    suspend fun loadTipRules(): List<SeedTipRule> = withContext(Dispatchers.IO) {
        val tipsJson = context.assets.open("seed/tips_rules.json").bufferedReader().use { it.readText() }
        json.decodeFromString(tipsJson)
    }
}
