package com.teamsquadx.karigarai.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teamsquadx.karigarai.ui.theme.*
import com.teamsquadx.karigarai.ui.viewmodels.AddProductViewModel
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddProductViewModel = viewModel()
) {
    val currentStep by viewModel.currentStep
    val isLoading by viewModel.isLoading
    val error by viewModel.error
    val toastMessage by viewModel.toastMessage
    val context = LocalContext.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = BackgroundBeige,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(42.dp)
                            ) {
                                IconButton(onClick = {
                                    if (currentStep > 1) {
                                        viewModel.setStep(currentStep - 1)
                                    } else {
                                        onNavigateBack()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = TextDark
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AI Catalog Studio",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = when (currentStep) {
                                        1 -> "Step 1/5 • Product Photo & Lighting"
                                        2 -> "Step 2/5 • Voice Storytelling & Specs"
                                        3 -> "Step 3/5 • AI Bilingual Catalog"
                                        4 -> "Step 4/5 • Smart Pricing & Margins"
                                        5 -> "Step 5/5 • Inventory & Live Launch"
                                        else -> "Add Product"
                                    },
                                    fontSize = 12.sp,
                                    color = TextGray
                                )
                            }
                        }

                        // AI Helper Pill
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AccentGoldLight,
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = AccentGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "KarigarAI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentGold
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = BackgroundBeige,
        bottomBar = {
            ModernBottomActionBar(
                currentStep = currentStep,
                isLoading = isLoading,
                onPrevious = {
                    if (currentStep > 1) viewModel.setStep(currentStep - 1)
                },
                onNext = {
                    when (currentStep) {
                        1 -> viewModel.setStep(2)
                        2 -> viewModel.extractEntities(onSuccess = { viewModel.setStep(3) })
                        3 -> viewModel.generateCatalog(onSuccess = { viewModel.setStep(4) })
                        4 -> viewModel.setStep(5)
                        5 -> viewModel.publishProduct(onSuccess = onNavigateBack)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Interactive Stepper Header
            ModernStepperBar(
                currentStep = currentStep,
                onStepClick = { targetStep ->
                    if (targetStep < currentStep) {
                        viewModel.setStep(targetStep)
                    }
                }
            )

            // Step Content Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (error != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = error!!,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                        }
                    },
                    label = "StepTransition"
                ) { step ->
                    when (step) {
                        1 -> AIPhotoStudioStep(viewModel)
                        2 -> VoiceDescriptionStep(viewModel)
                        3 -> BilingualCatalogStep(viewModel)
                        4 -> AISmartPricingStep(viewModel)
                        5 -> ReviewPublishStep(viewModel)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// Modern Stepper Indicator
// ----------------------------------------------------
@Composable
fun ModernStepperBar(
    currentStep: Int,
    onStepClick: (Int) -> Unit
) {
    val steps = listOf(
        Triple(1, "Photo", Icons.Outlined.PhotoCamera),
        Triple(2, "Voice", Icons.Outlined.Mic),
        Triple(3, "Catalog", Icons.Outlined.AutoStories),
        Triple(4, "Pricing", Icons.Outlined.CurrencyRupee),
        Triple(5, "Publish", Icons.Outlined.RocketLaunch)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, (stepNum, title, icon) ->
            val isCompleted = currentStep > stepNum
            val isCurrent = currentStep == stepNum

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = isCompleted) { onStepClick(stepNum) }
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCurrent -> PrimaryGreen
                        isCompleted -> PrimaryGreenDark
                        else -> CardBeige
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent || isCompleted) PrimaryGreen else CardBorder
                    ),
                    modifier = Modifier.size(32.dp),
                    shadowElevation = if (isCurrent) 2.dp else 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isCurrent) Color.White else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrent) PrimaryGreenDark else if (isCompleted) TextDark else TextGray
                )
            }

            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(0.4f)
                        .height(2.dp)
                        .padding(bottom = 14.dp)
                        .background(
                            if (currentStep > stepNum) PrimaryGreen else CardBorder,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

// ----------------------------------------------------
// Modern Bottom Action Bar
// ----------------------------------------------------
@Composable
fun ModernBottomActionBar(
    currentStep: Int,
    isLoading: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentStep > 1 && !isLoading) {
                OutlinedButton(
                    onClick = onPrevious,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextDark),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = onNext,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    disabledContainerColor = PrimaryGreen.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "AI Processing...",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                } else {
                    val label = when (currentStep) {
                        1 -> "Continue to Voice Specs"
                        2 -> "Extract & Generate Catalog"
                        3 -> "Continue to Smart Pricing"
                        4 -> "Review & Inventory Setup"
                        5 -> "Publish to Live Marketplace"
                        else -> "Next Step"
                    }
                    val icon = if (currentStep == 5) Icons.Outlined.RocketLaunch else Icons.Default.ArrowForward

                    Text(
                        text = label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// STEP 1: AI Photo Studio Step
// ----------------------------------------------------
@Composable
fun AIPhotoStudioStep(viewModel: AddProductViewModel) {
    val context = LocalContext.current
    val imageBase64 by viewModel.imageBase64
    val backgroundStyle by viewModel.backgroundStyle
    val isLoading by viewModel.isLoading

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos)
                val bytes = baos.toByteArray()
                val base64 = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT)
                viewModel.setImageData(base64)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Section Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Step 1: Product Photo & AI Studio",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Studio lighting, backdrop generation, and auto-cleanup for your handcrafted goods.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image Preview & Upload Dropzone
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (imageBase64.isNotEmpty()) {
                    val imageBitmap = remember(imageBase64) {
                        try {
                            val cleanBase64 = imageBase64.substringAfter("base64,")
                            val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
                            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            bitmap?.asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBeige)
                    ) {
                        if (imageBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = imageBitmap,
                                contentDescription = "Product Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }

                        // Top Badges
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrimaryGreen.copy(alpha = 0.9f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Photo Ready",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = SurfaceWhite,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(32.dp)
                            ) {
                                IconButton(onClick = { viewModel.setImageData("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove photo",
                                        tint = TextDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Empty Upload Placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardBeige)
                            .clickable { launcher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreenLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = "Upload",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Take or Upload Artisan Photo",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "Supports JPG, PNG with high detail",
                                fontSize = 12.sp,
                                color = TextGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { launcher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imageBase64.isEmpty()) "Select Photo" else "Change Photo", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.setImageData(SAMPLE_CRAFT_IMAGE_BASE64)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use Preset", fontSize = 13.sp)
                    }
                }
            }
        }

        // AI Studio Backdrop Selection
        if (imageBase64.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Studio Backdrop",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextDark
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryGreenLight
                        ) {
                            Text(
                                text = "Gemini Vision",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val backdrops = listOf(
                        Triple("studio_white", "Pure Studio White", "Clean e-commerce white background"),
                        Triple("warm_ambient", "Warm Ambient Glow", "Soft natural sunlight & earthen tones"),
                        Triple("minimal_lifestyle", "Minimal Heritage", "Authentic Indian artisan studio setting")
                    )

                    backdrops.forEach { (id, title, desc) ->
                        val isSelected = backgroundStyle == id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PrimaryGreenLight else CardBeige,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) PrimaryGreen else CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.setBackgroundStyle(id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.setBackgroundStyle(id) },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = title,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = TextDark
                                    )
                                    Text(
                                        text = desc,
                                        fontSize = 11.sp,
                                        color = TextGray
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.enhanceImage() },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = TextDark),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enhance Lighting & Background via AI",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ----------------------------------------------------
// STEP 2: Voice Storytelling & Specs Extraction
// ----------------------------------------------------
@Composable
fun VoiceDescriptionStep(viewModel: AddProductViewModel) {
    val transcript by viewModel.voiceTranscript
    val extracted = viewModel.extractedEntities.value
    var isRecording by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf("Hindi (हिन्दी)") }
    var showLangMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Step Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AccentGoldLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Step 2: Voice Storytelling (आवाज़ से विवरण)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Speak naturally in Hindi or your regional language. AI extracts materials, dimensions, and craft details.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Big Audio Waveform Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Language Dropdown Selector
                Box {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardBeige,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.clickable { showLangMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedLang,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showLangMenu,
                        onDismissRequest = { showLangMenu = false },
                        modifier = Modifier.background(SurfaceWhite)
                    ) {
                        listOf("Hindi (हिन्दी)", "English", "Odia (ଓଡ଼ିଆ)", "Bengali (বাংলা)", "Marathi (मराठी)").forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang, fontWeight = if (selectedLang == lang) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    selectedLang = lang
                                    showLangMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Simulated Audio Waveform Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val heights = listOf(14, 22, 38, 18, 44, 30, 16, 50, 32, 20, 42, 28, 14, 36, 22, 12, 20)
                    heights.forEach { h ->
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((if (isRecording) h else 6).dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isRecording) PrimaryGreen else CardBorder)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isRecording) "00:18 • Recording live" else "Tap microphone to record",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isRecording) PrimaryGreen else TextGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Big Mic Button with Pulsing Shadow
                Surface(
                    shape = CircleShape,
                    color = if (isRecording) Color(0xFFD32F2F) else PrimaryGreen,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(68.dp)
                        .clickable {
                            isRecording = !isRecording
                            if (!isRecording && transcript.isEmpty()) {
                                viewModel.setVoiceTranscript("यह 10 इंच की पारंपरिक बस्तर ढोकरा पीतल की मूर्ति है, जिसे बनाने में 3 दिन लगे और 200 रुपये का पीतल लगा।")
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Mic",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Spoken Voice Transcript Field
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voice Transcript",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    if (transcript.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.setVoiceTranscript("") },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Clear", color = TextGray, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = transcript,
                    onValueChange = { viewModel.setVoiceTranscript(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    placeholder = { Text("Speak into the mic or type your product details here...", fontSize = 13.sp, color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = CardBorder,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedContainerColor = BackgroundBeige,
                        focusedContainerColor = BackgroundBeige
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Artisan Presets
                Text(
                    text = "Quick craft presets:",
                    fontSize = 11.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssistChip(
                        onClick = {
                            viewModel.setVoiceTranscript("10 inch Bastar Dhokra brass artifact with traditional tribal bell metal casting. Handcrafted in 3 days.")
                        },
                        label = { Text("Dhokra Brass Figurine", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = {
                            viewModel.setVoiceTranscript("यह 12 इंच की मुल्तानी मिट्टी से बनी ब्लू पॉटरी प्लेट है। इसमें प्राकृतिक रंगों से हस्तकला की गई है।")
                        },
                        label = { Text("Blue Pottery Plate", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = {
                            viewModel.setVoiceTranscript("Solid Sheesham wood hand-carved royal elephant statue, 18x14 cm, eco-friendly lacquer finish.")
                        },
                        label = { Text("Sheesham Elephant", fontSize = 11.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { viewModel.extractEntities() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Extract Details via AI", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Extracted Specifications Card
        if (extracted != null) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryGreenLight),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Extracted Craft Specifications",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryGreenDark
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryGreen
                        ) {
                            Text(
                                text = extracted.category ?: "Handicraft",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecInfoCard(
                            label = "Product Name",
                            value = extracted.productName ?: "Handcrafted Item",
                            modifier = Modifier.weight(1f)
                        )
                        SpecInfoCard(
                            label = "Materials",
                            value = extracted.materials?.joinToString(", ") ?: "Natural Materials",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecInfoCard(
                            label = "Dimensions",
                            value = extracted.dimensions ?: "Standard Size",
                            modifier = Modifier.weight(1f)
                        )
                        SpecInfoCard(
                            label = "Production Time",
                            value = extracted.productionTime ?: "2-3 Days",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SpecInfoCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextGray,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ----------------------------------------------------
// STEP 3: AI Bilingual Catalog
// ----------------------------------------------------
@Composable
fun BilingualCatalogStep(viewModel: AddProductViewModel) {
    val catalog = viewModel.catalogData.value
    var isHindi by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Step Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Step 3: AI Bilingual Catalog Studio",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = "High-converting English & Hindi descriptions, storytelling, and discovery tags.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Segment Switcher (English vs Hindi)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardBeige,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!isHindi) PrimaryGreen else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isHindi = false }
                ) {
                    Text(
                        text = "Global English Catalog",
                        fontSize = 13.sp,
                        fontWeight = if (!isHindi) FontWeight.Bold else FontWeight.Medium,
                        color = if (!isHindi) Color.White else TextDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isHindi) PrimaryGreen else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isHindi = true }
                ) {
                    Text(
                        text = "हिन्दी कैटलॉग (Hindi)",
                        fontSize = 13.sp,
                        fontWeight = if (isHindi) FontWeight.Bold else FontWeight.Medium,
                        color = if (isHindi) Color.White else TextDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (catalog != null) {
            val title = if (isHindi) catalog.hindiTitle else catalog.englishTitle
            val shortDesc = if (isHindi) catalog.hindiShortDescription else catalog.englishShortDescription
            val desc = if (isHindi) catalog.hindiDetailedDescription else catalog.englishDetailedDescription
            val highlights = if (isHindi) {
                listOf("100% प्रामाणिक हस्तशिल्प", "पर्यावरण-अनुकूल प्राकृतिक सामग्री", "स्थानीय कारीगर सहायता")
            } else {
                listOf("100% Authentic Handcrafted Heritage", "Eco-friendly Natural Materials", "Direct Artisan Economic Empowerment")
            }

            // Marketplace Title Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "OPTIMIZED MARKETPLACE TITLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AccentGoldLight
                        ) {
                            Text(
                                text = "SEO Ready",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = title ?: "Handcrafted Artisan Product",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        lineHeight = 22.sp
                    )

                    if (!shortDesc.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = shortDesc,
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Commercial Description Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "COMMERCIAL STORYTELLING & DESCRIPTION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = desc ?: "This handcrafted piece showcases authentic artisanal mastery, sculpted with sustainable natural materials and centuries of traditional heritage.",
                        fontSize = 13.sp,
                        color = TextDark,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Export & B2B Highlights
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "EXPORT & B2B HIGHLIGHTS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    highlights.forEach { highlight ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = highlight,
                                fontSize = 12.sp,
                                color = TextDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Discovery Hashtags
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MARKETPLACE DISCOVERY TAGS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (catalog.tags ?: listOf("Handmade", "IndianCraft", "ArtisanDirect", "EcoFriendly")).forEach { tag ->
                            Surface(
                                color = PrimaryGreenLight,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "#$tag",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryGreenDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Empty State
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Generate Catalog with KarigarAI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    Text(
                        text = "AI will synthesize your voice notes into market-ready copy.",
                        fontSize = 12.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.generateCatalog() },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Generate Bilingual Catalog")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ----------------------------------------------------
// STEP 4: AI Dynamic Pricing Assistant
// ----------------------------------------------------
@Composable
fun AISmartPricingStep(viewModel: AddProductViewModel) {
    val rawMat by viewModel.rawMaterialCost
    val labHours by viewModel.laborHours
    val labRate by viewModel.laborHourlyRate
    val customPrice by viewModel.customPrice
    val pricing = viewModel.pricingData.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Step Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CurrencyRupee,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Step 4: Smart Fair-Wage Pricing",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Data-driven pricing protecting artisan wages, raw materials, and fair market value.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Recommended Price Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, CardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentGoldLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AI Fair Recommendation",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val priceDisplay = if (pricing != null) pricing.suggestedPrice.toInt() else (if (customPrice > 0) customPrice.toInt() else (rawMat + (labHours * labRate) + 200).toInt())
                Text(
                    text = "₹$priceDisplay",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryGreenDark,
                    letterSpacing = (-1).sp
                )

                Text(
                    text = "Suggested Retail & B2B Unit Price",
                    fontSize = 12.sp,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Breakdown Items
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundBeige, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    PricingMetricRow(
                        icon = Icons.Outlined.Inventory2,
                        iconColor = IconBlue,
                        title = "Raw Material Cost",
                        value = "₹${rawMat.toInt()}"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder)
                    PricingMetricRow(
                        icon = Icons.Outlined.Schedule,
                        iconColor = IconPurple,
                        title = "Artisan Labor (${labHours.toInt()}h @ ₹${labRate.toInt()}/h)",
                        value = "₹${(labHours * labRate).toInt()}"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder)
                    PricingMetricRow(
                        icon = Icons.Outlined.TrendingUp,
                        iconColor = PrimaryGreen,
                        title = "Market Demand & Heritage Premium",
                        value = "+25% High"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cost Adjustments & Final Price Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Customize Cost Breakdown",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextDark
                    )

                    TextButton(
                        onClick = { viewModel.calculatePricing() },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = PrimaryGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Recalculate", fontSize = 12.sp, color = PrimaryGreen)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rawMat.toString(),
                        onValueChange = {
                            viewModel.updatePricingValues(
                                it.toDoubleOrNull() ?: 0.0,
                                labHours,
                                labRate,
                                customPrice
                            )
                        },
                        label = { Text("Material (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = BackgroundBeige,
                            focusedContainerColor = BackgroundBeige,
                            unfocusedBorderColor = CardBorder,
                            focusedBorderColor = PrimaryGreen
                        )
                    )

                    OutlinedTextField(
                        value = labHours.toString(),
                        onValueChange = {
                            viewModel.updatePricingValues(
                                rawMat,
                                it.toDoubleOrNull() ?: 0.0,
                                labRate,
                                customPrice
                            )
                        },
                        label = { Text("Labor Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = BackgroundBeige,
                            focusedContainerColor = BackgroundBeige,
                            unfocusedBorderColor = CardBorder,
                            focusedBorderColor = PrimaryGreen
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customPrice.toString(),
                    onValueChange = {
                        viewModel.updatePricingValues(
                            rawMat,
                            labHours,
                            labRate,
                            it.toDoubleOrNull() ?: 0.0
                        )
                    },
                    label = { Text("Final Listing Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = BackgroundBeige,
                        focusedContainerColor = BackgroundBeige,
                        unfocusedBorderColor = CardBorder,
                        focusedBorderColor = PrimaryGreen
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun PricingMetricRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
            )
        }

        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
    }
}

// ----------------------------------------------------
// STEP 5: Inventory & Live Launch Review
// ----------------------------------------------------
@Composable
fun ReviewPublishStep(viewModel: AddProductViewModel) {
    val qty by viewModel.quantity
    val minBulk by viewModel.minBulkOrder
    val imageBase64 by viewModel.imageBase64
    val catalog = viewModel.catalogData.value
    val customPrice by viewModel.customPrice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Step Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RocketLaunch,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Step 5: Review & Publish to Marketplace",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Confirm inventory stock and launch your craft live to global B2B buyers.",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Product Live Preview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (imageBase64.isNotEmpty()) {
                    val imageBitmap = remember(imageBase64) {
                        try {
                            val cleanBase64 = imageBase64.substringAfter("base64,")
                            val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)?.asImageBitmap()
                        } catch (e: Exception) { null }
                    }

                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardBeige)
                    ) {
                        if (imageBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = imageBitmap,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = AccentGoldLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = (catalog?.category ?: "Handicraft").uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = catalog?.englishTitle ?: "Artisan Handcrafted Masterpiece",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "₹${customPrice.toInt()} / unit",
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGreenDark,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Inventory Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Inventory & Wholesale Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qty.toString(),
                        onValueChange = { viewModel.updateInventory(it.toIntOrNull() ?: 0, minBulk) },
                        label = { Text("Available Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = BackgroundBeige,
                            focusedContainerColor = BackgroundBeige,
                            unfocusedBorderColor = CardBorder,
                            focusedBorderColor = PrimaryGreen
                        )
                    )

                    OutlinedTextField(
                        value = minBulk.toString(),
                        onValueChange = { viewModel.updateInventory(qty, it.toIntOrNull() ?: 0) },
                        label = { Text("Min Bulk Units (B2B)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = BackgroundBeige,
                            focusedContainerColor = BackgroundBeige,
                            unfocusedBorderColor = CardBorder,
                            focusedBorderColor = PrimaryGreen
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Pehchan Verification Guarantee Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryGreenLight,
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pehchan Artisan Authenticity",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryGreenDark
                            )
                            Text(
                                text = "Listing will be tagged with government artisan verification badge.",
                                fontSize = 11.sp,
                                color = TextDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// Preset Sample Image
private const val SAMPLE_CRAFT_IMAGE_BASE64 = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEAAAAAAAD/2wBDAAoHBwkHBgoJCAkLCwoMDxkQDw4ODx4WFxIZJCAmJSMgIyIoLTkwKCo2MzIlNEQ0Ozw9QENBJC5FTk1BT1pDQEz/2wBDAQsLCw8NDx0QEB09KSMpPT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT09PT3/wAARCABkAGQDASIAAhEBAxEB/8QAHAABAAIDAQEBAAAAAAAAAAAAAAYHBAUIAwIB/8QAOBAAAQMDAwQHBQYHAQAAAAAAAQIDBAAFEQYHEiExCBMiMkFRYRQVFiNCcYGRM1JTYnKSoSRjcv/EABkBAQADAQEAAAAAAAAAAAAAAAADBAUBAv/EACURAAICAgICAQQDAAAAAAAAAAABAhEDMRIhBEFRYXEFEyIjUv/aAAwDAQACEQMRAD8A2bQ96vj9+vU+ZcXpFuj9zFbYdUFJDqkKUpWeuMFIx/v86nNrvMhO27F0lOd7IVHStSlcc8ifXHnUX2nttxe0i9MjwCqLcH1viSpfE8/DxSnB6BPTz8X+ZlWl9Pvz9C2uBcn3Y4ZZCShkBJcA8jz/AFq9l4XbO4K+yNXjW19mSnkR56orQPEBpIz/AFNYkHVV/jyEut3R8rT5HBSf7dK/debcT2X1zLGgyoqjkxkHDiPgAfdP6YI+dQ4tXKO5wcQ9HWnu1JWOJCh6EeVTxUXHopSlki+y+tGax+8UVTLwSzcUJyrHRKx/wE/A1Lqom2NT7TKh3F1CmltEKV/KUn0UPkaum3zk3GAxLQDwfQFDPTzrJ8jFwdrRdw5Oap7MlQyMH1qv4epF23T10bTKLNxE9bDTZPEg5H9QME58qntwmohQJElYPDDZWcdThIJP/KqnZts+fuiy12UuU2WfauS8/m8Q8R/t8Km8aEZO5aReh2nb+CwdHWWba7YFXR3tbk6AXlhRVgfDPmT5n1P6CQV6Fetc9R5ScnYbb2dKVKUqA4KVKUoCF7U/o2z+xX+SqnJ5qD7U/o2z+xX+SqnJ5q9L5MnjpH4oZFcT71fL9Wq8rUq86oF2T7uNofQn2QYy0OQ/UfU8/8ACr6xVe321vN7u2iR2xDLkcrx6kpwCP1Bz/atL/mSSm19ozs0XKNr7Gv0XtawylidfwFukAohegB/mI8z8Kn5HAAADA8h6VWd73e/gG6RGoP3m3xXS06pS1BXhPCpH41aQ94q/wA8xYfH/R7x41L+x5y7Pz8c0vIjltd/R7j8jBGPFLT/AA9N1VutbJdbS86Y7bT6Ft8yv+lQP9K/Yv12Rvx2T0xZt7b7jJjfwhATyPH18Pnn1PwqXw/dI/sqV9zO5t+WfIV/tVabk2qRataQdTxWS7GylLwAJ4kDByPgU/4VZ8PKX6sUo6Ooz4Xf+i1KVEbPusxqfVrtgs1ukzUtn3p+UBvAP3j16fH4mpdWa006ZcdiUpSuHhSlKgIbtUCNG2cfEK/JVTxVUPoTdCHovTMK0u2x+S7H5+LtwkHioq6da3p37hZ/gcw/s35df8t/w+K+1S45XpHX3tI279/T4K1NybDq7sEaj2aE2W2x53QJ/TqT+p619I3yhKIzZZwH++n8tbOzbqWy7TGoa7fMYcfcShJPiSCTjqeoFSQh5UH8M8fNBt26K1Y2/1k9ITFRa3mHMe7kL7NA+OVD/VXBpbQ7enNNR7YZS5KmxxLyx4eP5R5Cvfc6+zbHpcJtzpafnSEsB0e6E4Kj+vT/AFqh3NUX+1yOaLtLStJ5e4V/86Vd5T8j/O6I+OPxd9s/XqG06N2h5mXbnHWFvHqg+JCf0PXP6msvVG4T1utJch21anFDxLeISlPxA9T+mP71gbb7i3K93EWy6cXS6glp5A4+IdSnj9Pyqp79eJd9u7siW4VlCilAz0SM+WKiUXHI5IqznHjVFrbQ3q4Xy9XF64yVPSUtgK/DCSr0+H5VcZrnLZyWbfrRtnPuyGlNn9eoP/ANyK6N9aqZt2TYnaFepSlViUUpSgI3ZtvLNZX33ozThLwV0cWeI5e5A/469aw1bTWH30ypQ9z3z0+XT9DU2pXam17ONJkTjbaWCEwWWIrgSpOclxR5/qOte+20+y2G5vS0tOOOFtbaVLUVcQsEHj8PlUjpXnJ/YpEK1rp06k067DaUA+2e0ZUTgcwD5n4EZH9656l6UvcV1bLttfcKTjl2fLp8wfWuqjVDTdw9QQdQTYT/YdmiSpDYLY6JCvP16Vd8STb4nmdr2QnTemrxNuzTUSNIZkIIcQpaS2Onxz/avO47X6kt8nslwe2Sf4jKgoH88+tXXZ9TuzpLLMiG22XAcLDuOo+WOvpW/HkKte7KE+SIcWKMlaRTO2W3823XtN0uzPYlkKDDXqFEFPP9MH+9XKnyT+gr90qnOXLZNGCjoUpSoiQUpSgFKUoBSlKAVTW4Wgpi7o7c7ZGMiPJUVutN+6hfU8uP5mrlrnPcjXs4almxrfLcjRIzimiGl8SsjoVK/t0qbx03LsjndG30Vb7hN1A3BfZeZQxlLxcSpPTj1Pwq3x/eqz2l1W/ebZJhXBvt1wglXbk+IIPTH5+XXz/ANqssetdeRz5tPR5g/wS9aUpUEgpSlAKUpQClKUApSlAK5T1bFci6uujbwIX261cT8CSoV1ZWh1RoC1atKHZqXGpaBwTIZODxH5/j6VNgmoStkbVlf7IWt5i0XKc4CGJTyUtAjrwCif7dRViGvCw2OHpu0t22Aghlv3Wo5UonJ5E+eTWTVTNLnNtFjFGoilKVDZKUpSgFKUoBSlKAVQWpdztRM3ua0iZ7MiO8ppDSAnggBRT/X41ftUnrfaGZIvT02y8Vsy3SpbXUcCrrjPwOef192Ku+Hy7siyej32r3Du+qLs9a7gWnkNsKfD/HC/CUpwcevmKvIeVVjtrtsNDokzJzyHp8hIaIazwQjzIGfPqP0qzh5VH5Ffp/B7iT9ilKVXJBSlKAUUpSg//Z"
