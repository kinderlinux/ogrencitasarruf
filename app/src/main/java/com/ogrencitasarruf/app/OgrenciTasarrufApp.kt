package com.ogrencitasarruf.app

import android.app.Application
import androidx.room.Room
import com.ogrencitasarruf.app.data.datastore.PreferencesManager
import com.ogrencitasarruf.app.data.local.AppDatabase
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.data.seed.SeedLoader

class AppContainer(application: Application) {
    val database: AppDatabase = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "ogrenci_tasarruf.db"
    ).build()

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
