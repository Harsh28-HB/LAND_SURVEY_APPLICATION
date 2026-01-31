package com.example.harshapplication.datacollection

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.harshapplication.datacollection.viewmodel.DataCollectionLocationViewModel
import com.example.harshapplication.navigation.Screen
import com.example.harshapplication.utils.ComposeFileProvider
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataCollectionLocationScreen(
    navController: NavController,
    locationViewModel: DataCollectionLocationViewModel = viewModel(),
) {
    val isWithinBuffer by locationViewModel.isWithinBuffer.collectAsState()
    val isFormComplete by locationViewModel.isFormComplete.collectAsState(initial = false)
    val statusMessage by locationViewModel.statusText.collectAsState()
    val landPhoto1Uri by locationViewModel.landPhoto1Uri.collectAsState()
    val landPhoto2Uri by locationViewModel.landPhoto2Uri.collectAsState()
    val officerPhotoUri by locationViewModel.officerPhotoUri.collectAsState()
    val currentLocation by locationViewModel.currentLocation.collectAsState()
    val surveyLocation by locationViewModel.surveyLocation.collectAsState()
    val surveySubmitted by locationViewModel.surveySubmitted.collectAsState()
    val distance by locationViewModel.distanceToSurveyPoint.collectAsState()
    val accuracy by locationViewModel.accuracy.collectAsState()
    val context = LocalContext.current

    var showPermissionRationale by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var photoTypeToCapture by remember { mutableStateOf<PhotoType?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                photoTypeToCapture?.let {
                    // The URI is already available in ComposeFileProvider
                }
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                photoTypeToCapture?.let { openCamera(context, it, locationViewModel, cameraLauncher) }
            } else {
                showPermissionRationale = true
            }
        }
    )

    if (showPermissionRationale) {
        CameraPermissionRationaleDialog(
            onDismiss = { showPermissionRationale = false },
            onConfirm = { 
                showPermissionRationale = false
                permissionLauncher.launch(Manifest.permission.CAMERA) 
            }
        )
    }
    
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Permission Denied") },
            text = { Text("Camera permission is permanently denied. Enable it from App Settings.") },
            confirmButton = {
                Button(onClick = { 
                    showSettingsDialog = false
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
                }) {
                    Text("Open Settings")
                }
            },
            dismissButton = { Button(onClick = { showSettingsDialog = false }) { Text("Cancel") } }
        )
    }

    fun checkPermissionAndOpenCamera(type: PhotoType) {
        photoTypeToCapture = type
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera(context, type, locationViewModel, cameraLauncher)
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> if (isGranted) locationViewModel.startLocationUpdates() }
    )

    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(surveySubmitted) {
        if (surveySubmitted) {
            navController.navigate(Screen.DataView.route) {
                popUpTo(Screen.Home.route)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Step 2: Location & Photos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = { locationViewModel.submitSurvey() },
                enabled = isFormComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Submit Survey")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DebugInfo(
                currentLocation = currentLocation,
                surveyLocation = surveyLocation,
                accuracy = accuracy,
                distance = distance
            )
            StatusCard(
                isSuccess = isWithinBuffer,
                message = statusMessage
            )
            PhotoCaptureSection(
                isWithinBuffer = isWithinBuffer,
                landPhoto1Uri = landPhoto1Uri,
                landPhoto2Uri = landPhoto2Uri,
                officerPhotoUri = officerPhotoUri,
                onCaptureClick = ::checkPermissionAndOpenCamera
            )
            Box(modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(12.dp))) {
                surveyLocation?.let {
                    OsmMapViewWithControls(
                        surveyLocation = it,
                        currentUserLocation = currentLocation
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionRationaleDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Camera Permission Required") },
        text = { Text("Camera access is required to capture survey photos. Please allow camera permission.") },
        confirmButton = { Button(onClick = onConfirm) { Text("Allow") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun openCamera(
    context: Context,
    photoType: PhotoType,
    viewModel: DataCollectionLocationViewModel,
    launcher: androidx.activity.result.ActivityResultLauncher<Uri>
) {
    val uri = ComposeFileProvider.getImageUri(context)
    viewModel.onPhotoCaptured(uri, photoType)
    launcher.launch(uri)
}

@Composable
fun DebugInfo(currentLocation: Location?, surveyLocation: Location?, accuracy: Float, distance: Float) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Current Latitude : ${currentLocation?.latitude ?: ""}")
            Text("Current Longitude: ${currentLocation?.longitude ?: ""}")
            Text("Survey Latitude  : ${surveyLocation?.latitude ?: ""}")
            Text("Survey Longitude : ${surveyLocation?.longitude ?: ""}")
            Text("Accuracy         : ±${accuracy} m")
            Text("Distance         : ${distance.toInt()} m")
        }
    }
}

@Composable
fun StatusCard(isSuccess: Boolean, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFF8E1)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isSuccess) Color(0xFF388E3C) else Color(0xFFFFA000)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(message, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PhotoCaptureSection(
    isWithinBuffer: Boolean,
    landPhoto1Uri: Uri?,
    landPhoto2Uri: Uri?,
    officerPhotoUri: Uri?,
    onCaptureClick: (PhotoType) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Photo Documentation", style = MaterialTheme.typography.titleMedium)
            PhotoCaptureRow("Officer Photo", true, officerPhotoUri) { onCaptureClick(PhotoType.OFFICER) }
            PhotoCaptureRow("Land Photo 1", isWithinBuffer, landPhoto1Uri) { onCaptureClick(PhotoType.LAND_1) }
            PhotoCaptureRow("Land Photo 2", isWithinBuffer, landPhoto2Uri) { onCaptureClick(PhotoType.LAND_2) }
        }
    }
}

@Composable
fun PhotoCaptureRow(label: String, enabled: Boolean, imageUri: Uri?, onCapture: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        imageUri?.let { uri ->
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = label,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = onCapture) { Text("Retake") }
        } ?: run {
            Button(onClick = onCapture, enabled = enabled) { Text("Capture") }
        }
    }
}

@Composable
fun OsmMapViewWithControls(surveyLocation: Location, currentUserLocation: Location?) {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }

    Column {
        AndroidView(
            factory = {
                Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                Configuration.getInstance().userAgentValue = context.packageName
                mapView.apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    setUseDataConnection(true)
                    controller.setZoom(18.0)
                    controller.setCenter(GeoPoint(surveyLocation.latitude, surveyLocation.longitude))
                }
            },
            update = { 
                mapView.overlays.clear()
                val surveyGeoPoint = GeoPoint(surveyLocation.latitude, surveyLocation.longitude)

                val bufferCircle = Polygon().apply {
                    points = Polygon.pointsAsCircle(surveyGeoPoint, 30.0)
                    fillPaint.color = 0x2211FF11
                    outlinePaint.color = android.graphics.Color.GREEN
                    outlinePaint.strokeWidth = 2f
                }
                mapView.overlays.add(bufferCircle)

                val surveyMarker = Marker(mapView).apply {
                    position = surveyGeoPoint
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.marker_default)
                    title = "Survey Location"
                }
                mapView.overlays.add(surveyMarker)

                currentUserLocation?.let { location ->
                    val userGeoPoint = GeoPoint(location.latitude, location.longitude)
                    val userMarker = Marker(mapView).apply {
                        position = userGeoPoint
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.ic_menu_mylocation)
                        title = "My Location"
                    }
                    mapView.overlays.add(userMarker)
                }
                mapView.invalidate()
            },
            modifier = Modifier.weight(1f)
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { mapView.setTileSource(TileSourceFactory.MAPNIK) }) { Text("Street") }
                Button(onClick = { mapView.setTileSource(TileSourceFactory.USGS_SAT) }) { Text("Satellite") }
                Button(onClick = { mapView.setTileSource(TileSourceFactory.OpenTopo) }) { Text("Topo") }
            }
        }
    }
}
