package com.ogrencitasarruf.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_rules")
data class RecurringRuleEntity(
    @PrimaryKey val id: String,
    val type: String = "income",
    val title: String,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "category_id") val categoryId: String,
    val period: String, // "weekly" | "monthly"
    @ColumnInfo(name = "day_of_week") val dayOfWeek: Int? = null, // 1..7 (ISO-8601 Monday..Sunday)
    @ColumnInfo(name = "day_of_month") val dayOfMonth: Int? = null, // 1..31
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "last_generated_at") val lastGeneratedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
