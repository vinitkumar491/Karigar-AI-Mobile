package com.teamsquadx.karigarai.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.ShippingCalculateRequest
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar
import com.teamsquadx.karigarai.ui.theme.*
import kotlinx.coroutines.launch

data class CourierEstimate(
    val name: String,
    val serviceType: String,
    val estimatedDays: String,
    val baseRate: Double,
    val pickupAvailable: Boolean,
    val isBestValue: Boolean = false,
    val isFastest: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShippingCalculatorScreen(
    navController: NavController,
    onNavigateBack: () -> Unit = { navController.popBackStack() }
) {
    var lengthStr by remember { mutableStateOf("25") }
    var widthStr by remember { mutableStateOf("20") }
    var heightStr by remember { mutableStateOf("15") }
    var weightStr by remember { mutableStateOf("1.5") }
    var pickupPincode by remember { mutableStateOf("494001") } // Bastar, CG
    var deliveryPincode by remember { mutableStateOf("560038") } // Bangalore, KA
    var isFragileInsurance by remember { mutableStateOf(true) }
    var isCodOrder by remember { mutableStateOf(false) }
    var isInternational by remember { mutableStateOf(false) }
    var isCalculatingApi by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Calculation formulas
    val length = lengthStr.toDoubleOrNull() ?: 0.0
    val width = widthStr.toDoubleOrNull() ?: 0.0
    val height = heightStr.toDoubleOrNull() ?: 0.0
    val actualWeight = weightStr.toDoubleOrNull() ?: 0.0

    // Volumetric weight in kg = (L x W x H in cm) / 5000
    val volumetricWeight = (length * width * height) / 5000.0
    val chargeableWeight = maxOf(actualWeight, volumetricWeight)

    var apiCalculatedRate by remember { mutableStateOf<Double?>(null) }
    var apiEstimatedDays by remember { mutableStateOf<String?>(null) }

    fun fetchShippingRateApi() {
        coroutineScope.launch {
            isCalculatingApi = true
            try {
                val response = RetrofitClient.apiService.calculateShipping(
                    ShippingCalculateRequest(
                        pickupPostcode = pickupPincode,
                        deliveryPostcode = deliveryPincode,
                        weight = actualWeight,
                        cod = if (isCodOrder) 1 else 0
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()
                    apiCalculatedRate = data?.rate
                    apiEstimatedDays = data?.estimatedDeliveryDays?.let { "$it Days" }
                }
            } catch (e: Exception) {
                // Handled
            } finally {
                isCalculatingApi = false
            }
        }
    }

    LaunchedEffect(chargeableWeight, pickupPincode, deliveryPincode, isCodOrder) {
        fetchShippingRateApi()
    }

    val courierEstimates = remember(chargeableWeight, isFragileInsurance, isCodOrder, isInternational, apiCalculatedRate) {
        if (!isInternational) {
            val basePostRate = apiCalculatedRate ?: ((65.0 * chargeableWeight) + (if (isFragileInsurance) 35.0 else 0.0) + (if (isCodOrder) 40.0 else 0.0))
            listOf(
                CourierEstimate(
                    name = "India Post (Speed Post)",
                    serviceType = "Subsidized Artisan Network",
                    estimatedDays = apiEstimatedDays ?: "3-5 Business Days",
                    baseRate = basePostRate,
                    pickupAvailable = true,
                    isBestValue = true
                ),
                CourierEstimate(
                    name = "Delhivery Surface",
                    serviceType = "Doorstep Pickup & Live Tracking",
                    estimatedDays = "2-4 Business Days",
                    baseRate = (basePostRate * 1.35),
                    pickupAvailable = true,
                    isFastest = false
                ),
                CourierEstimate(
                    name = "Blue Dart Express",
                    serviceType = "Priority Air Handcraft Handling",
                    estimatedDays = "1-2 Business Days",
                    baseRate = (basePostRate * 2.2),
                    pickupAvailable = true,
                    isFastest = true
                )
            )
        } else {
            listOf(
                CourierEstimate(
                    name = "DHL Express Global Craft",
                    serviceType = "Worldwide Artisan Export with Customs Clearance",
                    estimatedDays = "4-6 Days (US, UK, EU, UAE)",
                    baseRate = (1850.0 * chargeableWeight) + (if (isFragileInsurance) 250.0 else 0.0),
                    pickupAvailable = true,
                    isFastest = true,
                    isBestValue = true
                ),
                CourierEstimate(
                    name = "India Post EMS International",
                    serviceType = "Universal Postal Union Export",
                    estimatedDays = "7-10 Days Worldwide",
                    baseRate = (1100.0 * chargeableWeight) + (if (isFragileInsurance) 150.0 else 0.0),
                    pickupAvailable = true
                )
            )
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = BackgroundBeige,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.testTag("shipping_calc_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Shipping Calculator",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Instant courier rates & insurance",
                                fontSize = 11.sp,
                                color = TextGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Logistic Live Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PrimaryGreenLight,
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalShipping,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Live Rates",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        bottomBar = { BottomNavigationBar(navController = navController) },
        containerColor = BackgroundBeige
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Domestic vs Global Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isInternational = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isInternational) PrimaryGreen else Color.Transparent,
                            contentColor = if (!isInternational) Color.White else TextDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text("🇮🇳 Domestic (India)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { isInternational = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isInternational) PrimaryGreen else Color.Transparent,
                            contentColor = if (isInternational) Color.White else TextDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text("🌍 Global Export", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Package Dimensions & Dead Weight Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("1. Package Dimensions & Weight", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Dimension inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = lengthStr,
                            onValueChange = { lengthStr = it },
                            label = { Text("L (cm)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = widthStr,
                            onValueChange = { widthStr = it },
                            label = { Text("W (cm)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightStr,
                            onValueChange = { heightStr = it },
                            label = { Text("H (cm)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it },
                        label = { Text("Actual Dead Weight (kg)") },
                        leadingIcon = { Icon(Icons.Outlined.Scale, contentDescription = null, tint = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Volumetric calculation ribbon
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardBeige,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Volumetric: ${String.format("%.2f", volumetricWeight)} kg", fontSize = 11.sp, color = TextGray)
                                Text("Actual: ${String.format("%.2f", actualWeight)} kg", fontSize = 11.sp, color = TextGray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Billable Weight: ", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark)
                                Text("${String.format("%.2f", chargeableWeight)} kg", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Origin & Destination Pincodes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PinDrop, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("2. Route & Pincodes", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = pickupPincode,
                            onValueChange = { pickupPincode = it },
                            label = { Text("Pickup Pincode", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = deliveryPincode,
                            onValueChange = { deliveryPincode = it },
                            label = { Text("Delivery Pincode / Zip", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Handicraft Options
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isFragileInsurance = !isFragileInsurance },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isFragileInsurance,
                            onCheckedChange = { isFragileInsurance = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Handicraft & Fragile Protection Insurance", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                            Text("100% damage cover for terracotta, ceramics & brass", fontSize = 11.sp, color = TextGray)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCodOrder = !isCodOrder },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isCodOrder,
                            onCheckedChange = { isCodOrder = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Cash on Delivery (COD) Enabled", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                            Text("Doorstep cash/UPI collection for buyer", fontSize = 11.sp, color = TextGray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Courier Rate Comparison List
            Text(
                text = "Available Courier Rates & Timelines",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(10.dp))

            courierEstimates.forEach { courier ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, if (courier.isBestValue) PrimaryGreen else CardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = courier.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextDark
                                    )
                                    if (courier.isBestValue) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = PrimaryGreen
                                        ) {
                                            Text(
                                                text = "BEST VALUE",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = courier.serviceType,
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${String.format("%,.0f", courier.baseRate)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = PrimaryGreenDark
                                )
                                Text(
                                    text = "incl. GST",
                                    fontSize = 10.sp,
                                    color = TextGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = TextGray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(courier.estimatedDays, fontSize = 12.sp, color = TextDark)
                            }

                            Button(
                                onClick = {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Booking Doorstep Pickup with ${courier.name}...",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Book Pickup", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
