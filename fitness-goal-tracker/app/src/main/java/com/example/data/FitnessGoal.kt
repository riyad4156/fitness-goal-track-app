package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_goals")
data class FitnessGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Cardio", "Strength", "Weight", "Activity"
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val unit: String, // "km", "reps", "kg", "mins"
    val startDate: Long = System.currentTimeMillis(),
    val targetDate: Long,
    val isCompleted: Boolean = false
)
