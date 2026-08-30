package com.teamsquadx.karigarai.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.teamsquadx.karigarai.ui.theme.*
import com.teamsquadx.karigarai.ui.viewmodels.AddProductViewModel
import androidx.compose.ui.graphics.asImageBitmap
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
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Catalog Studio", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomActions(
                currentStep = currentStep,
                isLoading = isLoading,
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
            StepProgressBar(currentStep)
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp).align(Alignment.TopCenter)
                    )
                }

                when (currentStep) {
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

@Composable
fun StepProgressBar(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val steps = listOf("Photo", "Voice", "Catalog", "Pricing", "Publish")
        steps.forEachIndexed { index, title ->
            val stepNum = index + 1
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (currentStep >= stepNum) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentStep > stepNum) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text(text = stepNum.toString(), color = if (currentStep == stepNum) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = title,
                    fontSize = 10.sp,
                    color = if (currentStep >= stepNum) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(2.dp)
                        .background(if (currentStep > stepNum) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@Composable
fun BottomActions(currentStep: Int, isLoading: Boolean, onNext: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryGreen)
                Spacer(modifier = Modifier.width(16.dp))
                Text("AI is processing...", color = PrimaryGreen, style = MaterialTheme.typography.bodyMedium)
            } else {
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    val label = if (currentStep == 5) "Publish Live to B2B Marketplace" else "Next Step >"
                    Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AIPhotoStudioStep(viewModel: AddProductViewModel) {
    val context = LocalContext.current
    val imageBase64 by viewModel.imageBase64
    val backgroundStyle by viewModel.backgroundStyle

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos)
            val bytes = baos.toByteArray()
            val base64 = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT)
            viewModel.setImageData(base64)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        Text("Step 1: Capture or Select Product Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("AI enhances lighting, removes background clutter, and creates studio-grade imagery.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { launcher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                Text("Upload Photo")
            }
            OutlinedButton(
                onClick = { /* Mock a preset image for MVP */ 
                    viewModel.setImageData("data:image/jpeg;base64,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") 
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGreen),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Use Sample")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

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
            
            Box(modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(16.dp)).background(Color.Black)) {
                if (imageBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = imageBitmap,
                        contentDescription = "Selected Product",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("Error loading image", color = Color.Red, modifier = Modifier.align(Alignment.Center))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Select AI Studio Backdrop:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            val backgrounds = listOf(
                "studio_white" to "Pure Studio White",
                "warm_ambient" to "Warm Ambient Glow",
                "minimal_lifestyle" to "Minimal Lifestyle"
            )

            backgrounds.forEach { (id, name) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.setBackgroundStyle(id) }
                        .background(if (backgroundStyle == id) PrimaryGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = backgroundStyle == id,
                        onClick = { viewModel.setBackgroundStyle(id) },
                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                    )
                    Text(text = name, modifier = Modifier.padding(start = 8.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.enhanceImage() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                Text("Enhance with AI Vision")
            }
        }
    }
}

@Composable
fun VoiceDescriptionStep(viewModel: AddProductViewModel) {
    val transcript by viewModel.voiceTranscript
    val extracted = viewModel.extractedEntities.value
    var isRecording by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBF7)) // Light beige background from screenshot
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Describe your product in your language", fontSize = 16.sp, color = Color.DarkGray, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 24.dp))

        // Recording Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Mock Waveform
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val heights = listOf(10, 15, 25, 12, 30, 45, 20, 60, 35, 15, 40, 25, 55, 30, 20, 10, 15)
                        heights.forEach { h ->
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(h.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isRecording) PrimaryGreen else Color.LightGray)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(if (isRecording) "00:18" else "00:00", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(if (isRecording) "Recording..." else "Tap to Record", fontSize = 14.sp, color = PrimaryGreen, fontWeight = FontWeight.Medium)
                }
            }

            // Language Dropdown Tag (overlapping top of card)
            Surface(
                modifier = Modifier.align(Alignment.TopCenter),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF0EBE1),
                shadowElevation = 1.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Hindi", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp).padding(start = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Big Mic Button
        Surface(
            shape = CircleShape,
            color = PrimaryGreen,
            shadowElevation = 8.dp,
            modifier = Modifier
                .size(72.dp)
                .clickable { isRecording = !isRecording }
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(Icons.Default.Mic, contentDescription = "Mic", tint = Color.White, modifier = Modifier.size(36.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // AI Generated Description Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Spoken Voice Transcript", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(bottom = 12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
                            Surface(color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp) {
                                Text("English", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                            }
                            Text("Hindi", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        }
                        
                        OutlinedTextField(
                            value = transcript,
                            onValueChange = { viewModel.setVoiceTranscript(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .padding(12.dp),
                            maxLines = 4,
                            placeholder = { Text("Transcript will appear here after recording...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { /* Handle edit */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp).padding(end = 4.dp))
                    Text("Edit Transcript")
                }
            }
        }
        
        // Sample Chips (Keep these for testing)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Or choose a sample voice note:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = { viewModel.setVoiceTranscript("This is a 12 inch bamboo basket made by Kondagaon artisans. It takes 2 days to make.") },
                label = { Text("Bamboo Basket") }
            )
            AssistChip(
                onClick = { viewModel.setVoiceTranscript("यह नीली पॉटरी प्लेट है, 10 इंच की, मुल्तानी मिट्टी से बनी है। 150 रुपये कच्चा माल लगता है।") },
                label = { Text("Blue Pottery") }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { viewModel.extractEntities() },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
            Text("Extract Details via AI", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        if (extracted != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.05f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                        Text(" AI-Extracted Craft Specifications:", fontWeight = FontWeight.Bold, color = PrimaryGreen, modifier = Modifier.padding(start = 8.dp))
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(color = PrimaryGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                            Text(extracted.category ?: "Handicrafts", fontSize = 10.sp, color = PrimaryGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp)) {
                            Text("Product Name", fontSize = 10.sp, color = Color.Gray)
                            Text(extracted.productName ?: "Unknown", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp)) {
                            Text("Materials", fontSize = 10.sp, color = Color.Gray)
                            Text(extracted.materials?.joinToString(", ") ?: "N/A", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp)) {
                            Text("Dimensions", fontSize = 10.sp, color = Color.Gray)
                            Text(extracted.dimensions ?: "N/A", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp)) {
                            Text("Production Time", fontSize = 10.sp, color = Color.Gray)
                            Text(extracted.productionTime ?: "N/A", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BilingualCatalogStep(viewModel: AddProductViewModel) {
    val catalog = viewModel.catalogData.value
    var isHindi by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Step 3: AI Bilingual Catalog", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("AI generated high-converting Hindi & English titles, bullet points, and SEO metadata.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TabRow(selectedTabIndex = if (isHindi) 1 else 0, modifier = Modifier.width(280.dp), containerColor = Color.Transparent) {
                Tab(selected = !isHindi, onClick = { isHindi = false }, text = { Text("Global English Catalog", fontWeight = FontWeight.Bold) })
                Tab(selected = isHindi, onClick = { isHindi = true }, text = { Text("In हिन्दी कैटलॉग (Hindi)", fontWeight = FontWeight.Bold) })
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (catalog != null) {
            val title = if (isHindi) catalog.hindiTitle else catalog.englishTitle
            val desc = if (isHindi) catalog.hindiDetailedDescription else catalog.englishDetailedDescription
            val highlights = if (isHindi) listOf("प्रीमियम गुणवत्ता", "उत्कृष्ट शिल्प कौशल", "इको-फ्रेंडली सामग्री") else listOf("Premium Quality", "Exquisite Craftsmanship", "Eco-friendly material")
            
            Text("MARKETPLACE TITLE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
            Text(title ?: "", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
            
            Text("COMMERCIAL DESCRIPTION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(desc ?: "", fontSize = 13.sp, modifier = Modifier.padding(12.dp))
            }

            Text("EXPORT HIGHLIGHTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)) {
                highlights.forEach { point ->
                    Row(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text("•", color = PrimaryGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                        Text(point, fontSize = 13.sp)
                    }
                }
            }
            
            Text("SEO & MARKETPLACE DISCOVERY TAGS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(modifier = Modifier.padding(top = 8.dp, bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (catalog.tags ?: emptyList()).forEach { tag ->
                    Surface(color = PrimaryGreen.copy(alpha = 0.1f), shape = RoundedCornerShape(16.dp)) {
                        Text("#$tag", fontSize = 11.sp, color = PrimaryGreen, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No catalog data available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.generateCatalog() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Generate Bilingual Catalog")
                }
            }
        }
    }
}

@Composable
fun AISmartPricingStep(viewModel: AddProductViewModel) {
    val rawMat by viewModel.rawMaterialCost
    val labHours by viewModel.laborHours
    val customPrice by viewModel.customPrice
    val pricing = viewModel.pricingData.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBF7))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (pricing != null) {
            Text("Recommended Price", fontSize = 16.sp, color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))
            Text("₹ ${pricing.suggestedPrice.toInt()}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text("Based on market analysis", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))

            // Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Market Trend
                    PricingRowItem(
                        icon = Icons.Default.TrendingUp,
                        iconColor = Color(0xFF4CAF50),
                        title = "Market Trend",
                        subtitle = pricing.confidence ?: "High Demand",
                        value = ""
                    )
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))
                    
                    // Material Cost
                    PricingRowItem(
                        icon = Icons.Default.Inventory,
                        iconColor = Color(0xFF26A69A),
                        title = "Material Cost",
                        subtitle = null,
                        value = "₹ ${rawMat.toInt()}"
                    )
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))
                    
                    // Competitor Price
                    PricingRowItem(
                        icon = Icons.Default.Storefront,
                        iconColor = Color(0xFFFFA726),
                        title = "Competitor Price",
                        subtitle = null,
                        value = if (pricing.recommendedRange != null) "₹ ${pricing.recommendedRange.min.toInt()} - ₹ ${pricing.recommendedRange.max.toInt()}" else "₹ ${pricing.suggestedPrice.toInt()}"
                    )
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF0F0F0))
                    
                    // Profit Margin
                    val profitMargin = if (pricing.suggestedPrice > 0) {
                        ((pricing.suggestedPrice - rawMat) / pricing.suggestedPrice * 100).toInt()
                    } else 0
                    
                    PricingRowItem(
                        icon = Icons.Default.Lightbulb,
                        iconColor = Color(0xFFFF7043),
                        title = "Your Profit Margin",
                        subtitle = null,
                        value = "$profitMargin%"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Rationale Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), // Light green
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Why this price?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(pricing.explanation ?: "This price is recommended based on current market trends, similar product analysis and raw material cost.", fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Adjust Cost & Labor Breakdown:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                TextButton(onClick = { viewModel.calculatePricing() }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Recalculate", fontSize = 12.sp)
                }
            }
        } else {
            Text("Step 4: AI Dynamic Pricing Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            Text("Enter your costs to get data-driven price recommendations factoring materials, artisan labor hours, and B2B benchmarks.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp).align(Alignment.Start))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = rawMat.toString(),
                onValueChange = { viewModel.updatePricingValues(it.toDoubleOrNull() ?: 0.0, labHours, viewModel.laborHourlyRate.value, customPrice) },
                label = { Text("Material Cost (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
            OutlinedTextField(
                value = customPrice.toString(),
                onValueChange = { viewModel.updatePricingValues(rawMat, labHours, viewModel.laborHourlyRate.value, it.toDoubleOrNull() ?: 0.0) },
                label = { Text("Final Price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
        }

        if (pricing == null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { viewModel.calculatePricing() },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Calculate AI Smart Pricing", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PricingRowItem(icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color, title: String, subtitle: String?, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(iconColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            if (subtitle != null) {
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
        if (value.isNotEmpty()) {
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun ReviewPublishStep(viewModel: AddProductViewModel) {
    val qty by viewModel.quantity
    val minBulk by viewModel.minBulkOrder
    val imageBase64 by viewModel.imageBase64
    val catalog = viewModel.catalogData.value
    val customPrice by viewModel.customPrice

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Step 5: Inventory & Live Publishing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Set available inventory quantities, bulk order minimums, and launch your listing.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp)) {
                if (imageBase64.isNotEmpty()) {
                    val imageBitmap = remember(imageBase64) {
                        try {
                            val imageBytes = Base64.decode(imageBase64.substringAfter("base64,"), Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)?.asImageBitmap()
                        } catch (e: Exception) { null }
                    }
                    if (imageBitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = imageBitmap,
                            contentDescription = null,
                            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Surface(color = PrimaryGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                        Text(catalog?.category ?: "Handicrafts", fontSize = 10.sp, color = PrimaryGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    Text(catalog?.englishTitle ?: "Handcrafted Item", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                    Text(catalog?.englishShortDescription ?: "Detailed description of the artisan product.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp), maxLines = 2)
                    Text("₹${customPrice} / unit", fontWeight = FontWeight.Bold, color = PrimaryGreen, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = qty.toString(),
                onValueChange = { viewModel.updateInventory(it.toIntOrNull() ?: 0, minBulk) },
                label = { Text("Available Inventory Stock") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = "10",
                onValueChange = { },
                label = { Text("Low Stock Alert Threshold") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = minBulk.toString(),
                onValueChange = { viewModel.updateInventory(qty, it.toIntOrNull() ?: 0) },
                label = { Text("Min Bulk Order Quantity (B2B)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = "12",
                onValueChange = { },
                label = { Text("Wholesale Bulk Discount (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
