package com.teamsquadx.karigarai.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.teamsquadx.karigarai.data.ArtisanProfile
import com.teamsquadx.karigarai.ui.viewmodels.ProfileSettingsViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar

val BackgroundColor = Color(0xFFF1F5F9)
val SurfaceColor = Color(0xFFFFFFFF)
val PrimaryColor = Color(0xFF00685D)
val PrimaryButtonColor = Color(0xFF00897B)
val OnSurfaceColor = Color(0xFF0B1C30)
val OnSurfaceVariant = Color(0xFF3D4946)
val OutlineVariant = Color(0xFFBCC9C5)
val ReadOnlyBg = Color(0xFFF8F9FA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
    navController: NavController = rememberNavController(),
    onNavigateBack: () -> Unit = {},
    viewModel: ProfileSettingsViewModel = viewModel()
) {
    val profileState by viewModel.profile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val context = LocalContext.current

    // State variables (populated from API)
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("a@gmail.com") }
    var craftType by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var profileImage by remember { mutableStateOf("https://lh3.googleusercontent.com/aida-public/AB6AXuAPVSx4y72yPzOgzltbRJeLwfYOoaK57zrZ7VMa-v1Yfr-BK6U-HulOAaQpIPc9UlA-Ezcj86V4PqJJtiwa3RHr-1lvwAygfvDi1DhgbjeG8ctRY_-VoiEHBsLmQTNszwJcP6IW74T0OrhgHeq5jxiUhfzLP-eGIDHKTtXlUTM6qAv1k3Xq5gqMqYqrwsCfJLm0i0XmKUm1WmgRPzeL0k8FbMubP-8BQqtVnpcNsogUbkMZQCM0-yBf86UcZ-Q0-P1jTQ") }

    val hasChanges = remember(
        fullName, phoneNumber, craftType, category, experience, organization, address, district, state, profileState
    ) {
        profileState?.let {
            fullName != it.name ||
            phoneNumber != it.phone ||
            craftType != it.craftType ||
            category != it.category ||
            experience != it.experienceYears.toString() ||
            organization != (it.organization ?: "") ||
            address != it.location ||
            district != it.district ||
            state != it.state
        } ?: false
    }

    // Sync state from viewmodel
    LaunchedEffect(profileState) {
        profileState?.let {
            fullName = it.name
            phoneNumber = it.phone
            email = it.email
            craftType = it.craftType
            category = it.category
            experience = it.experienceYears.toString()
            organization = it.organization ?: ""
            address = it.location
            district = it.district
            state = it.state
            if (it.profileImage.isNotBlank()) {
                profileImage = it.profileImage
            }
        }
    }

    LaunchedEffect(saveSuccess, errorMessage) {
        if (saveSuccess) {
            Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
        if (errorMessage != null) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Artisan Profile Settings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceColor
                        )
                        Text(
                            "Update your public marketplace identity",
                            fontSize = 12.sp,
                            color = OnSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = {
            if (hasChanges) {
                // Footer Actions Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = SurfaceColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            profileState?.let {
                                fullName = it.name
                                phoneNumber = it.phone
                                craftType = it.craftType
                                category = it.category
                                experience = it.experienceYears.toString()
                                organization = it.organization ?: ""
                                address = it.location
                                district = it.district
                                state = it.state
                            }
                        }) {
                            Text("Cancel", color = Color(0xFF001B3D))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                        onClick = {
                            val expInt = experience.toIntOrNull() ?: 0
                            val updatedProfile = profileState?.copy(
                                name = fullName,
                                phone = phoneNumber,
                                craftType = craftType,
                                category = category,
                                experienceYears = expInt,
                                organization = organization,
                                location = address,
                                district = district,
                                state = state
                            ) ?: ArtisanProfile(
                                email = email,
                                name = fullName,
                                phone = phoneNumber,
                                craftType = craftType,
                                category = category,
                                experienceYears = expInt,
                                organization = organization,
                                location = address,
                                district = district,
                                state = state
                            )
                            viewModel.saveProfile(updatedProfile)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryButtonColor),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Changes", color = Color.White)
                    }
                }
            }
            } else {
                BottomNavigationBar(navController = navController)
            }
        },
        containerColor = BackgroundColor
    ) { paddingValues ->
        if (isLoading && profileState == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Profile Photo Section
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(profileImage),
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, OutlineVariant, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Profile Photo", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = OnSurfaceColor)
                                Text("Recommended size 400x400px. JPG or PNG.", fontSize = 12.sp, color = OnSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { /* Change photo */ },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Change", fontSize = 14.sp, color = OnSurfaceColor)
                                }
                            }
                        }

                        Divider(color = OutlineVariant)

                        // Basic Information Section
                        SectionHeader(icon = Icons.Default.Person, title = "Basic Information", iconColor = PrimaryColor)
                        CustomTextField(label = "Full Name", value = fullName, onValueChange = { fullName = it })
                        CustomTextField(label = "Phone Number", value = phoneNumber, onValueChange = { phoneNumber = it })
                        CustomTextField(label = "Email (Read Only)", value = email, onValueChange = {}, readOnly = true)

                        Divider(color = OutlineVariant)

                        // Professional Craft Section
                        SectionHeader(icon = Icons.Default.Storefront, title = "Professional Craft", iconColor = Color(0xFFF57C00))
                        CustomTextField(label = "Craft Type", value = craftType, onValueChange = { craftType = it })
                        CustomTextField(label = "Category", value = category, onValueChange = { category = it })
                        CustomTextField(label = "Experience (Years)", value = experience, onValueChange = { experience = it })
                        CustomTextField(label = "Organization / SHG (Optional)", value = organization, onValueChange = { organization = it })

                        Divider(color = OutlineVariant)

                        // Location Details Section
                        SectionHeader(icon = Icons.Default.LocationOn, title = "Location Details", iconColor = Color(0xFF7B1FA2))
                        CustomTextField(label = "Full Address", value = address, onValueChange = { address = it })
                        CustomTextField(label = "District", value = district, onValueChange = { district = it })
                        CustomTextField(label = "State", value = state, onValueChange = { state = it })
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(icon: ImageVector, title: String, iconColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconColor)
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = OnSurfaceColor)
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    readOnly: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = OnSurfaceColor)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (readOnly) ReadOnlyBg else Color.White,
                unfocusedContainerColor = if (readOnly) ReadOnlyBg else Color.White,
                disabledContainerColor = ReadOnlyBg,
                focusedBorderColor = PrimaryColor,
                unfocusedBorderColor = OutlineVariant
            )
        )
    }
}
