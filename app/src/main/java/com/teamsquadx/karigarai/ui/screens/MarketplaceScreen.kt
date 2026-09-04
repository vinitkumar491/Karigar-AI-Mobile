package com.teamsquadx.karigarai.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.teamsquadx.karigarai.data.Product
import com.teamsquadx.karigarai.data.RetrofitClient
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar
import com.teamsquadx.karigarai.ui.theme.*
import kotlinx.coroutines.launch

data class MarketplaceItem(
    val id: String,
    val title: String,
    val artisanName: String,
    val originRegion: String,
    val category: String,
    val price: Double,
    val rating: Double = 4.8,
    val reviewsCount: Int = 24,
    val isGiTagged: Boolean = false,
    val isRawMaterial: Boolean = false,
    val unit: String = "piece",
    val imageUrl: String? = null,
    val description: String = "",
    val materials: List<String> = emptyList(),
    val dimensions: String? = null,
    val weight: String? = null,
    val minBulkOrderQuantity: Int = 5,
    val bulkDiscountPercentage: Double = 10.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    navController: NavController,
    onNavigateBack: () -> Unit = { navController.popBackStack() },
    onOpenMessages: () -> Unit = { navController.navigate("messages") }
) {
    var activeMarketTab by remember { mutableStateOf(0) } // 0: Handcrafted Goods, 1: Raw Materials & Supply
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedItemForDetail by remember { mutableStateOf<MarketplaceItem?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var sortByPriceAsc by remember { mutableStateOf<Boolean?>(null) }
    var isLoadingProducts by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val initialCatalog = remember {
        listOf(
            MarketplaceItem(
                id = "mkt_ganesha_kadam",
                title = "Handcrafted Lord Ganesha Kadam Wood Sculpture (6 Inches)",
                artisanName = "ABC Crafts Guild",
                originRegion = "South Delhi",
                category = "Handicrafts",
                price = 800.0,
                rating = 4.9,
                reviewsCount = 42,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1582738411706-bfc8e691d1c2?w=800&auto=format&fit=crop&q=80",
                description = "Intricately carved Lord Ganesha figurine crafted from fragrant Kadam wood. Features traditional filigree lattice patterns.",
                materials = listOf("Kadam Wood", "Natural Beeswax Finish"),
                dimensions = "6\" H x 4\" W x 3\" D",
                weight = "350 grams"
            ),
            MarketplaceItem(
                id = "mkt_dhokra_musician",
                title = "10\" Bastar Lost-Wax Dhokra Tribal Musician Figurine",
                artisanName = "Ram Lal Baghel",
                originRegion = "Kondagaon, Bastar",
                category = "Metalcraft",
                price = 1850.0,
                rating = 4.9,
                reviewsCount = 38,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=800&auto=format&fit=crop&q=80",
                description = "Authentic tribal bell-metal craft made using the 4,000-year-old lost wax casting technique. Certified GI Tagged.",
                materials = listOf("Bell Metal (Brass & Bronze Alloy)", "Beeswax"),
                dimensions = "8.5\" H x 4\" W",
                weight = "780 grams"
            ),
            MarketplaceItem(
                id = "mkt_madhubani_silk",
                title = "Handpainted Madhubani Mithila Tree of Life Pure Tussar Silk Dupatta",
                artisanName = "Sunita Devi",
                originRegion = "Ranti, Madhubani",
                category = "Textiles",
                price = 3400.0,
                rating = 4.9,
                reviewsCount = 56,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=800&auto=format&fit=crop&q=80",
                description = "Pure handwoven Bhagalpuri Tussar silk stole handpainted with natural plant dyes depicting the iconic Tree of Life.",
                materials = listOf("Pure Tussar Silk", "Natural Botanical Dyes"),
                dimensions = "2.5m x 36\"",
                weight = "190 grams"
            ),
            MarketplaceItem(
                id = "mkt_channapatna_toy",
                title = "Channapatna Eco-Friendly Organic Wooden Stacking Toy Set",
                artisanName = "Rameshwar Acharya",
                originRegion = "Channapatna, Karnataka",
                category = "Woodcraft",
                price = 680.0,
                rating = 4.8,
                reviewsCount = 64,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1596461404969-9ae70f2830c1?w=800&auto=format&fit=crop&q=80",
                description = "Child-safe non-toxic Wrightia Tinctoria wood stacking educational toy hand-turned on traditional lathe.",
                materials = listOf("Sustainable Ivory Wood", "Organic Vegetable Dyes"),
                dimensions = "8\" H x 4.5\" D",
                weight = "450 grams"
            ),
            MarketplaceItem(
                id = "mkt_jaipur_pottery",
                title = "Hand-Painted Jaipur Blue Pottery Wall Plate 12\"",
                artisanName = "Kripal Pottery Guild",
                originRegion = "Jaipur, Rajasthan",
                category = "Pottery",
                price = 1200.0,
                rating = 4.8,
                reviewsCount = 52,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?w=800&auto=format&fit=crop&q=80",
                description = "Crafted with Egyptian paste, glazed and low-fired with traditional cobalt blue natural oxide dyes.",
                materials = listOf("Quartz Powder", "Natural Cobalt Oxide Glaze"),
                dimensions = "12\" Diameter",
                weight = "850 grams"
            ),
            MarketplaceItem(
                id = "mkt_bastar_diya",
                title = "Bastar Tribal Handcrafted Brass Nandi Bull Oil Lamp (Diya)",
                artisanName = "Ram Lal Baghel",
                originRegion = "Kondagaon, Bastar",
                category = "Metalcraft",
                price = 1450.0,
                rating = 4.9,
                reviewsCount = 29,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1513519245088-0e12902e5a38?w=800&auto=format&fit=crop&q=80",
                description = "Traditional ritual brass oil lamp featuring the sacred Nandi bull with bell accents and ornate filigree handle.",
                materials = listOf("Bell Metal Brass"),
                dimensions = "7.0\" L x 5.0\" H",
                weight = "620 grams"
            ),
            MarketplaceItem(
                id = "mkt_sheesham_elephant",
                title = "Pure Sheesham Hand-Carved Royal Jali Elephant",
                artisanName = "Rahimuddin & Sons",
                originRegion = "Saharanpur, Uttar Pradesh",
                category = "Woodcraft",
                price = 1900.0,
                rating = 4.7,
                reviewsCount = 27,
                isGiTagged = false,
                imageUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?w=800&auto=format&fit=crop&q=80",
                description = "Intricate open-work single-block woodcarving featuring an inner baby elephant inside the belly.",
                materials = listOf("Kiln-Dried Sheesham Wood"),
                dimensions = "7\" H x 6\" W",
                weight = "650 grams"
            ),
            MarketplaceItem(
                id = "mkt_pattachitra_scroll",
                title = "Pattachitra Traditional Palm Leaf Scroll Art",
                artisanName = "Niranjan Mohapatra",
                originRegion = "Raghurajpur, Odisha",
                category = "Painting",
                price = 3400.0,
                rating = 5.0,
                reviewsCount = 19,
                isGiTagged = true,
                imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=800&auto=format&fit=crop&q=80",
                description = "Hand-etched onto seasoned palm leaves using natural iron stylus and soot colors.",
                materials = listOf("Seasoned Palm Leaves", "Natural Lampblack Soot"),
                dimensions = "14\" x 20\"",
                weight = "220 grams"
            )
        )
    }

    var handcraftedItems by remember { mutableStateOf(initialCatalog) }

    val rawMaterialItems = remember {
        listOf(
            MarketplaceItem(
                id = "raw_1",
                title = "High-Purity Bell Metal & Brass Scrap Ingots",
                artisanName = "Chhattisgarh Metal Federation",
                originRegion = "Jagdalpur",
                category = "Metals",
                price = 480.0,
                rating = 4.9,
                reviewsCount = 110,
                isGiTagged = false,
                isRawMaterial = true,
                unit = "kg",
                imageUrl = "https://images.unsplash.com/photo-1533090161767-e6ffed986c88?w=800&auto=format&fit=crop&q=80",
                description = "Refined 80:20 copper-tin alloy suitable for lost-wax and sand casting. Subsidized for artisan cooperatives."
            ),
            MarketplaceItem(
                id = "raw_2",
                title = "Fine Refined Multani Clay & Quartz Powder",
                artisanName = "Rajasthan Mineral Coop",
                originRegion = "Bikaner",
                category = "Clay",
                price = 280.0,
                rating = 4.8,
                reviewsCount = 45,
                isGiTagged = false,
                isRawMaterial = true,
                unit = "25kg bag",
                imageUrl = "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261?w=800&auto=format&fit=crop&q=80",
                description = "High-plasticity white earthenware clay ready for wheel pottery and blue pottery glaze base."
            ),
            MarketplaceItem(
                id = "raw_3",
                title = "Seasoned Sheesham Wood Blocks (Cut to Size)",
                artisanName = "Forest Development Corp",
                originRegion = "Saharanpur",
                category = "Wood",
                price = 850.0,
                rating = 4.7,
                reviewsCount = 32,
                isGiTagged = false,
                isRawMaterial = true,
                unit = "cu ft",
                imageUrl = "https://images.unsplash.com/photo-1546484396-fb3fc6f95f98?w=800&auto=format&fit=crop&q=80",
                description = "Kiln-dried, pest-treated Indian rosewood blocks with rich grain texture for artisan carving."
            ),
            MarketplaceItem(
                id = "raw_4",
                title = "Handcrafted Corrugated Shipping Boxes (Pack of 50)",
                artisanName = "EcoPackaging India",
                originRegion = "Surat",
                category = "Packaging",
                price = 750.0,
                rating = 4.9,
                reviewsCount = 89,
                isGiTagged = false,
                isRawMaterial = true,
                unit = "50 pk",
                imageUrl = "https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=800&auto=format&fit=crop&q=80",
                description = "5-ply heavy-duty shock absorption boxes with bio-degradable honeycomb paper wrapping."
            )
        )
    }

    fun fetchLiveProducts() {
        coroutineScope.launch {
            isLoadingProducts = true
            try {
                val response = RetrofitClient.apiService.getMarketplaceProducts(status = null)
                if (response.isSuccessful && response.body()?.success == true) {
                    val apiProds = response.body()?.products ?: emptyList()
                    if (apiProds.isNotEmpty()) {
                        val mapped = apiProds.map { p ->
                            MarketplaceItem(
                                id = p.id ?: p._id ?: "mkt_${p.name.hashCode()}",
                                title = p.name,
                                artisanName = p.artisanName?.takeIf { it.isNotBlank() } ?: "Master Craftsman",
                                originRegion = p.artisanLocation?.takeIf { it.isNotBlank() } ?: p.artisanState ?: "India",
                                category = p.category?.takeIf { it.isNotBlank() } ?: "Handicrafts",
                                price = p.price ?: p.suggestedPrice ?: 1200.0,
                                rating = 4.8,
                                reviewsCount = p.viewsCount ?: p.inquiriesCount ?: 18,
                                isGiTagged = p.tags?.any { it.contains("GI", ignoreCase = true) } == true || true,
                                imageUrl = p.enhancedImage ?: p.originalImage ?: p.imageGallery?.firstOrNull() ?: "https://images.unsplash.com/photo-1582738411706-bfc8e691d1c2?w=800&auto=format&fit=crop&q=80",
                                description = p.description ?: p.shortDescription ?: "Authentic handcrafted craftwork with traditional cultural techniques.",
                                materials = p.materials ?: listOf("Natural Artisan Materials"),
                                dimensions = p.dimensions,
                                weight = p.weight,
                                minBulkOrderQuantity = p.minBulkOrderQuantity ?: 5,
                                bulkDiscountPercentage = p.bulkDiscountPercentage ?: 10.0
                            )
                        }

                        // Merge by id so no duplicates
                        val existingIds = mapped.map { it.id }.toSet()
                        val uniqueInitial = initialCatalog.filterNot { it.id in existingIds || mapped.any { m -> m.title.equals(it.title, ignoreCase = true) } }
                        handcraftedItems = mapped + uniqueInitial
                    }
                }
            } catch (e: Exception) {
                // Keep default items gracefully
            } finally {
                isLoadingProducts = false
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchLiveProducts()
    }

    val currentList = if (activeMarketTab == 0) handcraftedItems else rawMaterialItems

    val filteredItems = currentList.filter { item ->
        val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) ||
                item.artisanName.contains(searchQuery, ignoreCase = true) ||
                item.originRegion.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)

        val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
        matchesSearch && matchesCategory
    }.let { list ->
        when (sortByPriceAsc) {
            true -> list.sortedBy { it.price }
            false -> list.sortedByDescending { it.price }
            null -> list
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = SurfaceWhite,
                shadowElevation = 1.dp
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
                                color = BackgroundBeige,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.testTag("marketplace_back_button")
                                ) {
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
                                    text = "Marketplace",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextDark,
                                    letterSpacing = (-0.3).sp
                                )
                                Text(
                                    text = "Explore products from other artisans to understand market pricing",
                                    fontSize = 11.sp,
                                    color = TextGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Filter Button matching web
                        OutlinedButton(
                            onClick = { showFilterSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FilterList,
                                contentDescription = "Filter",
                                tint = TextDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Filter",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                    }

                    // Main Segmented Tab
                    TabRow(
                        selectedTabIndex = activeMarketTab,
                        containerColor = SurfaceWhite,
                        contentColor = PrimaryGreen,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[activeMarketTab]),
                                color = PrimaryGreen,
                                height = 3.dp
                            )
                        },
                        divider = { HorizontalDivider(color = CardBorder) }
                    ) {
                        Tab(
                            selected = activeMarketTab == 0,
                            onClick = {
                                activeMarketTab = 0
                                selectedCategory = "All"
                            },
                            text = {
                                Text(
                                    "✨ Handcrafted Goods (${handcraftedItems.size})",
                                    fontWeight = if (activeMarketTab == 0) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        )
                        Tab(
                            selected = activeMarketTab == 1,
                            onClick = {
                                activeMarketTab = 1
                                selectedCategory = "All"
                            },
                            text = {
                                Text(
                                    "📦 Raw Materials Hub",
                                    fontWeight = if (activeMarketTab == 1) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        )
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
            // Search Bar & Filter Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (activeMarketTab == 0) "Search craft, artisan, region..." else "Search clay, brass, timber, packing...",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextGray, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = BackgroundBeige,
                        unfocusedContainerColor = BackgroundBeige
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("marketplace_search_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Chips
                val categories = if (activeMarketTab == 0) {
                    listOf("All", "Handicrafts", "Metalcraft", "Textiles", "Woodcraft", "Pottery", "Painting", "Clay & Pottery")
                } else {
                    listOf("All", "Metals", "Clay", "Wood", "Packaging")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory.equals(cat, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) PrimaryGreen else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else CardBorder),
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = CardBorder)

            // Main Product Grid
            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = TextGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No products found matching your search",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try clearing filters or search terms",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = "All"
                                sortByPriceAsc = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        MarketplaceWebStyleCard(
                            item = item,
                            onClick = { selectedItemForDetail = item }
                        )
                    }
                }
            }
        }
    }

    // Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sort & Filter",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    TextButton(
                        onClick = {
                            selectedCategory = "All"
                            sortByPriceAsc = null
                            showFilterSheet = false
                        }
                    ) {
                        Text("Reset", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Price Sorting", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = sortByPriceAsc == true,
                        onClick = { sortByPriceAsc = if (sortByPriceAsc == true) null else true },
                        label = { Text("Price: Low to High") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = sortByPriceAsc == false,
                        onClick = { sortByPriceAsc = if (sortByPriceAsc == false) null else false },
                        label = { Text("Price: High to Low") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Detail Bottom Sheet
    selectedItemForDetail?.let { item ->
        MarketplaceDetailSheet(
            item = item,
            onDismiss = { selectedItemForDetail = null },
            onContactArtisan = {
                selectedItemForDetail = null
                onOpenMessages()
            }
        )
    }
}

@Composable
fun MarketplaceWebStyleCard(
    item: MarketplaceItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("marketplace_card_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Product Image Container with Top-Right Price Tag
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .background(Color(0xFFF1F5F9))
            ) {
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(CardBeige, PrimaryGreenLight.copy(alpha = 0.5f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.category.lowercase()) {
                                "metal craft", "metalcraft", "metals" -> Icons.Outlined.Shield
                                "pottery", "clay & pottery", "clay" -> Icons.Outlined.Eco
                                "woodcraft", "wood" -> Icons.Outlined.Park
                                "textiles", "handloom" -> Icons.Outlined.Checkroom
                                "packaging" -> Icons.Outlined.Inventory2
                                else -> Icons.Outlined.Palette
                            },
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // Top-Right Price Pill Badge (Matching Web Version)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "₹${String.format("%,.0f", item.price)}${if (item.isRawMaterial) "/${item.unit}" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Optional GI Tag in Top Left
                if (item.isGiTagged) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AccentGold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("GI TAG", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Card Body matching Web Version layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // Category Label (Uppercase Bold Indigo / Teal)
                Text(
                    text = item.category.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5),
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Product Title
                Text(
                    text = item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                    modifier = Modifier.height(34.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))

                // Artisan Info (Avatar Initials + Name + Location)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Avatar Circle with Initials
                    val initials = item.artisanName.split(" ")
                        .mapNotNull { it.firstOrNull()?.toString() }
                        .take(2)
                        .joinToString("")
                        .uppercase()

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFB45309).copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (initials.isNotBlank()) initials else "AR",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.artisanName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.originRegion,
                            fontSize = 9.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceDetailSheet(
    item: MarketplaceItem,
    onDismiss: () -> Unit,
    onContactArtisan: () -> Unit
) {
    val context = LocalContext.current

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
            // Hero Photo
            if (!item.imageUrl.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Category & GI Tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.category.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5),
                    letterSpacing = 0.8.sp
                )

                if (item.isGiTagged) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentGoldLight,
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = AccentGold, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GI Certified Heritage", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentGold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Artisan Card Info
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BackgroundBeige,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryGreen,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.artisanName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Origin: ${item.originRegion}",
                            fontSize = 11.sp,
                            color = TextGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Price Breakdown Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("B2B Benchmark Price", fontSize = 11.sp, color = TextGray)
                        Text(
                            text = "₹${String.format("%,.0f", item.price)}${if (item.isRawMaterial) "/${item.unit}" else ""}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = PrimaryGreenDark
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Min Bulk MOQ", fontSize = 11.sp, color = TextGray)
                        Text(
                            text = "${item.minBulkOrderQuantity} units (${item.bulkDiscountPercentage.toInt()}% off)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Craft Specifications & Story",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.description,
                fontSize = 13.sp,
                color = TextGray,
                lineHeight = 18.sp
            )

            if (item.materials.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Materials: ${item.materials.joinToString(", ")}", fontSize = 12.sp, color = TextDark, fontWeight = FontWeight.SemiBold)
            }
            if (!item.dimensions.isNullOrBlank()) {
                Text("Dimensions: ${item.dimensions}", fontSize = 12.sp, color = TextDark)
            }
            if (!item.weight.isNullOrBlank()) {
                Text("Weight: ${item.weight}", fontSize = 12.sp, color = TextDark)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Button
            Button(
                onClick = onContactArtisan,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    Icons.Outlined.Chat,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (item.isRawMaterial) "Contact Material Supplier" else "Inquire with Artisan Guild",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
