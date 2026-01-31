package com.example.harshapplication.datacollection.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class OfficerDetails(
    val name: String = "Ravi Kumar",
    val id: String = "EMP4521",
    val designation: String = "Field Officer"
)

class DataCollectionViewModel : ViewModel() {

    private val _surveyId = MutableStateFlow("SUR-${System.currentTimeMillis() % 10000}")
    val surveyId = _surveyId.asStateFlow()

    private val _surveyDate = MutableStateFlow(System.currentTimeMillis().toFormattedDate())
    val surveyDate = _surveyDate.asStateFlow()

    val officerDetails = MutableStateFlow(OfficerDetails()).asStateFlow()

    private val _surveyType = MutableStateFlow("")
    val surveyType = _surveyType.asStateFlow()

    private val _department = MutableStateFlow("")
    val department = _department.asStateFlow()

    private val _district = MutableStateFlow("")
    val district = _district.asStateFlow()

    private val _village = MutableStateFlow("")
    val village = _village.asStateFlow()

    val isFormValid = combine(
        _surveyType, _department, _district, _village
    ) { type, dept, dist, vill ->
        type.isNotBlank() && dept.isNotBlank() && dist.isNotBlank() && vill.isNotBlank()
    }

    fun onSurveyTypeChange(type: String) {
        _surveyType.value = type
    }

    fun onDepartmentChange(dept: String) {
        _department.value = dept
        _district.value = "" // Reset district when department changes
    }

    fun onDistrictChange(dist: String) {
        _district.value = dist
    }

    fun onVillageChange(vill: String) {
        _village.value = vill
    }

    // Mock data for dropdowns
    fun getDepartments() = listOf("Revenue", "Survey", "Registration", "Forest", "Agriculture")
    fun getDistricts(department: String): List<String> {
        return when (department) {
            "Revenue" -> listOf("Bengaluru Urban", "Bengaluru Rural", "Mysuru")
            "Survey" -> listOf("Mysuru", "Mandya", "Hassan")
            "Registration" -> listOf("Bengaluru Urban", "Dakshina Kannada")
            "Forest" -> listOf("Shivamogga", "Chikkamagaluru", "Uttara Kannada")
            "Agriculture" -> listOf("Davanagere", "Haveri", "Belagavi")
            else -> emptyList()
        }
    }
    fun getSurveyTypes() = listOf("Initial Survey", "Re-Survey", "Boundary Marking")
}

private fun Long.toFormattedDate(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}
