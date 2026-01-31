package com.example.harshapplication.dataview

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.harshapplication.data.AppDatabase
import com.example.harshapplication.data.SurveyEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DataViewViewModel(application: Application) : AndroidViewModel(application) {

    private val surveyDao = AppDatabase.getDatabase(application).surveyDao()

    private val _surveys = MutableStateFlow<List<SurveyEntity>>(emptyList())
    val surveys: StateFlow<List<SurveyEntity>> = _surveys

    fun loadSurveys() {
        viewModelScope.launch {
            _surveys.value = surveyDao.getAllSurveys()
        }
    }
}
