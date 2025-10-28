package com.example.stepcounter.data.dao

import androidx.room.*
import com.example.stepcounter.data.entity.StepEntry

@Dao
interface StepDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(stepEntry: StepEntry)

    @Update
    suspend fun updateStep(stepEntry: StepEntry)

    @Query("SELECT * FROM steps WHERE date = :date LIMIT 1")
    suspend fun getStepsForDate(date: String): StepEntry?

    @Query("SELECT * FROM steps ORDER BY date DESC")
    suspend fun getAllSteps(): List<StepEntry>
}
