package com.example.harshapplication.datacollection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.harshapplication.datacollection.viewmodel.DataCollectionViewModel
import com.example.harshapplication.datacollection.viewmodel.OfficerDetails
import com.example.harshapplication.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataCollectionScreen(navController: NavController, viewModel: DataCollectionViewModel = viewModel()) {
    val surveyId by viewModel.surveyId.collectAsState()
    val surveyDate by viewModel.surveyDate.collectAsState()
    val officerDetails by viewModel.officerDetails.collectAsState()
    val surveyType by viewModel.surveyType.collectAsState()
    val department by viewModel.department.collectAsState()
    val district by viewModel.district.collectAsState()
    val village by viewModel.village.collectAsState()
    val isFormValid by viewModel.isFormValid.collectAsState(initial = false)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Start New Survey") })
        },
        bottomBar = {
            Button(
                onClick = { navController.navigate(Screen.DataCollectionLocation.route) },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("➡️ Continue to Location Verification")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF0F2F5))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProgressStepper(currentStep = 1)
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SurveyInfoCard(surveyId, surveyDate, surveyType, viewModel::onSurveyTypeChange, viewModel.getSurveyTypes())
                AdministrativeDetailsCard(
                    department, viewModel::onDepartmentChange, viewModel.getDepartments(),
                    district, viewModel::onDistrictChange, viewModel.getDistricts(department),
                    village, viewModel::onVillageChange
                )
                OfficerDetailsCard(officerDetails)
            }
        }
    }
}

@Composable
fun ProgressStepper(currentStep: Int) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Text(
            "Step $currentStep of 4: Basic Survey Details",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Step(number = 1, label = "Basic Details", isActive = currentStep >= 1)
            Line()
            Step(number = 2, label = "Location", isActive = currentStep >= 2)
            Line()
            Step(number = 3, label = "Photos", isActive = currentStep >= 3)
            Line()
            Step(number = 4, label = "Submit", isActive = currentStep >= 4)
        }
    }
}

@Composable
fun Step(number: Int, label: String, isActive: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(if (isActive) MaterialTheme.colorScheme.primary else Color.LightGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isActive) {
                Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White)
            } else {
                Text(number.toString(), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Text(label, color = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray, fontSize = 12.sp)
    }
}

@Composable
private fun RowScope.Line() {
    Divider(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 8.dp),
        color = Color.LightGray,
        thickness = 2.dp
    )
}


@Composable
fun SurveyInfoCard(surveyId: String, surveyDate: String, surveyType: String, onSurveyTypeChange: (String) -> Unit, surveyTypes: List<String>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("📄 Survey Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ReadOnlyField(icon = Icons.Default.Lock, label = "Survey ID", value = surveyId)
            ReadOnlyField(icon = Icons.Default.DateRange, label = "Survey Date", value = surveyDate)
            DropdownField(icon = Icons.Default.List, label = "Survey Type", selectedValue = surveyType, options = surveyTypes, onValueChange = onSurveyTypeChange)
        }
    }
}

@Composable
fun AdministrativeDetailsCard(
    department: String, onDepartmentChange: (String) -> Unit, departments: List<String>,
    district: String, onDistrictChange: (String) -> Unit, districts: List<String>,
    village: String, onVillageChange: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("🏢 Administrative Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            DropdownField(icon = Icons.Default.AccountBalance, label = "Department", selectedValue = department, options = departments, onValueChange = onDepartmentChange)
            DropdownField(icon = Icons.Default.Map, label = "District", selectedValue = district, options = districts, onValueChange = onDistrictChange, enabled = department.isNotBlank(), hint = "Select department to enable district")
            TextField(icon = Icons.Default.Home, label = "Village / Area Name", value = village, onValueChange = onVillageChange)
        }
    }
}

@Composable
fun OfficerDetailsCard(details: OfficerDetails) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("👤 Officer Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ReadOnlyField(icon = Icons.Default.Person, label = "Officer Name", value = details.name)
            ReadOnlyField(icon = Icons.Default.Badge, label = "Officer ID", value = details.id)
            ReadOnlyField(icon = Icons.Default.Work, label = "Designation", value = details.designation)
        }
    }
}

@Composable
fun ReadOnlyField(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F2F5), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, color = Color.Gray, fontSize = 12.sp)
            Text(value, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.Black)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    icon: ImageVector,
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    hint: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = label, tint = Color.Gray, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (enabled) expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedValue,
                    onValueChange = {}, // Read-only
                    readOnly = true,
                    label = { Text(label) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = enabled
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            onValueChange(option)
                            expanded = false
                        })
                    }
                }
            }
        }
        if (hint != null && !enabled) {
            Text(
                text = hint,
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 48.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun TextField(icon: ImageVector, label: String, value: String, onValueChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, contentDescription = label, tint = Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth())
    }
}
