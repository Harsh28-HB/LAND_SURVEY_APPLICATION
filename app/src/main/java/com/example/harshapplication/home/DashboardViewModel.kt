package com.example.harshapplication.home

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.harshapplication.survey.data.entity.SurveyEntity
import com.example.harshapplication.survey.repository.SurveyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SurveyStats(
    val total: Int = 0,
    val completed: Int = 0,
    val pendingSync: Int = 0,
    val failedSync: Int = 0
)

data class OfficerDetails(
    val name: String = "Ravi Kumar",
    val department: String = "Survey Department",
    val district: String = "Bengaluru Urban"
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val surveyRepository = SurveyRepository(application)

    private val _surveyStats = MutableStateFlow(SurveyStats())
    val surveyStats = _surveyStats.asStateFlow()

    private val _recentSurveys = MutableStateFlow<List<SurveyEntity>>(emptyList())
    val recentSurveys = _recentSurveys.asStateFlow()

    private val _officerDetails = MutableStateFlow(OfficerDetails())
    val officerDetails = _officerDetails.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline = _isOnline.asStateFlow()

    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
        }

        override fun onLost(network: Network) {
            _isOnline.value = false
        }
    }

    init {
        loadDashboardData()
        registerNetworkCallback()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            val total = surveyRepository.getTotalCount()
            val completed = surveyRepository.getCompletedCount()
            val pendingSync = surveyRepository.getPendingSyncCount()
            val failedSync = surveyRepository.getFailedSyncCount()
            _surveyStats.value = SurveyStats(total, completed, pendingSync, failedSync)

            _recentSurveys.value = surveyRepository.getRecentSurveys()
        }
    }

    private fun registerNetworkCallback() {
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
    }

    override fun onCleared() {
        super.onCleared()
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}
