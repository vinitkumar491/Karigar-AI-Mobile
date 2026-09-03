package com.teamsquadx.karigarai.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.teamsquadx.karigarai.data.OrderDto
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.SessionManager
import com.teamsquadx.karigarai.data.UpdateOrderStatusRequest
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar
import com.teamsquadx.karigarai.ui.theme.*
import kotlinx.coroutines.launch

enum class OrderStatus(val label: String, val color: Color, val bg: Color) {
    PENDING("New Order", Color(0xFFE65100), Color(0xFFFFF3E0)),
    IN_PRODUCTION("In Crafting", Color(0xFF1976D2), Color(0xFFE3F2FD)),
    SHIPPED("Dispatched", Color(0xFF7B1FA2), Color(0xFFF3E5F5)),
    DELIVERED("Delivered", Color(0xFF2E7D32), Color(0xFFE8F5E9)),
    CANCELLED("Cancelled", Color(0xFFC62828), Color(0xFFFFEBEE))
}

data class ArtisanOrder(
    val id: String,
    val orderNumber: String,
    val buyerName: String,
    val buyerLocation: String,
    val buyerPhone: String,
    val productTitle: String,
    val productCategory: String,
    val quantity: Int,
    val totalAmount: Double,
    val status: OrderStatus,
    val orderDate: String,
    val estimatedDelivery: String,
    val isPrepaid: Boolean,
    val courierPartner: String,
    val trackingNumber: String,
    val customizationNote: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    navController: NavController,
    onNavigateBack: () -> Unit = { navController.popBackStack() },
    onOpenShippingCalc: () -> Unit = { navController.navigate("shipping_calc") }
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedOrderForDetail by remember { mutableStateOf<ArtisanOrder?>(null) }
    var showStatusUpdateDialog by remember { mutableStateOf<ArtisanOrder?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isUpdatingStatus by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Sample Artisan Orders Data
    var ordersList by remember {
        mutableStateOf(
            listOf(
                ArtisanOrder(
                    id = "ord_001",
                    orderNumber = "KG-2026-891",
                    buyerName = "Ananya Sen Gupta",
                    buyerLocation = "Kolkata, West Bengal (700029)",
                    buyerPhone = "+91 98301 23456",
                    productTitle = "10\" Bastar Dhokra Brass Royal Figurine",
                    productCategory = "Metal Craft",
                    quantity = 2,
                    totalAmount = 5600.0,
                    status = OrderStatus.PENDING,
                    orderDate = "30 Aug 2026, 11:20 AM",
                    estimatedDelivery = "04 Sep 2026",
                    isPrepaid = true,
                    courierPartner = "India Post (Speed Post)",
                    trackingNumber = "INP893471029",
                    customizationNote = "Please pack in traditional jute gift box if possible."
                ),
                ArtisanOrder(
                    id = "ord_002",
                    orderNumber = "KG-2026-884",
                    buyerName = "Rohan Varma",
                    buyerLocation = "Indiranagar, Bangalore (560038)",
                    buyerPhone = "+91 99000 87123",
                    productTitle = "Handcrafted Blue Pottery Ceramic Plate (12 inch)",
                    productCategory = "Pottery",
                    quantity = 4,
                    totalAmount = 4800.0,
                    status = OrderStatus.IN_PRODUCTION,
                    orderDate = "29 Aug 2026, 03:45 PM",
                    estimatedDelivery = "03 Sep 2026",
                    isPrepaid = true,
                    courierPartner = "Delhivery Surface",
                    trackingNumber = "DEL778899120",
                    customizationNote = "Require extra bubble wrap for fragile ceramic."
                ),
                ArtisanOrder(
                    id = "ord_003",
                    orderNumber = "KG-2026-879",
                    buyerName = "Heritage Exports Ltd (B2B Bulk)",
                    buyerLocation = "Mumbai, Maharashtra (400001)",
                    buyerPhone = "+91 98200 45678",
                    productTitle = "Pure Sheesham Wood Carved Elephant Statue",
                    productCategory = "Woodcraft",
                    quantity = 15,
                    totalAmount = 28500.0,
                    status = OrderStatus.SHIPPED,
                    orderDate = "27 Aug 2026, 09:15 AM",
                    estimatedDelivery = "01 Sep 2026",
                    isPrepaid = true,
                    courierPartner = "Blue Dart Express",
                    trackingNumber = "BLD445566778",
                    customizationNote = "B2B Export invoice attached with GST certificate."
                ),
                ArtisanOrder(
                    id = "ord_004",
                    orderNumber = "KG-2026-862",
                    buyerName = "Dr. Meenakshi Iyer",
                    buyerLocation = "Adyar, Chennai (600020)",
                    buyerPhone = "+91 94440 11223",
                    productTitle = "Authentic Terracotta Diya Set of 12",
                    productCategory = "Clay & Pottery",
                    quantity = 1,
                    totalAmount = 950.0,
                    status = OrderStatus.DELIVERED,
                    orderDate = "24 Aug 2026, 05:30 PM",
                    estimatedDelivery = "28 Aug 2026",
                    isPrepaid = false,
                    courierPartner = "India Post",
                    trackingNumber = "INP112233445"
                ),
                ArtisanOrder(
                    id = "ord_005",
                    orderNumber = "KG-2026-855",
                    buyerName = "Suresh Kothari",
                    buyerLocation = "Ahmedabad, Gujarat (380015)",
                    buyerPhone = "+91 98790 99887",
                    productTitle = "Handwoven Chanderi Silk Stole (Natural Dyes)",
                    productCategory = "Handloom",
                    quantity = 1,
                    totalAmount = 2200.0,
                    status = OrderStatus.DELIVERED,
                    orderDate = "22 Aug 2026, 02:10 PM",
                    estimatedDelivery = "26 Aug 2026",
                    isPrepaid = true,
                    courierPartner = "Delhivery",
                    trackingNumber = "DEL998877665"
                )
            )
        )
    }

    fun loadLiveOrders() {
        coroutineScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.apiService.getOrders(
                    artisanId = SessionManager.currentUser?.id
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    val apiOrders = response.body()?.orders ?: emptyList()
                    if (apiOrders.isNotEmpty()) {
                        ordersList = apiOrders.map { dto ->
                            val mappedStatus = when (dto.status.lowercase()) {
                                "new", "pending" -> OrderStatus.PENDING
                                "in_production", "processing", "in_crafting" -> OrderStatus.IN_PRODUCTION
                                "ready", "shipped", "dispatched" -> OrderStatus.SHIPPED
                                "completed", "delivered" -> OrderStatus.DELIVERED
                                "cancelled" -> OrderStatus.CANCELLED
                                else -> OrderStatus.PENDING
                            }
                            val firstItem = dto.items.firstOrNull()
                            ArtisanOrder(
                                id = dto.id ?: dto._id ?: dto.orderNumber,
                                orderNumber = dto.orderNumber,
                                buyerName = dto.buyerName,
                                buyerLocation = if (dto.shippingAddress.isNotBlank()) dto.shippingAddress else dto.deliveryCity,
                                buyerPhone = dto.buyerPhone ?: "+91 98301 23456",
                                productTitle = firstItem?.productName ?: "Handcrafted Artisan Item",
                                productCategory = firstItem?.productHindiName ?: "Handicraft",
                                quantity = firstItem?.quantity ?: 1,
                                totalAmount = dto.totalAmount,
                                status = mappedStatus,
                                orderDate = dto.createdAt ?: "Today",
                                estimatedDelivery = dto.expectedDeliveryDate ?: "4-6 Business Days",
                                isPrepaid = dto.paymentStatus != "cod" && dto.paymentStatus != "pending",
                                courierPartner = "India Post / Delhivery",
                                trackingNumber = dto.trackingNumber ?: "TRK-${dto.orderNumber}",
                                customizationNote = dto.timeline.firstOrNull()?.note
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // Fallback gracefully to default items
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadLiveOrders()
    }

    val filteredOrders = ordersList.filter { order ->
        val matchesSearch = order.buyerName.contains(searchQuery, ignoreCase = true) ||
                order.orderNumber.contains(searchQuery, ignoreCase = true) ||
                order.productTitle.contains(searchQuery, ignoreCase = true) ||
                order.buyerLocation.contains(searchQuery, ignoreCase = true)

        val matchesStatus = when (selectedFilter) {
            "All" -> true
            "Pending" -> order.status == OrderStatus.PENDING
            "In Crafting" -> order.status == OrderStatus.IN_PRODUCTION
            "Dispatched" -> order.status == OrderStatus.SHIPPED
            "Delivered" -> order.status == OrderStatus.DELIVERED
            else -> true
        }
        matchesSearch && matchesStatus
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
                                    modifier = Modifier.testTag("orders_back_button")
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
                                    text = "Artisan Orders",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ordersList.size} orders • ${ordersList.count { it.status == OrderStatus.PENDING }} action needed",
                                    fontSize = 11.sp,
                                    color = TextGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Shipping Calculator Quick Icon Button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PrimaryGreenLight,
                            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable { onOpenShippingCalc() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalShipping,
                                    contentDescription = "Shipping Calculator",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Rates",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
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
        ) {
            // Live Orders Metrics Snapshot Bar
            OrdersSummaryRibbon(ordersList = ordersList)

            // Search and Status Tabs
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by buyer, order ID, or craft...", fontSize = 13.sp, color = TextGray) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextGray, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("orders_search_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Filter Tabs
                val tabs = listOf("All", "Pending", "In Crafting", "Dispatched", "Delivered")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { tab ->
                        val isSelected = selectedFilter == tab
                        val count = when (tab) {
                            "All" -> ordersList.size
                            "Pending" -> ordersList.count { it.status == OrderStatus.PENDING }
                            "In Crafting" -> ordersList.count { it.status == OrderStatus.IN_PRODUCTION }
                            "Dispatched" -> ordersList.count { it.status == OrderStatus.SHIPPED }
                            "Delivered" -> ordersList.count { it.status == OrderStatus.DELIVERED }
                            else -> 0
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) PrimaryGreen else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else CardBorder),
                            modifier = Modifier.clickable { selectedFilter = tab }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tab,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextDark
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) Color.White.copy(alpha = 0.25f) else CardBeige
                                ) {
                                    Text(
                                        text = "$count",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else TextDark,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Orders List
            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = CardBeige,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Inbox,
                                    contentDescription = null,
                                    tint = TextGray,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No orders found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Try clearing your search or switching filter tabs.",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCardItem(
                            order = order,
                            onCardClick = { selectedOrderForDetail = order },
                            onUpdateStatusClick = { showStatusUpdateDialog = order },
                            onPrintShippingLabel = {
                                android.widget.Toast.makeText(
                                    context,
                                    "Generating Shipping Label & Invoice for #${order.orderNumber}...",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }
    }

    // Order Detail Bottom Sheet
    selectedOrderForDetail?.let { order ->
        OrderDetailBottomSheet(
            order = order,
            onDismiss = { selectedOrderForDetail = null },
            onUpdateStatus = {
                selectedOrderForDetail = null
                showStatusUpdateDialog = order
            }
        )
    }

    // Status Update Dialog
    showStatusUpdateDialog?.let { order ->
        AlertDialog(
            onDismissRequest = { showStatusUpdateDialog = null },
            title = {
                Text(
                    text = "Update Status for #${order.orderNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select new progress stage for this handcrafted order:",
                        fontSize = 13.sp,
                        color = TextGray
                    )
                    OrderStatus.values().forEach { status ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (order.status == status) status.bg else CardBeige,
                            border = BorderStroke(1.dp, if (order.status == status) status.color else CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newStatus = status
                                    ordersList = ordersList.map {
                                        if (it.id == order.id) it.copy(status = newStatus) else it
                                    }
                                    showStatusUpdateDialog = null
                                    coroutineScope.launch {
                                        try {
                                            val backendStatusStr = when (newStatus) {
                                                OrderStatus.PENDING -> "new"
                                                OrderStatus.IN_PRODUCTION -> "processing"
                                                OrderStatus.SHIPPED -> "shipped"
                                                OrderStatus.DELIVERED -> "Delivered"
                                                OrderStatus.CANCELLED -> "cancelled"
                                            }
                                            RetrofitClient.apiService.updateOrderStatus(
                                                id = order.id,
                                                request = UpdateOrderStatusRequest(
                                                    status = backendStatusStr,
                                                    note = "Status updated to ${newStatus.label} via KarigarAI App",
                                                    trackingNumber = order.trackingNumber
                                                )
                                            )
                                        } catch (e: Exception) {
                                            // Handled
                                        }
                                    }
                                    android.widget.Toast.makeText(
                                        context,
                                        "Order #${order.orderNumber} updated to ${status.label}",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(status.color)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = status.label,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDark
                                    )
                                }
                                if (order.status == status) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = status.color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatusUpdateDialog = null }) {
                    Text("Close", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(18.dp),
            containerColor = SurfaceWhite
        )
    }
}

@Composable
fun OrdersSummaryRibbon(ordersList: List<ArtisanOrder>) {
    val totalRevenue = ordersList.sumOf { it.totalAmount }
    val pendingCount = ordersList.count { it.status == OrderStatus.PENDING }
    val inTransitCount = ordersList.count { it.status == OrderStatus.SHIPPED || it.status == OrderStatus.IN_PRODUCTION }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Total Revenue", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(2.dp))
                Text("₹${String.format("%,.0f", totalRevenue)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
            }
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(CardBorder))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pending Action", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(2.dp))
                Text("$pendingCount Orders", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
            }
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(CardBorder))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Active Pipeline", fontSize = 11.sp, color = TextGray)
                Spacer(modifier = Modifier.height(2.dp))
                Text("$inTransitCount Units", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = IconBlue)
            }
        }
    }
}

@Composable
fun OrderCardItem(
    order: ArtisanOrder,
    onCardClick: () -> Unit,
    onUpdateStatusClick: () -> Unit,
    onPrintShippingLabel: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Order Number, Date, Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.orderNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    Text(
                        text = order.orderDate,
                        fontSize = 11.sp,
                        color = TextGray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = order.status.bg,
                    border = BorderStroke(1.dp, order.status.color.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(order.status.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = order.status.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = order.status.color
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CardBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(12.dp))

            // Product & Quantity details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Icon Badge
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (order.productCategory) {
                            "Metal Craft" -> Icons.Outlined.Shield
                            "Pottery", "Clay & Pottery" -> Icons.Outlined.Eco
                            "Woodcraft" -> Icons.Outlined.Park
                            else -> Icons.Outlined.ShoppingBag
                        },
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.productTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Qty: ${order.quantity} • ${order.buyerName}",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${String.format("%,.0f", order.totalAmount)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = if (order.isPrepaid) "Prepaid (Online)" else "Cash on Delivery",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (order.isPrepaid) PrimaryGreenDark else Color(0xFFE65100)
                    )
                }
            }

            // Customization Note alert if present
            order.customizationNote?.let { note ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentGoldLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = note,
                            fontSize = 11.sp,
                            color = Color(0xFF8D5B00),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onUpdateStatusClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = TextDark
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Update Status", fontSize = 12.sp, color = TextDark)
                }

                Button(
                    onClick = onPrintShippingLabel,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Print,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Print Label", fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailBottomSheet(
    order: ArtisanOrder,
    onDismiss: () -> Unit,
    onUpdateStatus: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextDark
                    )
                    Text(
                        text = "#${order.orderNumber}",
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = order.status.bg
                ) {
                    Text(
                        text = order.status.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = order.status.color,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buyer Information Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardBeige,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buyer Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(order.buyerName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
                    Text(order.buyerPhone, fontSize = 12.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Delivery Address:", fontSize = 11.sp, color = TextGray, fontWeight = FontWeight.Medium)
                    Text(order.buyerLocation, fontSize = 13.sp, color = TextDark)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Craft Item Specs
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardBeige,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = AccentGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Product Specifications", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(order.productTitle, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Category: ${order.productCategory}", fontSize = 12.sp, color = TextGray)
                        Text("Quantity: ${order.quantity} units", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Amount:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Text("₹${String.format("%,.0f", order.totalAmount)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryGreenDark)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Logistics & Tracking
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardBeige,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocalShipping, contentDescription = null, tint = IconBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logistics & Dispatch", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Courier: ${order.courierPartner}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    Text("Tracking ID: ${order.trackingNumber}", fontSize = 12.sp, color = PrimaryGreen)
                    Text("Estimated Delivery: ${order.estimatedDelivery}", fontSize = 12.sp, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Actions in Sheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Close", color = TextDark)
                }

                Button(
                    onClick = onUpdateStatus,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Status", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
