package com.example.harshapplication.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey val surveyId: String,
    val latitude: Double,
    val longitude: Double,
    val officerPhotoPath: String,
    val landPhoto1Path: String,
    val landPhoto2Path: String,
    val completedAt: Long,
    val status: String,      // e.g., "COMPLETED"
    val syncStatus: String   // e.g., "PENDING", "SYNCING", "SYNCED", "FAILED"
)
