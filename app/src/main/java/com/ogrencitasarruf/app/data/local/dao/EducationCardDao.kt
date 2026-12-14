package com.ogrencitasarruf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EducationCardDao {
    @Query("SELECT * FROM education_cards ORDER BY sort_order ASC")
    fun observeAll(): Flow<List<EducationCardEntity>>

    @Query("SELECT * FROM education_cards WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EducationCardEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(cards: List<EducationCardEntity>)

    @Query("UPDATE education_cards SET is_read = :isRead WHERE id = :id")
    suspend fun markRead(id: String, isRead: Boolean)
}
