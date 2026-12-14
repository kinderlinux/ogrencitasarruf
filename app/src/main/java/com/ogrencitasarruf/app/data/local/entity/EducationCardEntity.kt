package com.ogrencitasarruf.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "education_cards")
data class EducationCardEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val tip: String,
    val category: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "is_read") val isRead: Boolean = false
)
