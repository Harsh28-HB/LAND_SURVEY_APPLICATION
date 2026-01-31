package com.example.harshapplication.survey.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey
    val surveyId: String,
    val latitude: Double,
    val longitude: Double,
    val officerPhotoPath: String,
    val landPhoto1Path: String,
    val landPhoto2Path: String,
    val completedAt: Long,
    val status: String,      // COMPLETED
    val syncStatus: String   // PENDING / SYNCED / FAILED
)
