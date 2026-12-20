package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.GoalEntity
import com.wizhy.expensetracker.domain.calculator.GoalProgressCalculator
import com.wizhy.expensetracker.domain.calculator.GoalScheduleStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalProgressCalculatorTest {

    @Test
    fun completedGoalReturns100PercentAndZeroRemaining() {
        val goal = GoalEntity(
            id = 1L,
            name = "Emergency Fund",
            targetAmountMinor = 100_000L,
            savedAmountMinor = 120_000L,
            currencyCode = "INR",
        )
        val progress = GoalProgressCalculator.evaluate(goal)
        assertEquals(100, progress.percentComplete)
        assertEquals(0L, progress.remainingMinor)
        assertEquals(GoalScheduleStatus.COMPLETED, progress.status)
    }

    @Test
    fun behindScheduleGoalFlagsWarning() {
        val start = 1_000_000_000_000L
        val end = start + 100_000_000_000L
        val now = start + 60_000_000_000L // 60% time elapsed
        val goal = GoalEntity(
            id = 2L,
            name = "House by the Sea",
            targetAmountMinor = 100_000L,
            savedAmountMinor = 30_000L, // 30% saved -> 30% behind
            currencyCode = "USD",
            createdAtEpochMs = start,
            targetDateEpochMs = end,
        )
        val progress = GoalProgressCalculator.evaluate(goal, nowEpochMs = now)
        assertEquals(GoalScheduleStatus.BEHIND, progress.status)
        assertEquals(30, progress.behindPercent)
        assertEquals(70_000L, progress.remainingMinor)
        assertTrue(progress.scheduleMessage.contains("30% behind schedule"))
    }
}
