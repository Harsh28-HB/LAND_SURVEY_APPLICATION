package com.example.harshapplication.dataview.viewmodel

import androidx.lifecycle.ViewModel
import com.example.harshapplication.dataview.model.RecordStatus
import com.example.harshapplication.dataview.model.SurveyRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Data View screen.
 * Manages the list of survey records.
 */
class DataViewViewModel : ViewModel() {

    private val _surveyRecords = MutableStateFlow<List<SurveyRecord>>(emptyList())
    val surveyRecords = _surveyRecords.asStateFlow()

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        _surveyRecords.value = listOf(
            SurveyRecord(
                id = "1",
                surveyNumber = "SN-123",
                district = "Bengaluru Urban",
                village = "Koramangala",
                landType = "Residential",
                landExtent = "0.5",
                landExtentUnit = "Acre",
                gpsStatus = "Location Captured",
                timestamp = "2024-01-01 10:00 AM",
                status = RecordStatus.ReadyForSync
            ),
            SurveyRecord(
                id = "2",
                surveyNumber = "SN-456",
                district = "Mysuru",
                village = "Hebbal",
                landType = "Agricultural",
                landExtent = "2.0",
                landExtentUnit = "Acre",
                gpsStatus = "Location Captured",
                timestamp = "2024-01-02 11:30 AM",
                status = RecordStatus.Draft
            )
        )
    }
}
