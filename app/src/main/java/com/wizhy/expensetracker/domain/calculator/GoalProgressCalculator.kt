package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.GoalEntity
import kotlin.math.roundToInt

enum class GoalScheduleStatus {
    COMPLETED,
    ON_TRACK,
    BEHIND,
}

data class GoalProgress(
    val goal: GoalEntity,
    val progressFraction: Float,
    val percentComplete: Int,
    val remainingMinor: Long,
    val status: GoalScheduleStatus,
    val scheduleMessage: String,
    val behindPercent: Int,
)

object GoalProgressCalculator {

    fun evaluate(
        goal: GoalEntity,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): GoalProgress {
        val target = goal.targetAmountMinor.coerceAtLeast(1L)
        val saved = goal.savedAmountMinor.coerceAtLeast(0L)
        val rawFraction = saved.toFloat() / target.toFloat()
        val clampedFraction = rawFraction.coerceIn(0f, 1f)
        val percent = (clampedFraction * 100f).roundToInt()
        val remaining = (target - saved).coerceAtLeast(0L)

        if (saved >= target) {
            return GoalProgress(
                goal = goal,
                progressFraction = 1f,
                percentComplete = 100,
                remainingMinor = 0L,
                status = GoalScheduleStatus.COMPLETED,
                scheduleMessage = "Goal reached! Great discipline.",
                behindPercent = 0,
            )
        }

        val targetDate = goal.targetDateEpochMs
        if (targetDate == null || targetDate <= goal.createdAtEpochMs) {
            return GoalProgress(
                goal = goal,
                progressFraction = clampedFraction,
                percentComplete = percent,
                remainingMinor = remaining,
                status = GoalScheduleStatus.ON_TRACK,
                scheduleMessage = if (percent >= 50) {
                    "You're $percent% there — keep going!"
                } else {
                    "Steady progress toward your goal."
                },
                behindPercent = 0,
            )
        }

        val totalSpan = (targetDate - goal.createdAtEpochMs).coerceAtLeast(1L).toFloat()
        val elapsed = (nowEpochMs - goal.createdAtEpochMs).coerceIn(0L, targetDate - goal.createdAtEpochMs).toFloat()
        val expectedFraction = (elapsed / totalSpan).coerceIn(0f, 1f)
        val gapPercent = ((expectedFraction - clampedFraction) * 100f).roundToInt()

        return if (gapPercent >= 10) {
            GoalProgress(
                goal = goal,
                progressFraction = clampedFraction,
                percentComplete = percent,
                remainingMinor = remaining,
                status = GoalScheduleStatus.BEHIND,
                scheduleMessage = "You're $gapPercent% behind schedule and off target.",
                behindPercent = gapPercent,
            )
        } else {
            GoalProgress(
                goal = goal,
                progressFraction = clampedFraction,
                percentComplete = percent,
                remainingMinor = remaining,
                status = GoalScheduleStatus.ON_TRACK,
                scheduleMessage = "You're on track to reach your goal!",
                behindPercent = 0,
            )
        }
    }
}
