package com.example.harshapplication.datasync

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.harshapplication.survey.data.entity.SurveyEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataSyncScreen(navController: NavController, viewModel: DataSyncViewModel = viewModel()) {
    val surveys by viewModel.surveys.collectAsState()
    val showNoInternetToast by viewModel.showNoInternetToast.collectAsState()
    val syncAllCompleted by viewModel.syncAllCompleted.collectAsState()
    val noPendingSurveysToast by viewModel.noPendingSurveysToast.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(showNoInternetToast) {
        if (showNoInternetToast) {
            Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show()
            viewModel.resetNoInternetToast()
        }
    }

    LaunchedEffect(syncAllCompleted) {
        if (syncAllCompleted) {
            Toast.makeText(context, "Synced all data", Toast.LENGTH_SHORT).show()
            viewModel.resetSyncAllCompleted()
        }
    }

    LaunchedEffect(noPendingSurveysToast) {
        if (noPendingSurveysToast) {
            Toast.makeText(context, "No pending surveys to sync", Toast.LENGTH_SHORT).show()
            viewModel.resetNoPendingSurveysToast()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Sync") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Button(
                onClick = { viewModel.onSyncAll() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sync All Pending Surveys")
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(surveys) { survey ->
                    SyncCard(survey, onSync = { viewModel.onSyncSurvey(survey) })
                }
            }
        }
    }
}

@Composable
fun SyncCard(survey: SurveyEntity, onSync: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Survey ID: ${survey.surveyId}",
                color = Color.Gray,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = Color(0xFFE53935))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${survey.latitude}, ${survey.longitude}", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(survey.status)
                SyncStatusBadge(survey.syncStatus)
            }
            if (survey.syncStatus == "PENDING" || survey.syncStatus == "FAILED") {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onSync,
                    enabled = survey.syncStatus != "SYNCING",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (survey.syncStatus == "FAILED") "Retry Sync" else "Sync Now")
                }
                Text(
                    text = "Uses mobile data if Wi-Fi is unavailable",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when (status) {
        "COMPLETED" -> Color(0xFF4CAF50)
        "INCOMPLETE" -> Color(0xFFFB8C00)
        else -> Color.Gray
    }
    Badge(text = status, color = color)
}

@Composable
fun SyncStatusBadge(syncStatus: String) {
    val color = when (syncStatus) {
        "PENDING" -> Color(0xFFFFEB3B)
        "SYNCING" -> Color(0xFF2196F3)
        "SYNCED" -> Color(0xFF4CAF50)
        "FAILED" -> Color(0xFFF44336)
        else -> Color.Gray
    }
    Badge(text = syncStatus, color = color)
}

@Composable
fun Badge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
