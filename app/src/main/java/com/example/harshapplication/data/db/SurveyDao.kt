package com.example.harshapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface SurveyDao {

    @Query("SELECT * FROM surveys")
    suspend fun getAllSurveys(): List<SurveyEntity>

    @Query("SELECT * FROM surveys WHERE syncStatus = :syncStatus")
    suspend fun getSurveysBySyncStatus(syncStatus: String): List<SurveyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(survey: SurveyEntity)

    @Update
    suspend fun update(survey: SurveyEntity)
}
