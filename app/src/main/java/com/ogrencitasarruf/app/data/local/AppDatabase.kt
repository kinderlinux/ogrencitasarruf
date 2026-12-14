package com.ogrencitasarruf.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ogrencitasarruf.app.data.local.dao.CategoryDao
import com.ogrencitasarruf.app.data.local.dao.EducationCardDao
import com.ogrencitasarruf.app.data.local.dao.GoalDao
import com.ogrencitasarruf.app.data.local.dao.ProfileDao
import com.ogrencitasarruf.app.data.local.dao.RecurringRuleDao
import com.ogrencitasarruf.app.data.local.dao.SimulationDao
import com.ogrencitasarruf.app.data.local.dao.TransactionDao
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import com.ogrencitasarruf.app.data.local.entity.GoalContributionEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.ProfileEntity
import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationRunEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationScenarioEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        ProfileEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringRuleEntity::class,
        GoalEntity::class,
        GoalContributionEntity::class,
        EducationCardEntity::class,
        SimulationScenarioEntity::class,
        SimulationRunEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun goalDao(): GoalDao
    abstract fun educationCardDao(): EducationCardDao
    abstract fun simulationDao(): SimulationDao
}
