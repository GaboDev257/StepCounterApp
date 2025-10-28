package com.example.stepcounter.data

import android.content.Context
import com.example.stepcounter.data.dao.StepDao
import com.example.stepcounter.data.database.StepDatabase
import com.example.stepcounter.data.entity.StepEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StepRepository(private val stepDao: StepDao) {

    suspend fun insertStep(step: StepEntry) {
        withContext(Dispatchers.IO) {
            stepDao.insertStep(step)
        }
    }

    suspend fun getStepsForDate(date: String): StepEntry? {
        return withContext(Dispatchers.IO) {
            stepDao.getStepsForDate(date)
        }
    }

    suspend fun getAllSteps(): List<StepEntry> {
        return withContext(Dispatchers.IO) {
            stepDao.getAllSteps()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: StepRepository? = null

        fun getInstance(context: Context): StepRepository {
            return INSTANCE ?: synchronized(this) {
                val database = StepDatabase.getDatabase(context)
                val instance = StepRepository(database.stepDao())
                INSTANCE = instance
                instance
            }
        }
    }
}
