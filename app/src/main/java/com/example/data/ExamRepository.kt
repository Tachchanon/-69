package com.example.data

import kotlinx.coroutines.flow.Flow

class ExamRepository(private val examDao: ExamDao) {
    val allRecords: Flow<List<ExamEntity>> = examDao.getAllRecords()

    suspend fun insertRecord(record: ExamEntity) {
        examDao.insertRecord(record)
    }

    suspend fun clearHistory() {
        examDao.clearHistory()
    }
}
