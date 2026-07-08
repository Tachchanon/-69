package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_records")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val score: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Long,
    val mathScore: Int,
    val thaiScore: Int,
    val englishScore: Int,
    val lawScore: Int,
    val itScore: Int,
    val socialScore: Int,
    val timestamp: Long = System.currentTimeMillis()
)
