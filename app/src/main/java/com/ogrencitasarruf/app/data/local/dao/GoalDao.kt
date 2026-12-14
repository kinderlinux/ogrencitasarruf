package com.ogrencitasarruf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ogrencitasarruf.app.data.local.entity.GoalContributionEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE is_active = 1 ORDER BY completed_at IS NOT NULL ASC, created_at DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    fun observeGoal(id: String): Flow<GoalEntity?>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getGoal(id: String): GoalEntity?

    @Query("SELECT * FROM goal_contributions WHERE goal_id = :goalId ORDER BY occurred_at DESC, created_at DESC")
    fun observeContributions(goalId: String): Flow<List<GoalContributionEntity>>

    @Query("SELECT COALESCE(SUM(amount_minor), 0) FROM goal_contributions WHERE goal_id = :goalId")
    suspend fun sumContributions(goalId: String): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: GoalContributionEntity)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoal(goalId: String)

    @Transaction
    suspend fun addContributionAndSync(contribution: GoalContributionEntity) {
        insertContribution(contribution)
        val goal = getGoal(contribution.goalId) ?: return
        val total = sumContributions(contribution.goalId).coerceAtLeast(0L)
        val completedAt = if (total >= goal.targetAmountMinor) {
            goal.completedAt ?: System.currentTimeMillis()
        } else {
            null
        }
        upsertGoal(goal.copy(savedAmountMinor = total, completedAt = completedAt))
    }
}
