package com.example.harshapplication.survey.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.harshapplication.survey.data.entity.SurveyEntity

@Dao
interface SurveyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSurvey(survey: SurveyEntity)

    @Query("SELECT * FROM surveys")
    fun getAllSurveys(): List<SurveyEntity>

    @Query("SELECT * FROM surveys WHERE syncStatus != 'SYNCED'")
    fun getPendingSurveys(): List<SurveyEntity>

    @Update
    fun updateSurvey(survey: SurveyEntity)
    
    @Query("SELECT COUNT(*) FROM surveys")
    fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM surveys WHERE status = 'COMPLETED'")
    fun getCompletedCount(): Int

    @Query("SELECT COUNT(*) FROM surveys WHERE syncStatus = 'PENDING'")
    fun getPendingSyncCount(): Int

    @Query("SELECT COUNT(*) FROM surveys WHERE syncStatus = 'FAILED'")
    fun getFailedSyncCount(): Int

    @Query("SELECT * FROM surveys ORDER BY completedAt DESC LIMIT 3")
    fun getRecentSurveys(): List<SurveyEntity>
}
