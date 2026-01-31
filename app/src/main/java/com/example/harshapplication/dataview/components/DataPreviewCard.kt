package com.example.harshapplication.dataview.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harshapplication.dataview.model.SurveyRecord

@Composable
fun DataPreviewCard(record: SurveyRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.surveyNumber, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${record.district}, ${record.village}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
                StatusLabel(record.status.displayName, record.status.color)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            // Middle and Visual Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    InfoRow("Land Type:", record.landType)
                    InfoRow("Land Extent:", "${record.landExtent} ${record.landExtentUnit}")
                    InfoRow("GPS Status:", record.gpsStatus)
                }
                Spacer(modifier = Modifier.width(16.dp))
                PhotoThumbnail(record.photoUri)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Section
            Text(record.timestamp, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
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

@Composable
private fun StatusLabel(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun PhotoThumbnail(photoUri: String?) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.LightGray.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        if (photoUri != null) {
            // In a real app, you'd use an image loading library like Coil
            // Image(painter = rememberImagePainter(photoUri), contentDescription = "Land Photo")
        } else {
            Icon(Icons.Default.Image, contentDescription = "No Photo", tint = Color.Gray)
        }
    }
}
