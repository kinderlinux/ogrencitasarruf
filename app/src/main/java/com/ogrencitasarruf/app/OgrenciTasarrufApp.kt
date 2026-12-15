package com.ogrencitasarruf.app

import android.app.Application
import androidx.room.Room
import com.ogrencitasarruf.app.data.datastore.PreferencesManager
import com.ogrencitasarruf.app.data.local.AppDatabase
import com.ogrencitasarruf.app.data.local.MIGRATION_1_2
import com.ogrencitasarruf.app.data.local.MIGRATION_1_3
import com.ogrencitasarruf.app.data.local.MIGRATION_2_3
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.data.seed.SeedLoader

class AppContainer(application: Application) {
    val database: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "ogrenci_tasarruf.db"
    )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3)
        .build()

    val preferencesManager = PreferencesManager(application)
    val seedLoader = SeedLoader(application, database)
    val repository = DefterRepository(database, preferencesManager, seedLoader)
}

class OgrenciTasarrufApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
