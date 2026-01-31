package com.example.harshapplication

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {

    private val _department = MutableStateFlow("")
    val department = _department.asStateFlow()

    private val _district = MutableStateFlow("")
    val district = _district.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible = _isPasswordVisible.asStateFlow()

    val isFormValid = MutableStateFlow(false)

    // Corrected to match department names from Constants.kt
    private val districtsByDepartment = mapOf(
        "Revenue" to listOf("Bengaluru Urban", "Bengaluru Rural", "Mysuru"),
        "Survey" to listOf("Mysuru", "Mandya", "Hassan"),
        "Registration" to listOf("Bengaluru Urban", "Dakshina Kannada"),
        "Forest" to listOf("Shivamogga", "Chikkamagaluru", "Uttara Kannada"),
        "Agriculture" to listOf("Davanagere", "Haveri", "Belagavi")
    )

    fun onDepartmentChange(department: String) {
        _department.value = department
        _district.value = "" // Reset district when department changes
        validateForm()
    }

    fun onDistrictChange(district: String) {
        _district.value = district
        validateForm()
    }

    fun onPasswordChange(password: String) {
        _password.value = password
        validateForm()
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.update { !it }
    }

    fun getDistrictsForDepartment(department: String): List<String> {
        return districtsByDepartment[department] ?: emptyList()
    }

    private fun validateForm() {
        isFormValid.value = _department.value.isNotBlank() &&
                _district.value.isNotBlank() &&
                _password.value.isNotBlank()
    }

    fun login() {
        // Handle login logic
    }
}
