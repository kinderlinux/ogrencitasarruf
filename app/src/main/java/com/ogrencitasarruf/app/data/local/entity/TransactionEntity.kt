package com.ogrencitasarruf.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["occurred_at"]),
        Index(value = ["category_id"]),
        Index(value = ["type"])
    ]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String, // "income" | "expense"
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "category_id") val categoryId: String,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    val note: String? = null,
    val source: String = "manual", // "manual" | "recurring_allowance"
    @ColumnInfo(name = "related_goal_id") val relatedGoalId: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
