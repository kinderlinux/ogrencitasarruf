package com.ogrencitasarruf.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simulation_runs")
data class SimulationRunEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "scenario_id") val scenarioId: String,
    @ColumnInfo(name = "start_amount_minor") val startAmountMinor: Long,
    @ColumnInfo(name = "monthly_amount_minor") val monthlyAmountMinor: Long,
    val months: Int,
    @ColumnInfo(name = "result_amount_minor") val resultAmountMinor: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
