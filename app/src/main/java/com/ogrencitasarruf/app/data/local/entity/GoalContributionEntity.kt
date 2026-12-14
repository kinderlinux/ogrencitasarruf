package com.ogrencitasarruf.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goal_contributions",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goal_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["goal_id"])]
)
data class GoalContributionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "goal_id") val goalId: String,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long, // positive add, negative withdraw
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    val note: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
