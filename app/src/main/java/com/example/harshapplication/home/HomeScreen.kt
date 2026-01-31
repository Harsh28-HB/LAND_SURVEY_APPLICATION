package com.example.harshapplication.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.harshapplication.survey.data.entity.SurveyEntity
import com.example.harshapplication.navigation.Screen

@Composable
fun HomeScreen(navController: NavController, viewModel: DashboardViewModel = viewModel()) {
    val stats by viewModel.surveyStats.collectAsState()
    val recentSurveys by viewModel.recentSurveys.collectAsState()
    val officerDetails by viewModel.officerDetails.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F2F5))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Welcome, ${officerDetails.name}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            ActionCards(navController = navController, pendingSyncCount = stats.pendingSync)
        }

        item {
            SurveySummary(stats = stats)
        }

        item {
            SyncStatusBanner(stats = stats)
        }

        item {
            Text("Recent Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(recentSurveys) { survey ->
            RecentSurveyCard(survey = survey, onClick = {
                navController.navigate(Screen.DataView.route)
            })
        }

        item {
            OfficerInfoCard(officerDetails = officerDetails, isOnline = isOnline)
        }
    }
}

@Composable
fun ActionCards(navController: NavController, pendingSyncCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ActionCard(
            title = "Start New Survey",
            icon = Icons.Default.AddLocationAlt,
            onClick = { navController.navigate(Screen.DataCollection.route) },
            backgroundColor = Color(0xFFE3F2FD)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionCard(
                title = "Sync Data",
                subtitle = "Pending: $pendingSyncCount",
                icon = Icons.Default.Sync,
                onClick = { navController.navigate(Screen.DataSync.route) },
                modifier = Modifier.weight(1f),
                backgroundColor = if (pendingSyncCount > 0) Color(0xFFFFF9C4) else Color(0xFFE8F5E9)
            )
            ActionCard(
                title = "View Surveys",
                icon = Icons.Default.ListAlt,
                onClick = { navController.navigate(Screen.DataView.route) },
                modifier = Modifier.weight(1f),
                backgroundColor = Color(0xFFFCE4EC)
            )
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                subtitle?.let { Text(it, color = Color.Gray, fontSize = 14.sp) }
            }
        }
    }
}

@Composable
fun SurveySummary(stats: SurveyStats) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Survey Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Divider()
            SummaryRow("Total Surveys", stats.total.toString())
            SummaryRow("Completed Surveys", stats.completed.toString())
            SummaryRow("Pending Sync", stats.pendingSync.toString())
            SummaryRow("Failed Sync", stats.failedSync.toString(), isError = stats.failedSync > 0)
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, isError: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Bold, color = if (isError) Color.Red else Color.Unspecified)
    }
}

@Composable
fun SyncStatusBanner(stats: SurveyStats) {
    val (icon, text, color) = when {
        stats.failedSync > 0 -> Triple(Icons.Default.Error, "${stats.failedSync} survey(s) failed to sync - action required", Color(0xFFFBE9E7))
        stats.pendingSync > 0 -> Triple(Icons.Default.Warning, "${stats.pendingSync} survey(s) pending sync", Color(0xFFFFFDE7))
        else -> Triple(Icons.Default.CheckCircle, "All surveys are synced", Color(0xFFE8F5E9))
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = color)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = when(icon) {
                Icons.Default.Error -> Color.Red
                Icons.Default.Warning -> Color(0xFFF57F17)
                else -> Color.Green
            })
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RecentSurveyCard(survey: SurveyEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Survey ID: ${survey.surveyId.substring(0, 8)}...", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(survey.status)
                SyncBadge(survey.syncStatus)
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (color, text) = when (status) {
        "COMPLETED" -> Pair(Color(0xFF4CAF50), "Completed")
        else -> Pair(Color(0xFFFB8C00), "Incomplete")
    }
    Badge(text, color)
}

@Composable
fun SyncBadge(syncStatus: String) {
    val (color, text) = when (syncStatus) {
        "PENDING" -> Pair(Color(0xFFFBC02D), "Pending")
        "SYNCING" -> Pair(Color(0xFF1976D2), "Syncing")
        "SYNCED" -> Pair(Color(0xFF388E3C), "Synced")
        "FAILED" -> Pair(Color(0xFFD32F2F), "Failed")
        else -> Pair(Color.Gray, "Unknown")
    }
    Badge(text, color)
}

@Composable
fun Badge(text: String, color: Color) {
    Box(modifier = Modifier
        .background(color.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp)) {
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun OfficerInfoCard(officerDetails: OfficerDetails, isOnline: Boolean) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Officer Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Divider()
            InfoRow(Icons.Default.Person, "Officer", officerDetails.name)
            InfoRow(Icons.Default.AccountBalance, "Department", officerDetails.department)
            InfoRow(Icons.Default.Map, "District", officerDetails.district)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (isOnline) Icons.Default.Wifi else Icons.Default.WifiOff, contentDescription = "Network Status", tint = if(isOnline) Color.Green else Color.Red)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isOnline) "Network: Online" else "Network: Offline", color = if(isOnline) Color.Green else Color.Red, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = Color.Gray)
        Spacer(modifier = Modifier.width(8.dp))
        Text("$label: ", color = Color.Gray)
        Text(value, fontWeight = FontWeight.Bold)
    }
}
