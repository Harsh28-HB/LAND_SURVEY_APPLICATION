package com.example.harshapplication.datasync

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.harshapplication.survey.data.entity.SurveyEntity
import com.example.harshapplication.survey.repository.SurveyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DataSyncViewModel(application: Application) : AndroidViewModel(application) {

    private val surveyRepository = SurveyRepository(application)

    private val _surveys = MutableStateFlow<List<SurveyEntity>>(emptyList())
    val surveys = _surveys.asStateFlow()

    private val _showNoInternetToast = MutableStateFlow(false)
    val showNoInternetToast = _showNoInternetToast.asStateFlow()

    private val _syncAllCompleted = MutableStateFlow(false)
    val syncAllCompleted = _syncAllCompleted.asStateFlow()

    private val _noPendingSurveysToast = MutableStateFlow(false)
    val noPendingSurveysToast = _noPendingSurveysToast.asStateFlow()

    init {
        loadSurveys()
    }

    fun loadSurveys() {
        viewModelScope.launch {
            _surveys.value = surveyRepository.fetchAllSurveys()
        }
    }

    fun onSyncAll() {
        if (!isNetworkAvailable()) {
            _showNoInternetToast.value = true
            return
        }

        viewModelScope.launch {
            val pendingSurveys = surveyRepository.fetchPendingSurveys()
            if (pendingSurveys.isEmpty()) {
                _noPendingSurveysToast.value = true
            } else {
                pendingSurveys.forEach { survey ->
                    syncSurvey(survey)
                }
                _syncAllCompleted.value = true
            }
        }
    }

    fun onSyncSurvey(survey: SurveyEntity) {
        if (!isNetworkAvailable()) {
            _showNoInternetToast.value = true
            return
        }
        viewModelScope.launch {
            syncSurvey(survey)
        }
    }

    private suspend fun syncSurvey(survey: SurveyEntity) {
        updateSurveyStatus(survey, "SYNCING")
        delay(2000) // Simulate network delay
        val isSuccess = Math.random() > 0.2 // 80% success rate
        if (isSuccess) {
            updateSurveyStatus(survey, "SYNCED")
        } else {
            updateSurveyStatus(survey, "FAILED")
        }
    }

    private fun updateSurveyStatus(survey: SurveyEntity, status: String) {
        val updatedSurvey = survey.copy(syncStatus = status)
        surveyRepository.updateSurvey(updatedSurvey)
        loadSurveys() // Refresh the list
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            else -> false
        }
    }

    fun resetNoInternetToast() {
        _showNoInternetToast.value = false
    }

    fun resetSyncAllCompleted() {
        _syncAllCompleted.value = false
    }

    fun resetNoPendingSurveysToast() {
        _noPendingSurveysToast.value = false
    }
}
