package com.ogrencitasarruf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringRuleDao {
    @Query("SELECT * FROM recurring_rules WHERE is_active = 1 LIMIT 1")
    fun observeActiveRule(): Flow<RecurringRuleEntity?>

    @Query("SELECT * FROM recurring_rules WHERE is_active = 1 LIMIT 1")
    suspend fun getActiveRule(): RecurringRuleEntity?

    @Query("SELECT * FROM recurring_rules LIMIT 1")
    suspend fun getAnyRule(): RecurringRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: RecurringRuleEntity)

    @Query("UPDATE recurring_rules SET last_generated_at = :timestamp WHERE id = :id")
    suspend fun updateLastGenerated(id: String, timestamp: Long)

    @Query("UPDATE recurring_rules SET is_active = :isActive WHERE id = :id")
    suspend fun setActive(id: String, isActive: Boolean)
}
