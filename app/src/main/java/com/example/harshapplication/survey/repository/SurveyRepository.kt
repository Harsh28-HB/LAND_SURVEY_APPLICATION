package com.example.harshapplication.survey.repository

import android.content.Context
import com.example.harshapplication.survey.data.database.AppDatabase
import com.example.harshapplication.survey.data.entity.SurveyEntity

class SurveyRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).surveyDao()

    fun saveSurvey(survey: SurveyEntity) {
        dao.insertSurvey(survey)
    }

    fun fetchAllSurveys(): List<SurveyEntity> {
        return dao.getAllSurveys()
    }

    fun fetchPendingSurveys(): List<SurveyEntity> {
        return dao.getPendingSurveys()
    }

    fun updateSurvey(survey: SurveyEntity) {
        dao.updateSurvey(survey)
    }
    
    fun getTotalCount(): Int {
        return dao.getTotalCount()
    }
    
    fun getCompletedCount(): Int {
        return dao.getCompletedCount()
    }
    
    fun getPendingSyncCount(): Int {
        return dao.getPendingSyncCount()
    }
    
    fun getFailedSyncCount(): Int {
        return dao.getFailedSyncCount()
    }
    
    fun getRecentSurveys(): List<SurveyEntity> {
        return dao.getRecentSurveys()
    }
}
