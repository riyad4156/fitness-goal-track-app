package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FitnessRepository(private val fitnessDao: FitnessDao) {
    val allGoals: Flow<List<FitnessGoal>> = fitnessDao.getAllGoals()

    fun getLogsForGoal(goalId: Int): Flow<List<ProgressLog>> {
        return fitnessDao.getLogsForGoal(goalId)
    }

    suspend fun insertGoal(goal: FitnessGoal): Long {
        return fitnessDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: FitnessGoal) {
        fitnessDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: FitnessGoal) {
        fitnessDao.deleteLogsForGoal(goal.id)
        fitnessDao.deleteGoal(goal)
    }

    suspend fun addLog(log: ProgressLog) {
        // Insert log
        fitnessDao.insertLog(log)
        // Refresh goal progress
        recalculateProgress(log.goalId)
    }

    suspend fun deleteLog(log: ProgressLog) {
        // Delete log
        fitnessDao.deleteLog(log)
        // Refresh goal progress
        recalculateProgress(log.goalId)
    }

    private suspend fun recalculateProgress(goalId: Int) {
        val goal = fitnessDao.getGoalById(goalId) ?: return
        // Get all logs for this goal
        val logs = fitnessDao.getLogsForGoal(goalId).first()
        
        val newValue: Double
        if (goal.category == "Weight") {
            // For weight, it's the latest logged value itself, or 0.0 if empty
            newValue = logs.firstOrNull()?.value ?: 0.0
        } else {
            // For others, sum of all logged values
            newValue = logs.sumOf { it.value }
        }

        // Determine if goal is completed
        val isCompleted = if (goal.category == "Weight") {
            if (logs.isEmpty()) false
            else {
                // Get oldest log to decide if we are losing or gaining weight
                val oldestLogVal = logs.last().value
                if (goal.targetValue <= oldestLogVal) {
                    // Weight loss
                    newValue <= goal.targetValue && newValue > 0.0
                } else {
                    // Weight gain
                    newValue >= goal.targetValue
                }
            }
        } else {
            newValue >= goal.targetValue
        }

        fitnessDao.updateGoal(
            goal.copy(
                currentValue = newValue,
                isCompleted = isCompleted
            )
        )
    }
}
