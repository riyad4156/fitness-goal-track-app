package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    @Query("SELECT * FROM fitness_goals ORDER BY targetDate ASC")
    fun getAllGoals(): Flow<List<FitnessGoal>>

    @Query("SELECT * FROM fitness_goals WHERE id = :id")
    suspend fun getGoalById(id: Int): FitnessGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: FitnessGoal): Long

    @Update
    suspend fun updateGoal(goal: FitnessGoal)

    @Delete
    suspend fun deleteGoal(goal: FitnessGoal)

    @Query("SELECT * FROM progress_logs WHERE goalId = :goalId ORDER BY date DESC")
    fun getLogsForGoal(goalId: Int): Flow<List<ProgressLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ProgressLog): Long

    @Delete
    suspend fun deleteLog(log: ProgressLog)
    
    @Query("DELETE FROM progress_logs WHERE goalId = :goalId")
    suspend fun deleteLogsForGoal(goalId: Int)
}
