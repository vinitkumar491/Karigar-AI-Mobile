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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.teamsquadx.karigarai.data.InquiryDto
import com.teamsquadx.karigarai.data.MessageDto
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.data.SessionManager
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar
import com.teamsquadx.karigarai.ui.theme.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val sender: String, // "buyer", "artisan", "system"
    val text: String,
    val timestamp: String,
    val translatedText: String? = null
)

data class BuyerThread(
    val id: String,
    val buyerName: String,
    val buyerRole: String, // "Domestic Collector", "Export Wholesaler", "Retail Buyer"
    val avatarColor: Color,
    val relatedProduct: String,
    val lastMessage: String,
    val timestamp: String,
    val unreadCount: Int,
    val isVerifiedBuyer: Boolean,
    val messages: List<ChatMessage>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    navController: NavController,
    onNavigateBack: () -> Unit = { navController.popBackStack() }
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("All") }
    var activeThread by remember { mutableStateOf<BuyerThread?>(null) }
    var currentReplyText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var threads by remember {
        mutableStateOf(
            listOf(
                BuyerThread(
                    id = "thread_1",
                    buyerName = "Ananya Sen Gupta",
                    buyerRole = "Art Collector (Kolkata)",
                    avatarColor = Color(0xFFE91E63),
                    relatedProduct = "10\" Bastar Dhokra Brass Royal Figurine",
                    lastMessage = "Can this be customized in 15-inch size for our temple altar?",
                    timestamp = "10:30 AM",
                    unreadCount = 2,
                    isVerifiedBuyer = true,
                    messages = listOf(
                        ChatMessage("m1", "buyer", "Namaste! I loved the 10-inch Dhokra figurine in your catalog.", "10:15 AM"),
                        ChatMessage("m2", "buyer", "Can this be customized in 15-inch size for our temple altar?", "10:30 AM", "क्या इसे हमारे मंदिर के लिए 15 इंच के आकार में बनाया जा सकता है?")
                    )
                ),
                BuyerThread(
                    id = "thread_2",
                    buyerName = "Heritage Exports Ltd (Vikram Rao)",
                    buyerRole = "Verified B2B Exporter (Mumbai)",
                    avatarColor = Color(0xFF1976D2),
                    relatedProduct = "Pure Sheesham Wood Carved Elephant",
                    lastMessage = "Order #KG-2026-879 dispatched. Need 50 more units by next month.",
                    timestamp = "Yesterday",
                    unreadCount = 0,
                    isVerifiedBuyer = true,
                    messages = listOf(
                        ChatMessage("m3", "buyer", "We received the sample for the Sheesham Elephant.", "Yesterday, 2:00 PM"),
                        ChatMessage("m4", "artisan", "Glad you liked the craft finish. We use natural wood wax.", "Yesterday, 2:45 PM"),
                        ChatMessage("m5", "buyer", "Order #KG-2026-879 dispatched. Need 50 more units by next month.", "Yesterday, 4:10 PM")
                    )
                ),
                BuyerThread(
                    id = "thread_3",
                    buyerName = "Suresh Kothari",
                    buyerRole = "Retail Buyer (Ahmedabad)",
                    avatarColor = Color(0xFFD84315),
                    relatedProduct = "Handcrafted Blue Pottery Plate (12 inch)",
                    lastMessage = "Is the ceramic microwave and dishwasher safe?",
                    timestamp = "28 Aug",
                    unreadCount = 1,
                    isVerifiedBuyer = false,
                    messages = listOf(
                        ChatMessage("m6", "buyer", "Is the ceramic microwave and dishwasher safe?", "28 Aug, 11:20 AM", "क्या यह चीनी मिट्टी के बर्तन माइक्रोवेव और डिशवॉशर सुरक्षित हैं?")
                    )
                ),
                BuyerThread(
                    id = "thread_4",
                    buyerName = "Dr. Meenakshi Iyer",
                    buyerRole = "Heritage Enthusiast (Chennai)",
                    avatarColor = Color(0xFF7B1FA2),
                    relatedProduct = "Terracotta Diya Set of 12",
                    lastMessage = "The package arrived safely with great eco-packing!",
                    timestamp = "26 Aug",
                    unreadCount = 0,
                    isVerifiedBuyer = true,
                    messages = listOf(
                        ChatMessage("m7", "buyer", "The package arrived safely with great eco-packing!", "26 Aug, 6:00 PM")
                    )
                )
            )
        )
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            isLoading = true
            try {
                val inqResponse = RetrofitClient.apiService.getInquiries(
                    artisanId = SessionManager.currentUser?.id
                )
                if (inqResponse.isSuccessful && inqResponse.body()?.success == true) {
                    val inquiries = inqResponse.body()?.inquiries ?: emptyList()
                    if (inquiries.isNotEmpty()) {
                        val colorList = listOf(
                            Color(0xFFE91E63),
                            Color(0xFF1976D2),
                            Color(0xFFD84315),
                            Color(0xFF7B1FA2),
                            Color(0xFF2E7D32),
                            Color(0xFF00897B),
                            Color(0xFF6D4C41)
                        )

                        // Group inquiries by buyer to prevent duplicate repeating threads
                        val groupedByBuyer = inquiries.groupBy { inq ->
                            val org = inq.buyerOrg?.trim().orEmpty()
                            val name = inq.buyerName.trim()
                            if (org.isNotBlank()) org else name
                        }

                        val apiThreads = groupedByBuyer.entries.mapIndexed { idx, (buyerDisplayName, buyerInqs) ->
                            val sortedInqs = buyerInqs.sortedBy { it.createdAt ?: "" }
                            val latestInq = sortedInqs.last()
                            val color = colorList[idx % colorList.size]

                            // Build unique messages list for this buyer thread
                            val messageList = mutableListOf<ChatMessage>()
                            val seenTexts = mutableSetOf<String>()

                            sortedInqs.forEach { inq ->
                                val cleanMsg = inq.message.trim().ifBlank {
                                    "Inquiry for ${inq.quantity} units of ${inq.productName}"
                                }
                                val dedupeKey = "${inq.productName}_$cleanMsg"
                                if (!seenTexts.contains(dedupeKey)) {
                                    seenTexts.add(dedupeKey)
                                    messageList.add(
                                        ChatMessage(
                                            id = "m_${inq.id ?: inq._id ?: idx}_buyer",
                                            sender = "buyer",
                                            text = if (sortedInqs.size > 1) "[${inq.productName} - ${inq.quantity} units]: $cleanMsg" else cleanMsg,
                                            timestamp = inq.createdAt?.take(10) ?: "Today"
                                        )
                                    )
                                }

                                inq.quotation?.let { q ->
                                    val quotText = "Quotation Sent: ₹${String.format("%,.0f", q.unitPrice)}/unit • Total ₹${String.format("%,.0f", q.totalAmount)}${if (!q.artisanNotes.isNullOrBlank()) "\nNote: ${q.artisanNotes}" else ""}"
                                    messageList.add(
                                        ChatMessage(
                                            id = "m_${inq.id ?: inq._id ?: idx}_artisan_q",
                                            sender = "artisan",
                                            text = quotText,
                                            timestamp = q.quotedAt?.take(10) ?: inq.createdAt?.take(10) ?: "Today"
                                        )
                                    )
                                }
                            }

                            val productSummary = if (sortedInqs.size == 1) {
                                latestInq.productName
                            } else {
                                "${sortedInqs.size} Inquired Items (${sortedInqs.map { it.productName.take(18) }.distinct().joinToString(", ")}...)"
                            }

                            val lastMsgText = messageList.lastOrNull()?.text ?: latestInq.message.ifBlank { "Requested quotation for ${latestInq.quantity} units" }

                            BuyerThread(
                                id = latestInq.id ?: latestInq._id ?: "buyer_thread_$idx",
                                buyerName = buyerDisplayName,
                                buyerRole = latestInq.buyerType ?: if (latestInq.quantity >= 20) "B2B Wholesale Buyer" else "Retail Buyer",
                                avatarColor = color,
                                relatedProduct = productSummary,
                                lastMessage = lastMsgText,
                                timestamp = latestInq.createdAt?.take(10) ?: "Recent",
                                unreadCount = sortedInqs.count { it.status == "pending" },
                                isVerifiedBuyer = true,
                                messages = messageList
                            )
                        }

                        threads = apiThreads
                    }
                }
            } catch (e: Exception) {
                // Keep default threads on failure
            } finally {
                isLoading = false
            }
        }
    }

    val filteredThreads = threads.filter { thread ->
        val matchesSearch = thread.buyerName.contains(searchQuery, ignoreCase = true) ||
                thread.relatedProduct.contains(searchQuery, ignoreCase = true) ||
                thread.lastMessage.contains(searchQuery, ignoreCase = true)

        val matchesTab = when (selectedTab) {
            "All" -> true
            "Unread" -> thread.unreadCount > 0
            "B2B Wholesale" -> thread.buyerRole.contains("Exporter", ignoreCase = true) || thread.buyerRole.contains("B2B", ignoreCase = true)
            "Retail" -> !thread.buyerRole.contains("Exporter", ignoreCase = true)
            else -> true
        }
        matchesSearch && matchesTab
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
                                modifier = Modifier.testTag("messages_back_button")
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
                                text = "Buyer Inquiries & Chat",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val totalUnread = threads.sumOf { it.unreadCount }
                            Text(
                                text = if (totalUnread > 0) "$totalUnread unread messages • AI Active" else "All conversations up to date",
                                fontSize = 11.sp,
                                color = if (totalUnread > 0) PrimaryGreenDark else TextGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AccentGoldLight,
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                text = "Auto-Reply",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold,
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
        ) {
            // Search Input & Filter Tabs
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search inquiries, buyer names, products...", fontSize = 13.sp, color = TextGray) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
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
                        .testTag("messages_search_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                val tabs = listOf("All", "Unread", "B2B Wholesale", "Retail")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { tab ->
                        val isSelected = selectedTab == tab
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) PrimaryGreen else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else CardBorder),
                            modifier = Modifier.clickable { selectedTab = tab }
                        ) {
                            Text(
                                text = tab,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Thread List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredThreads, key = { it.id }) { thread ->
                    ThreadCardItem(
                        thread = thread,
                        onClick = {
                            // Mark as read
                            threads = threads.map {
                                if (it.id == thread.id) it.copy(unreadCount = 0) else it
                            }
                            activeThread = thread
                        }
                    )
                }
            }
        }
    }

    // Active Chat Dialog / Bottom Sheet
    activeThread?.let { thread ->
        ActiveChatDialog(
            thread = thread,
            replyText = currentReplyText,
            onReplyTextChange = { currentReplyText = it },
            onSend = { text ->
                if (text.isNotBlank()) {
                    val newMessage = ChatMessage(
                        id = "msg_${System.currentTimeMillis()}",
                        sender = "artisan",
                        text = text,
                        timestamp = "Just now"
                    )
                    threads = threads.map {
                        if (it.id == thread.id) {
                            it.copy(
                                messages = it.messages + newMessage,
                                lastMessage = text,
                                timestamp = "Just now"
                            )
                        } else it
                    }
                    activeThread = activeThread?.copy(
                        messages = activeThread!!.messages + newMessage,
                        lastMessage = text
                    )
                    currentReplyText = ""
                }
            },
            onDismiss = { activeThread = null }
        )
    }
}

@Composable
fun ThreadCardItem(
    thread: BuyerThread,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(thread.avatarColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = thread.buyerName.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = thread.avatarColor,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = thread.buyerName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        if (thread.isVerifiedBuyer) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = IconBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = thread.timestamp,
                        fontSize = 11.sp,
                        color = TextGray
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Product Pill
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CardBeige,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "Item: ${thread.relatedProduct}",
                        fontSize = 10.sp,
                        color = TextGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = thread.lastMessage,
                        fontSize = 12.sp,
                        color = if (thread.unreadCount > 0) TextDark else TextGray,
                        fontWeight = if (thread.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (thread.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${thread.unreadCount}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveChatDialog(
    thread: BuyerThread,
    replyText: String,
    onReplyTextChange: (String) -> Unit,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BackgroundBeige,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .imePadding()
        ) {
            // Chat Header
            Surface(
                color = SurfaceWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(thread.avatarColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = thread.buyerName.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = thread.avatarColor,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(thread.buyerName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            Text(thread.buyerRole, fontSize = 11.sp, color = TextGray)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextDark)
                    }
                }
            }

            // Message History
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Item Header Reminder
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardBeige,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Regarding: ${thread.relatedProduct}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextDark
                            )
                        }
                    }
                }

                items(thread.messages) { msg ->
                    val isMe = msg.sender == "artisan"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMe) 16.dp else 4.dp,
                                bottomEnd = if (isMe) 4.dp else 16.dp
                            ),
                            color = if (isMe) PrimaryGreen else SurfaceWhite,
                            border = if (isMe) null else BorderStroke(1.dp, CardBorder),
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    color = if (isMe) Color.White else TextDark
                                )

                                msg.translatedText?.let { trans ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🌐 $trans",
                                        fontSize = 11.sp,
                                        color = if (isMe) Color.White.copy(alpha = 0.8f) else Color(0xFF689F38),
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.timestamp,
                                    fontSize = 9.sp,
                                    color = if (isMe) Color.White.copy(alpha = 0.7f) else TextGray,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            // AI Smart Reply Suggestions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentGold, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Quick Suggestions:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentGold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val suggestions = listOf(
                        "Yes, custom dimensions are possible! It will take 4 days.",
                        "Our metal craft uses authentic Bastar lost-wax bell metal.",
                        "We can offer 15% discount for 20+ wholesale units.",
                        "Dispatched safely with multi-layer bubble wrap & eco-box."
                    )
                    suggestions.forEach { sug ->
                        SuggestionChip(
                            onClick = { onSend(sug) },
                            label = { Text(sug, fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                }
            }

            // Input Bar
            Surface(
                color = SurfaceWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = onReplyTextChange,
                        placeholder = {
                            Text(
                                "Write message in Hindi or English...",
                                fontSize = 13.sp,
                                color = TextGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = TextDark,
                            fontWeight = FontWeight.Normal
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        minLines = 1,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = CardBorder,
                            focusedContainerColor = CardBeige,
                            unfocusedContainerColor = CardBeige,
                            cursorColor = PrimaryGreen,
                            focusedPlaceholderColor = TextGray,
                            unfocusedPlaceholderColor = TextGray
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { onSend(replyText) },
                        enabled = replyText.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = PrimaryGreen,
                            disabledContainerColor = PrimaryGreen.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
