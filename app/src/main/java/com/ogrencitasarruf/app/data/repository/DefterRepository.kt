package com.ogrencitasarruf.app.data.repository

import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.CardDensity
import com.ogrencitasarruf.app.data.datastore.ChartPaletteOption
import com.ogrencitasarruf.app.data.datastore.FontSizeOption
import com.ogrencitasarruf.app.data.datastore.PreferencesManager
import com.ogrencitasarruf.app.data.datastore.ThemeMode
import com.ogrencitasarruf.app.data.datastore.UserPreferences
import com.ogrencitasarruf.app.data.local.AppDatabase
import com.ogrencitasarruf.app.data.local.entity.CategoryEntity
import com.ogrencitasarruf.app.data.local.entity.EducationCardEntity
import com.ogrencitasarruf.app.data.local.entity.GoalContributionEntity
import com.ogrencitasarruf.app.data.local.entity.GoalEntity
import com.ogrencitasarruf.app.data.local.entity.ProfileEntity
import com.ogrencitasarruf.app.data.local.entity.RecurringRuleEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationRunEntity
import com.ogrencitasarruf.app.data.local.entity.SimulationScenarioEntity
import com.ogrencitasarruf.app.data.local.entity.TransactionEntity
import com.ogrencitasarruf.app.data.seed.SeedLoader
import com.ogrencitasarruf.app.domain.usecase.AllowanceDueCalculator
import com.ogrencitasarruf.app.domain.usecase.DueAllowancePeriod
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class DefterRepository(
    private val db: AppDatabase,
    private val prefs: PreferencesManager,
    private val seedLoader: SeedLoader
) {
    val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    suspend fun ensureSeeded() {
        seedLoader.ensureSeeded()
        prefs.markSeedLoaded()
    }

    // Profile & Onboarding
    fun observeProfile(): Flow<ProfileEntity?> = db.profileDao().observeProfile()

    suspend fun getProfile(): ProfileEntity? = db.profileDao().getProfile()

    suspend fun saveProfile(displayName: String?, onboardingCompleted: Boolean) {
        val existing = db.profileDao().getProfile()
        val now = System.currentTimeMillis()
        val profile = ProfileEntity(
            id = existing?.id ?: "default_profile",
            displayName = displayName?.trim()?.takeIf { it.isNotEmpty() },
            currency = "TRY",
            onboardingCompleted = onboardingCompleted,
            createdAt = existing?.createdAt ?: now
        )
        db.profileDao().upsert(profile)
    }

    // Theme & Security Preferences
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setAccentColor(color: AccentColor) = prefs.setAccentColor(color)
    suspend fun setFontSizeOption(option: FontSizeOption) = prefs.setFontSizeOption(option)
    suspend fun setCardDensity(density: CardDensity) = prefs.setCardDensity(density)
    suspend fun setChartPaletteOption(palette: ChartPaletteOption) = prefs.setChartPaletteOption(palette)
    suspend fun setDashboardCardVisibility(
        recent: Boolean? = null,
        goal: Boolean? = null,
        tip: Boolean? = null,
        chart: Boolean? = null
    ) = prefs.setDashboardCardVisibility(recent = recent, goal = goal, tip = tip, chart = chart)
    suspend fun setAppLock(enabled: Boolean, pin: String?, biometricEnabled: Boolean) =
        prefs.setAppLock(enabled, pin, biometricEnabled)
    suspend fun clearAppLock() = prefs.clearAppLock()
    fun verifyPin(pin: String, storedHash: String?): Boolean = prefs.verifyPin(pin, storedHash)

    // Categories
    fun observeActiveCategories(): Flow<List<CategoryEntity>> = db.categoryDao().observeActiveCategories()
    fun observeAllCategories(): Flow<List<CategoryEntity>> = db.categoryDao().observeAllCategories()

    suspend fun addCustomCategory(name: String, type: String, iconKey: String, colorKey: String) {
        val cat = CategoryEntity(
            id = "cat_custom_${UUID.randomUUID()}",
            name = name.trim(),
            type = type,
            iconKey = iconKey,
            colorKey = colorKey,
            isDefault = false,
            isActive = true,
            sortOrder = 100
        )
        db.categoryDao().upsert(cat)
    }

    suspend fun updateCategory(category: CategoryEntity) {
        db.categoryDao().update(category)
    }

    suspend fun setCategoryActive(id: String, isActive: Boolean) {
        db.categoryDao().setActive(id, isActive)
    }

    // Transactions
    fun observeAllTransactions(): Flow<List<TransactionEntity>> = db.transactionDao().observeAll()
    fun observeRecentTransactions(limit: Int): Flow<List<TransactionEntity>> = db.transactionDao().observeRecent(limit)
    fun observeTotalBalanceMinor(): Flow<Long> = db.transactionDao().observeTotalBalanceMinor()
    suspend fun getTransactionById(id: String): TransactionEntity? = db.transactionDao().getById(id)

    suspend fun saveTransaction(
        id: String?,
        type: String,
        amountMinor: Long,
        categoryId: String,
        occurredAt: Long,
        note: String?,
        source: String = "manual"
    ) {
        require(amountMinor > 0L) { "Tutar 0'dan büyük olmalıdır." }
        val now = System.currentTimeMillis()
        val existing = id?.let { db.transactionDao().getById(it) }
        val entity = TransactionEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            type = type,
            amountMinor = amountMinor,
            categoryId = categoryId,
            occurredAt = occurredAt,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            source = existing?.source ?: source,
            relatedGoalId = existing?.relatedGoalId,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        db.transactionDao().upsert(entity)
    }

    suspend fun deleteTransaction(id: String) {
        db.transactionDao().deleteById(id)
    }

    // Recurring Allowance
    fun observeActiveAllowanceRule(): Flow<RecurringRuleEntity?> = db.recurringRuleDao().observeActiveRule()

    suspend fun saveAllowanceRule(
        enabled: Boolean,
        amountMinor: Long,
        period: String,
        dayOfWeek: Int?,
        dayOfMonth: Int?
    ) {
        val existing = db.recurringRuleDao().getAnyRule()
        val now = System.currentTimeMillis()
        val rule = RecurringRuleEntity(
            id = existing?.id ?: "default_allowance",
            type = "income",
            title = if (period == "weekly") "Haftalık harçlık" else "Aylık harçlık",
            amountMinor = amountMinor.coerceAtLeast(0L),
            categoryId = "cat_inc_allowance",
            period = period,
            dayOfWeek = if (period == "weekly") (dayOfWeek ?: 1) else null,
            dayOfMonth = if (period == "monthly") (dayOfMonth ?: 1) else null,
            isActive = enabled && amountMinor > 0L,
            lastGeneratedAt = existing?.lastGeneratedAt,
            createdAt = existing?.createdAt ?: now
        )
        db.recurringRuleDao().upsert(rule)
    }

    suspend fun checkDueAllowances(): List<DueAllowancePeriod> {
        val rule = db.recurringRuleDao().getActiveRule() ?: return emptyList()
        return AllowanceDueCalculator.findDuePeriods(rule)
    }

    suspend fun confirmDueAllowances(periods: List<DueAllowancePeriod>) {
        val rule = db.recurringRuleDao().getActiveRule() ?: return
        if (periods.isEmpty()) {
            // User skipped; advance lastGeneratedAt to today so we don't re-ask for skipped periods
            db.recurringRuleDao().updateLastGenerated(rule.id, System.currentTimeMillis())
            return
        }
        val sorted = periods.sortedBy { it.dateMillis }
        for (period in sorted) {
            saveTransaction(
                id = null,
                type = "income",
                amountMinor = period.amountMinor,
                categoryId = rule.categoryId,
                occurredAt = period.dateMillis,
                note = "${rule.title} (${period.label})",
                source = "recurring_allowance"
            )
        }
        db.recurringRuleDao().updateLastGenerated(rule.id, sorted.last().dateMillis)
    }

    // Goals
    fun observeGoals(): Flow<List<GoalEntity>> = db.goalDao().observeGoals()
    fun observeGoal(id: String): Flow<GoalEntity?> = db.goalDao().observeGoal(id)
    fun observeGoalContributions(goalId: String): Flow<List<GoalContributionEntity>> =
        db.goalDao().observeContributions(goalId)

    suspend fun createGoal(name: String, targetAmountMinor: Long, targetDate: Long?) {
        require(targetAmountMinor > 0L)
        val goal = GoalEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            targetAmountMinor = targetAmountMinor,
            savedAmountMinor = 0L,
            targetDate = targetDate,
            isActive = true,
            createdAt = System.currentTimeMillis(),
            completedAt = null
        )
        db.goalDao().upsertGoal(goal)
    }

    suspend fun addGoalContribution(goalId: String, amountMinor: Long, note: String?) {
        val now = System.currentTimeMillis()
        val contribution = GoalContributionEntity(
            id = UUID.randomUUID().toString(),
            goalId = goalId,
            amountMinor = amountMinor,
            occurredAt = now,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            createdAt = now
        )
        db.goalDao().addContributionAndSync(contribution)
    }

    suspend fun deleteGoal(goalId: String) {
        db.goalDao().deleteGoal(goalId)
    }

    // Education Cards
    fun observeEducationCards(): Flow<List<EducationCardEntity>> = db.educationCardDao().observeAll()
    suspend fun getEducationCard(id: String): EducationCardEntity? = db.educationCardDao().getById(id)
    suspend fun markEducationRead(id: String, isRead: Boolean = true) =
        db.educationCardDao().markRead(id, isRead)

    // Simulation
    fun observeScenarios(): Flow<List<SimulationScenarioEntity>> = db.simulationDao().observeScenarios()
    fun observeRecentSimulationRuns(): Flow<List<SimulationRunEntity>> = db.simulationDao().observeRecentRuns()

    suspend fun recordSimulationRun(
        scenarioId: String,
        startMinor: Long,
        monthlyMinor: Long,
        months: Int,
        resultMinor: Long
    ) {
        db.simulationDao().insertRun(
            SimulationRunEntity(
                id = UUID.randomUUID().toString(),
                scenarioId = scenarioId,
                startAmountMinor = startMinor,
                monthlyAmountMinor = monthlyMinor,
                months = months,
                resultAmountMinor = resultMinor,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}
