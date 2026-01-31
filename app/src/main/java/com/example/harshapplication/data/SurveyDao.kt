package com.example.harshapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SurveyDao {
    @Insert
    suspend fun insert(survey: SurveyEntity)

    @Query("SELECT * FROM surveys ORDER BY completedAt DESC")
    suspend fun getAllSurveys(): List<SurveyEntity>
}
