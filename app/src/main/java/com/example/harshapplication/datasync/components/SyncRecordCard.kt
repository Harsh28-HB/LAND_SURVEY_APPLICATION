package com.example.harshapplication.datasync.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harshapplication.datasync.model.SyncRecord
import com.example.harshapplication.datasync.model.SyncStatus

@Composable
fun SyncRecordCard(record: SyncRecord, onSyncNow: () -> Unit, isSyncing: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = record.status.icon,
                contentDescription = record.status.displayName,
                tint = record.status.color,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(record.surveyReference, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Record ID: ${record.recordId}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow("Status:", record.status.displayName)
                InfoRow("Last Modified:", record.lastModifiedDate)
                InfoRow("Data Size:", record.dataSize)
                InfoRow("Sync Attempts:", record.syncAttemptCount.toString())
            }
            if (record.status != SyncStatus.Synced) {
                Button(onClick = onSyncNow, enabled = !isSyncing) {
                    Text("Sync Now")
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(value, fontSize = 14.sp)
    }
}
