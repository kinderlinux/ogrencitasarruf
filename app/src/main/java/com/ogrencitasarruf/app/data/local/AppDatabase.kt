package com.ogrencitasarruf.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ogrencitasarruf.app.data.local.dao.CategoryDao
import com.ogrencitasarruf.app.data.local.dao.EducationCardDao
import com.ogrencitasarruf.app.data.local.dao.GoalDao
import com.ogrencitasarruf.app.data.local.dao.ProfileDao
import com.ogrencitasarruf.app.data.local.dao.RecurringRuleDao
import com.ogrencitasarruf.app.data.local.dao.TransactionDao
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import com.ogrencitasarruf.app.data.local.entity.GoalContributionEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.ProfileEntity
import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // v1 -> v2 migration
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS simulation_scenarios")
        db.execSQL("DROP TABLE IF EXISTS simulation_runs")
    }
}

val MIGRATION_1_3 = object : Migration(1, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS simulation_scenarios")
        db.execSQL("DROP TABLE IF EXISTS simulation_runs")
    }
}

@Database(
    entities = [
        ProfileEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringRuleEntity::class,
        GoalEntity::class,
        GoalContributionEntity::class,
        EducationCardEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun goalDao(): GoalDao
    abstract fun educationCardDao(): EducationCardDao
}
