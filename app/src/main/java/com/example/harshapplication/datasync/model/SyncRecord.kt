package com.example.harshapplication.datasync.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents a single record for the data sync screen.
 */
data class SyncRecord(
    val recordId: String,
    val surveyReference: String,
    val status: SyncStatus,
    val lastModifiedDate: String,
    val dataSize: String,
    val networkRequirement: String,
    val syncAttemptCount: Int
)

enum class SyncStatus(val displayName: String, val icon: ImageVector, val color: Color) {
    NotSynced("Not Synced", Icons.Default.CloudUpload, Color(0xFF1976D2)), // Blue
    InProgress("In Progress", Icons.Default.HourglassTop, Color(0xFFFFA000)), // Amber
    Synced("Synced", Icons.Default.CheckCircle, Color(0xFF388E3C)), // Green
    Failed("Failed", Icons.Default.Error, Color(0xFFD32F2F)) // Red
}
