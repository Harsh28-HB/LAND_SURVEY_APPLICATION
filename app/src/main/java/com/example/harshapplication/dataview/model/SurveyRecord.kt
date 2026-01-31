package com.example.harshapplication.dataview.model

import androidx.compose.ui.graphics.Color

/**
 * Represents a single survey record.
 */
data class SurveyRecord(
    val id: String,
    val surveyNumber: String,
    val district: String,
    val village: String,
    val landType: String,
    val landExtent: String,
    val landExtentUnit: String,
    val gpsStatus: String,
    val photoUri: String? = null, // Nullable for placeholder
    val timestamp: String,
    val status: RecordStatus
)

enum class RecordStatus(val displayName: String, val color: Color) {
    Draft("Draft", Color(0xFFFFA000)), // Amber
    ReadyForSync("Ready for Sync", Color(0xFF388E3C)) // Green
}
