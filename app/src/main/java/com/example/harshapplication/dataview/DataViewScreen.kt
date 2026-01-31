package com.example.harshapplication.dataview

import android.content.Context
import android.location.Location
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.harshapplication.survey.data.entity.SurveyEntity
import com.example.harshapplication.survey.repository.SurveyRepository
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataViewScreen(navController: NavController) {
    var surveys by remember { mutableStateOf<List<SurveyEntity>>(emptyList()) }
    var expandedCardId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val surveyRepository = remember { SurveyRepository(context) }

    fun loadSurveys() {
        surveys = surveyRepository.fetchAllSurveys()
    }

    LaunchedEffect(Unit) {
        loadSurveys()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Survey Records") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (surveys.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(surveys, key = { it.surveyId }) { survey ->
                    ExpandableSurveyRecordCard(
                        survey = survey,
                        isExpanded = expandedCardId == survey.surveyId,
                        onClick = {
                            expandedCardId = if (expandedCardId == survey.surveyId) null else survey.surveyId
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableSurveyRecordCard(
    survey: SurveyEntity,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Collapsed State
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Survey ID: ${survey.surveyId.take(8)}...", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📅 ${survey.completedAt.toFormattedDate()}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📍 ${survey.latitude}, ${survey.longitude}",
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }

            // Expanded State
            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                    LocationDetailView(survey)
                    Spacer(modifier = Modifier.height(16.dp))
                    PhotoPreviewSection(survey)
                    Spacer(modifier = Modifier.height(16.dp))
                    RecordStatusView(survey)
                }
            }
        }
    }
}

@Composable
private fun LocationDetailView(survey: SurveyEntity) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("🧭 Survey Location", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        InfoRow(label = "Lat:", value = survey.latitude.toString())
        InfoRow(label = "Lng:", value = survey.longitude.toString())
        Spacer(modifier = Modifier.height(8.dp))
        MiniMapPreview(surveyLocation = survey.toLocation())
    }
}

@Composable
private fun PhotoPreviewSection(survey: SurveyEntity) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("📸 Photos Collected", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PhotoThumbnail(uriString = survey.officerPhotoPath, modifier = Modifier.weight(1f))
            PhotoThumbnail(uriString = survey.landPhoto1Path, modifier = Modifier.weight(1f))
            PhotoThumbnail(uriString = survey.landPhoto2Path, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PhotoThumbnail(uriString: String?, modifier: Modifier = Modifier) {
    val imageUri = uriString?.toUri()
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable(enabled = imageUri != null) { /* TODO: Open fullscreen preview */ },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Photo thumbnail",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Default.Image, contentDescription = "No Photo", tint = Color.LightGray)
            }
        }
    }
}

@Composable
private fun RecordStatusView(survey: SurveyEntity) {
    Column(modifier = Modifier.fillMaxWidth()) {
        InfoRow(label = "Status:", value = "✅ ${survey.status}")
        InfoRow(label = "Sync State:", value = when(survey.syncStatus) {
            "PENDING" -> "🟡 Pending"
            "SYNCED" -> "🟢 Synced"
            "FAILED" -> "🔴 Failed"
            "SYNCING" -> "🔵 Syncing"
            else -> survey.syncStatus
        })
    }
}

@Composable
fun MiniMapPreview(surveyLocation: Location) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.LightGray)
    ) {
        AndroidView(
            factory = {
                Configuration.getInstance().load(it, it.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                mapView.apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(false)
                    controller.setZoom(17.5)
                    controller.setCenter(GeoPoint(surveyLocation.latitude, surveyLocation.longitude))
                    // Disable all interaction
                    isClickable = false
                    isFocusable = false
                    isLongClickable = false
                }
            },
            update = { view ->
                view.overlays.clear()
                val surveyGeoPoint = GeoPoint(surveyLocation.latitude, surveyLocation.longitude)

                val bufferCircle = Polygon().apply {
                    points = Polygon.pointsAsCircle(surveyGeoPoint, 30.0)
                    fillPaint.color = 0x2211FF11
                    outlinePaint.color = Color.Transparent.hashCode()
                }
                view.overlays.add(bufferCircle)

                val surveyMarker = Marker(view).apply {
                    position = surveyGeoPoint
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = context.getDrawable(org.osmdroid.library.R.drawable.marker_default)
                }
                view.overlays.add(surveyMarker)
                view.invalidate()
            }
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row {
        Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(90.dp))
        Text(value)
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Folder,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No surveys submitted yet.",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your completed surveys will appear here.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}

// Helper extensions
fun Long.toFormattedDate(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}

fun SurveyEntity.toLocation(): Location {
    val location = Location("")
    location.latitude = this.latitude
    location.longitude = this.longitude
    return location
}
