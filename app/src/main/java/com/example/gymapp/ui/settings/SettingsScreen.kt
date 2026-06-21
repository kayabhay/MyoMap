package com.example.gymapp.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymapp.data.UserProfile
import com.example.gymapp.ui.profile.UserProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: UserProfileViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    
    val activityLevels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active")
    val fitnessGoals = listOf("Lose Weight", "Gain Muscle", "Maintenance", "Stay Fit")

    var name by remember { mutableStateOf("") }
    var ageString by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var heightString by remember { mutableStateOf("") }
    var weightString by remember { mutableStateOf("") }
    var activityLevel by remember { mutableStateOf("Moderately Active") }
    var fitnessGoal by remember { mutableStateOf("Stay Fit") }

    var isActivityExpanded by remember { mutableStateOf(false) }
    var isGoalExpanded by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userProfile) {
        userProfile?.let { profile ->
            name = profile.name
            ageString = profile.age.toString()
            gender = profile.gender
            heightString = profile.height.toString()
            weightString = profile.weight.toString()
            activityLevel = profile.activityLevel
            fitnessGoal = profile.fitnessGoals
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile Settings", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (userProfile == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Personal Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = ageString,
                        onValueChange = { ageString = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = heightString,
                        onValueChange = { heightString = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = weightString,
                        onValueChange = { weightString = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = isActivityExpanded,
                    onExpandedChange = { isActivityExpanded = !isActivityExpanded }
                ) {
                    OutlinedTextField(
                        value = activityLevel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Activity Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isActivityExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isActivityExpanded,
                        onDismissRequest = { isActivityExpanded = false }
                    ) {
                        activityLevels.forEach { level ->
                            DropdownMenuItem(
                                text = { Text(level) },
                                onClick = {
                                    activityLevel = level
                                    isActivityExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = isGoalExpanded,
                    onExpandedChange = { isGoalExpanded = !isGoalExpanded }
                ) {
                    OutlinedTextField(
                        value = fitnessGoal,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fitness Goal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isGoalExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = isGoalExpanded,
                        onDismissRequest = { isGoalExpanded = false }
                    ) {
                        fitnessGoals.forEach { goal ->
                            DropdownMenuItem(
                                text = { Text(goal) },
                                onClick = {
                                    fitnessGoal = goal
                                    isGoalExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val age = ageString.toIntOrNull() ?: 25
                        val height = heightString.toDoubleOrNull() ?: 175.0
                        val weight = weightString.toDoubleOrNull() ?: 70.0
                        
                        val updatedProfile = UserProfile(
                            id = 1,
                            name = name.ifBlank { "Athlete" },
                            age = age,
                            gender = gender.ifBlank { "Not specified" },
                            height = height,
                            weight = weight,
                            activityLevel = activityLevel,
                            fitnessGoals = fitnessGoal
                        )
                        viewModel.updateProfile(updatedProfile)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
