package com.example.harshapplication.datacollection.viewmodel

import android.app.Application
import android.location.Location
import android.net.Uri
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import com.example.harshapplication.datacollection.PhotoType
import com.example.harshapplication.survey.data.entity.SurveyEntity
import com.example.harshapplication.survey.repository.SurveyRepository
import com.example.harshapplication.survey.storage.PhotoStorage
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class DataCollectionLocationViewModel(application: Application) : AndroidViewModel(application) {

    private val surveyRepository = SurveyRepository(application)

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private val ACCURACY_THRESHOLD = 30.0f
    private val BUFFER_RADIUS = 30.0

    // Holds the captured survey location
    private val _surveyLocation = MutableStateFlow<Location?>(null)
    val surveyLocation = _surveyLocation.asStateFlow()

    // Holds the user's real-time location
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    private val _distanceToSurveyPoint = MutableStateFlow(0f)
    val distanceToSurveyPoint = _distanceToSurveyPoint.asStateFlow()

    private val _accuracy = MutableStateFlow(Float.MAX_VALUE)
    val accuracy = _accuracy.asStateFlow()

    private val _isWithinBuffer = MutableStateFlow(false)
    val isWithinBuffer = _isWithinBuffer.asStateFlow()

    private val _statusText = MutableStateFlow("Waiting for accurate GPS fix...")
    val statusText = _statusText.asStateFlow()

    private val _landPhoto1Uri = MutableStateFlow<Uri?>(null)
    val landPhoto1Uri = _landPhoto1Uri.asStateFlow()
    private val _landPhoto2Uri = MutableStateFlow<Uri?>(null)
    val landPhoto2Uri = _landPhoto2Uri.asStateFlow()
    private val _officerPhotoUri = MutableStateFlow<Uri?>(null)
    val officerPhotoUri = _officerPhotoUri.asStateFlow()
    private var landPhotoCaptured = false

    private val _surveySubmitted = MutableStateFlow(false)
    val surveySubmitted = _surveySubmitted.asStateFlow()

    val isFormComplete = combine(
        landPhoto1Uri,
        landPhoto2Uri,
        officerPhotoUri
    ) { land1, land2, officer ->
        land1 != null && land2 != null && officer != null
    }

    fun startLocationUpdates() {
        val context = getApplication<Application>().applicationContext
        fusedClient = LocationServices.getFusedLocationProviderClient(context)

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            3000
        ).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { processLocationUpdate(it) }
            }
        }

        try {
            fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            _statusText.value = "Location permission not granted."
        }
    }

    private fun processLocationUpdate(location: Location) {
        _currentLocation.value = location
        _accuracy.value = location.accuracy

        // Capture survey location once accuracy is good and no land photos have been taken
        if (_surveyLocation.value == null && location.accuracy <= ACCURACY_THRESHOLD && !landPhotoCaptured) {
            _surveyLocation.value = location
        }

        val capturedSurveyLocation = _surveyLocation.value
        if (capturedSurveyLocation != null) {
            val result = FloatArray(1)
            Location.distanceBetween(
                location.latitude,
                location.longitude,
                capturedSurveyLocation.latitude,
                capturedSurveyLocation.longitude,
                result
            )
            val distanceMeters = result[0]
            _distanceToSurveyPoint.value = distanceMeters

            val isAccurate = location.accuracy <= ACCURACY_THRESHOLD
            val isInsideBuffer = distanceMeters <= BUFFER_RADIUS
            _isWithinBuffer.value = isAccurate && isInsideBuffer

            _statusText.value = when {
                !isAccurate -> "Waiting for accurate GPS (≤ ${ACCURACY_THRESHOLD.toInt()} m)"
                !isInsideBuffer -> "You moved outside the 30 m survey area. Move back closer."
                else -> "Location verified. You may capture photos."
            }
        } else {
            _statusText.value = "Waiting for accurate GPS (≤ ${ACCURACY_THRESHOLD.toInt()} m) to set survey point."
        }
    }

    fun onPhotoCaptured(uri: Uri, photoType: PhotoType) {
        val context = getApplication<Application>().applicationContext
        val fileName = "${photoType.name}_${System.currentTimeMillis()}.jpg"
        val file = PhotoStorage.getPhotoFile(context, fileName)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        when (photoType) {
            PhotoType.LAND_1 -> {
                _landPhoto1Uri.value = Uri.fromFile(file)
                landPhotoCaptured = true
            }
            PhotoType.LAND_2 -> {
                _landPhoto2Uri.value = Uri.fromFile(file)
                landPhotoCaptured = true
            }
            PhotoType.OFFICER -> _officerPhotoUri.value = Uri.fromFile(file)
        }
    }

    fun submitSurvey() {
        val survey = SurveyEntity(
            surveyId = UUID.randomUUID().toString(),
            latitude = surveyLocation.value?.latitude ?: 0.0,
            longitude = surveyLocation.value?.longitude ?: 0.0,
            officerPhotoPath = officerPhotoUri.value?.path ?: "",
            landPhoto1Path = landPhoto1Uri.value?.path ?: "",
            landPhoto2Path = landPhoto2Uri.value?.path ?: "",
            completedAt = System.currentTimeMillis(),
            status = "COMPLETED",
            syncStatus = "PENDING"
        )
        surveyRepository.saveSurvey(survey)
        _surveySubmitted.value = true
    }

    override fun onCleared() {
        super.onCleared()
        if (::fusedClient.isInitialized) {
            fusedClient.removeLocationUpdates(locationCallback)
        }
    }
}
