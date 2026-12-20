package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.GoalDao
import com.wizhy.expensetracker.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

class GoalRepository(
    private val goalDao: GoalDao,
) {
    fun observeActive(): Flow<List<GoalEntity>> = goalDao.observeActive()

    fun observeAll(): Flow<List<GoalEntity>> = goalDao.observeAll()

    suspend fun getById(id: Long): GoalEntity? = goalDao.getById(id)

    suspend fun createGoal(
        name: String,
        targetAmountMinor: Long,
        savedAmountMinor: Long,
        currencyCode: String,
        iconName: String = "savings",
        colorHex: Long = 0xFFF97316,
        targetDateEpochMs: Long? = null,
    ): Result<Long> = runCatching {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Goal name cannot be empty." }
        require(targetAmountMinor > 0L) { "Target amount must be greater than zero." }
        require(savedAmountMinor >= 0L) { "Saved amount cannot be negative." }
        val now = System.currentTimeMillis()
        goalDao.insert(
            GoalEntity(
                name = trimmed,
                targetAmountMinor = targetAmountMinor,
                savedAmountMinor = savedAmountMinor,
                currencyCode = currencyCode.uppercase(),
                iconName = iconName,
                colorHex = colorHex,
                targetDateEpochMs = targetDateEpochMs,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
    }

    suspend fun addContribution(goalId: Long, deltaMinor: Long): Result<Unit> = runCatching {
        require(deltaMinor > 0L) { "Contribution must be greater than zero." }
        val existing = goalDao.getById(goalId) ?: error("Goal not found.")
        goalDao.update(
            existing.copy(
                savedAmountMinor = (existing.savedAmountMinor + deltaMinor).coerceAtLeast(0L),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun updateGoal(goal: GoalEntity): Result<Unit> = runCatching {
        require(goal.name.trim().isNotEmpty()) { "Goal name cannot be empty." }
        require(goal.targetAmountMinor > 0L) { "Target amount must be greater than zero." }
        require(goal.savedAmountMinor >= 0L) { "Saved amount cannot be negative." }
        goalDao.update(goal.copy(name = goal.name.trim(), updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteGoal(id: Long) {
        goalDao.deleteById(id)
    }
}
