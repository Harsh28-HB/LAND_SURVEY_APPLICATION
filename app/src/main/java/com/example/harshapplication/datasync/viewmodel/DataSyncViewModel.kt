package com.example.harshapplication.datasync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harshapplication.datasync.model.SyncRecord
import com.example.harshapplication.datasync.model.SyncStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Data Sync screen.
 * Manages the list of sync records and handles sync logic.
 */
class DataSyncViewModel : ViewModel() {

    private val _syncRecords = MutableStateFlow<List<SyncRecord>>(emptyList())
    val syncRecords = _syncRecords.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncedCount = MutableStateFlow(0)
    val syncedCount = _syncedCount.asStateFlow()

    private val _totalToSync = MutableStateFlow(0)
    val totalToSync = _totalToSync.asStateFlow()

    init {
        loadDummyData()
    }

    fun syncAllRecords() {
        viewModelScope.launch {
            val recordsToSync = _syncRecords.value.filter { it.status == SyncStatus.NotSynced || it.status == SyncStatus.Failed }
            _totalToSync.value = recordsToSync.size
            _syncedCount.value = 0
            if (recordsToSync.isEmpty()) return@launch

            _isSyncing.value = true

            recordsToSync.forEach { record ->
                // Set status to InProgress
                updateRecordStatus(record.recordId, SyncStatus.InProgress)
                delay(1500) // Simulate network call

                // Simulate success/failure
                val success = Math.random() > 0.2 // 80% chance of success
                if (success) {
                    updateRecordStatus(record.recordId, SyncStatus.Synced)
                    _syncedCount.update { it + 1 }
                } else {
                    updateRecordStatus(record.recordId, SyncStatus.Failed)
                }
            }
            _isSyncing.value = false
        }
    }

    fun syncRecord(recordId: String) {
        viewModelScope.launch {
            updateRecordStatus(recordId, SyncStatus.InProgress)
            delay(1500)
            val success = Math.random() > 0.2
            updateRecordStatus(recordId, if (success) SyncStatus.Synced else SyncStatus.Failed)
        }
    }

    private fun updateRecordStatus(recordId: String, newStatus: SyncStatus) {
        _syncRecords.update { currentList ->
            currentList.map {
                if (it.recordId == recordId) it.copy(status = newStatus) else it
            }
        }
    }

    private fun loadDummyData() {
        _syncRecords.value = listOf(
            SyncRecord(
                recordId = "REC-001",
                surveyReference = "SN-123, Koramangala",
                status = SyncStatus.NotSynced,
                lastModifiedDate = "2024-01-05 14:20",
                dataSize = "1.2 MB",
                networkRequirement = "Wi-Fi recommended",
                syncAttemptCount = 0
            ),
            SyncRecord(
                recordId = "REC-002",
                surveyReference = "SN-456, Hebbal",
                status = SyncStatus.Synced,
                lastModifiedDate = "2024-01-04 09:10",
                dataSize = "800 KB",
                networkRequirement = "Mobile data allowed",
                syncAttemptCount = 1
            ),
            SyncRecord(
                recordId = "REC-003",
                surveyReference = "SN-789, HSR Layout",
                status = SyncStatus.Failed,
                lastModifiedDate = "2024-01-03 18:00",
                dataSize = "2.1 MB",
                networkRequirement = "Wi-Fi recommended",
                syncAttemptCount = 3
            ),
             SyncRecord(
                recordId = "REC-004",
                surveyReference = "SN-987, Whitefield",
                status = SyncStatus.NotSynced,
                lastModifiedDate = "2024-01-06 11:00",
                dataSize = "3.5 MB",
                networkRequirement = "Wi-Fi recommended",
                syncAttemptCount = 0
            )
        )
    }
}
