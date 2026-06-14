package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_logs")
data class ProgressLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int, // foreign key relation
    val value: Double,
    val date: Long = System.currentTimeMillis(),
    val notes: String
)
