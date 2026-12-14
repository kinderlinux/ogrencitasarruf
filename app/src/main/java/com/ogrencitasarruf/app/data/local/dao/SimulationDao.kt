package com.ogrencitasarruf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ogrencitasarruf.app.data.local.entity.SimulationRunEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationScenarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {
    @Query("SELECT * FROM simulation_scenarios ORDER BY annual_rate_bp ASC")
    fun observeScenarios(): Flow<List<SimulationScenarioEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScenariosIgnore(scenarios: List<SimulationScenarioEntity>)

    @Query("SELECT * FROM simulation_runs ORDER BY created_at DESC LIMIT 10")
    fun observeRecentRuns(): Flow<List<SimulationRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: SimulationRunEntity)
}
