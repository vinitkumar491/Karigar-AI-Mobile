package com.teamsquadx.karigarai.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.teamsquadx.karigarai.data.Product
import com.teamsquadx.karigarai.ui.components.BottomNavigationBar
import com.teamsquadx.karigarai.ui.theme.*
import com.teamsquadx.karigarai.ui.viewmodels.ProductSortOption
import com.teamsquadx.karigarai.ui.viewmodels.ProductsViewModel
import com.teamsquadx.karigarai.utils.ImageUtils.toAbsoluteUrl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    navController: NavController,
    onNavigateBack: () -> Unit,
    onAddProductClick: () -> Unit,
    viewModel: ProductsViewModel = viewModel()
) {
    val context = LocalContext.current
    val products by viewModel.filteredProducts
    val isLoading by viewModel.isLoading
    val error by viewModel.error
    val searchQuery by viewModel.searchQuery
    val selectedTab by viewModel.selectedTab
    val sortOption by viewModel.sortOption
    val isGridView by viewModel.isGridView
    val selectedCategory by viewModel.selectedCategory

    val totalCount by viewModel.totalCount
    val activeCount by viewModel.activeCount
    val inactiveCount by viewModel.inactiveCount
    val soldOutCount by viewModel.soldOutCount
    val totalViews by viewModel.totalViews
    val totalCatalogValue by viewModel.totalCatalogValue

    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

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
                                IconButton(onClick = onNavigateBack) {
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
                                    text = "My Catalog",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "$totalCount products listed",
                                    fontSize = 12.sp,
                                    color = TextGray
                                )
                            }
                        }

                        // Right Top Actions
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // View Toggle (Grid / List)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(42.dp)
                            ) {
                                IconButton(onClick = { viewModel.toggleViewMode() }) {
                                    Icon(
                                        imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                                        contentDescription = "Toggle View",
                                        tint = PrimaryGreen
                                    )
                                }
                            }

                            // Sort Action
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, CardBorder),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    IconButton(onClick = { showSortMenu = true }) {
                                        Icon(
                                            imageVector = Icons.Default.Sort,
                                            contentDescription = "Sort Products",
                                            tint = TextDark
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false },
                                    modifier = Modifier.background(SurfaceWhite)
                                ) {
                                    ProductSortOption.values().forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = option.displayName,
                                                    fontWeight = if (sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (sortOption == option) PrimaryGreen else TextDark
                                                )
                                            },
                                            onClick = {
                                                viewModel.updateSortOption(option)
                                                showSortMenu = false
                                            },
                                            leadingIcon = {
                                                if (sortOption == option) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryGreen)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddProductClick,
                containerColor = PrimaryGreen,
                contentColor = SurfaceWhite,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Product", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add New Product",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp
                )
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
            // Summary Analytics Metrics Ribbon
            ArtisanCatalogMetricsRibbon(
                totalProducts = totalCount,
                activeProducts = activeCount,
                totalViews = totalViews,
                catalogValue = totalCatalogValue
            )

            // Search Bar & Filter Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, CardBorder),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search by craft, material, name...",
                                    color = TextGray,
                                    fontSize = 14.sp
                                )
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 14.sp,
                                    color = TextDark,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.updateSearchQuery("") },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = TextGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Filter Button with Active Indicator
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selectedCategory != null) PrimaryGreen else SurfaceWhite,
                    border = BorderStroke(1.dp, if (selectedCategory != null) PrimaryGreen else CardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(46.dp)
                        .clickable { showFilterSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.FilterAlt,
                            contentDescription = "Filter",
                            tint = if (selectedCategory != null) SurfaceWhite else TextDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Tabs / Status Filter Pills
            val tabs = listOf(
                "All" to totalCount,
                "Active" to activeCount,
                "Inactive" to inactiveCount,
                "Sold Out" to soldOutCount
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { (tabTitle, count) ->
                    val isSelected = selectedTab == tabTitle
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { viewModel.updateSelectedTab(tabTitle) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) PrimaryGreen else SurfaceWhite,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) PrimaryGreen else CardBorder
                        ),
                        shadowElevation = if (isSelected) 2.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tabTitle,
                                color = if (isSelected) SurfaceWhite else TextDark,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) SurfaceWhite.copy(alpha = 0.25f) else CardBeige
                            ) {
                                Text(
                                    text = "$count",
                                    color = if (isSelected) SurfaceWhite else TextGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Category Filter Indicator Chip
            if (selectedCategory != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtered by: ",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentGoldLight,
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.4f)),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCategory ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentGold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear category filter",
                                tint = AccentGold,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { viewModel.setCategoryFilter(null) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Product Content List / Grid
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = PrimaryGreen,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Loading your handcrafted catalog...",
                                    fontSize = 13.sp,
                                    color = TextGray
                                )
                            }
                        }
                    }
                    error != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = error ?: "Failed to load products",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.fetchProducts() },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                    products.isEmpty() -> {
                        EmptyCatalogView(
                            searchQuery = searchQuery,
                            onClearSearch = {
                                viewModel.updateSearchQuery("")
                                viewModel.setCategoryFilter(null)
                                viewModel.updateSelectedTab("All")
                            },
                            onAddProductClick = onAddProductClick
                        )
                    }
                    isGridView -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 90.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(products, key = { it.id ?: it._id ?: it.name }) { product ->
                                ProductGridCard(
                                    product = product,
                                    onClick = { selectedProductForDetail = product },
                                    onToggleStatus = { viewModel.toggleProductStatus(product.id ?: product._id) },
                                    onDelete = { productToDelete = product }
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 90.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(products, key = { it.id ?: it._id ?: it.name }) { product ->
                                ProductListCardRedesigned(
                                    product = product,
                                    onClick = { selectedProductForDetail = product },
                                    onToggleStatus = {
                                        viewModel.toggleProductStatus(product.id ?: product._id)
                                        Toast.makeText(context, "Status updated", Toast.LENGTH_SHORT).show()
                                    },
                                    onDelete = { productToDelete = product }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Product Quick Detail Bottom Sheet
    selectedProductForDetail?.let { product ->
        ProductDetailBottomSheet(
            product = product,
            onDismiss = { selectedProductForDetail = null },
            onToggleStatus = {
                viewModel.toggleProductStatus(product.id ?: product._id)
                selectedProductForDetail = null
                Toast.makeText(context, "Product status updated", Toast.LENGTH_SHORT).show()
            },
            onAddProductClick = onAddProductClick
        )
    }

    // Filter Sheet
    if (showFilterSheet) {
        CatalogFilterBottomSheet(
            currentCategory = selectedCategory,
            onSelectCategory = { category ->
                viewModel.setCategoryFilter(category)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }

    // Delete Confirmation Dialog
    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete Product", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove \"${product.name}\" from your catalog?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProduct(product.id ?: product._id)
                        productToDelete = null
                        Toast.makeText(context, "Product removed", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Cancel", color = TextDark)
                }
            },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ----------------------------------------------------
// Metrics Ribbon Component
// ----------------------------------------------------
@Composable
fun ArtisanCatalogMetricsRibbon(
    totalProducts: Int,
    activeProducts: Int,
    totalViews: Int,
    catalogValue: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetricBadge(
            icon = Icons.Outlined.Inventory2,
            iconColor = PrimaryGreen,
            value = "$totalProducts",
            label = "Total Items"
        )
        MetricBadge(
            icon = Icons.Outlined.CheckCircle,
            iconColor = PrimaryGreen,
            value = "$activeProducts",
            label = "Live Listings"
        )
        MetricBadge(
            icon = Icons.Outlined.Visibility,
            iconColor = IconBlue,
            value = "$totalViews",
            label = "Buyer Views"
        )
        MetricBadge(
            icon = Icons.Outlined.CurrencyRupee,
            iconColor = IconOrange,
            value = "₹${catalogValue.toInt()}",
            label = "Catalog Value"
        )
    }
}

@Composable
fun MetricBadge(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextDark
                )
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = TextGray
                )
            }
        }
    }
}

// ----------------------------------------------------
// Redesigned Product List Card
// ----------------------------------------------------
@Composable
fun ProductListCardRedesigned(
    product: Product,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val imageUrl = (product.enhancedImage ?: product.originalImage).toAbsoluteUrl()
    val isEnhanced = !product.enhancedImage.isNullOrEmpty()
    val status = product.status ?: "active"
    val isActive = status.equals("active", ignoreCase = true) || status.equals("published", ignoreCase = true)
    val isSoldOut = status.equals("sold out", ignoreCase = true) || status.equals("sold_out", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product Image Box with Badges
            Box(
                modifier = Modifier
                    .size(105.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBeige)
            ) {
                if (!imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CardBeige, Color(0xFFE2DACF))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // AI Enhanced Badge
                if (isEnhanced) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = PrimaryGreen.copy(alpha = 0.9f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Enhanced",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "AI Studio",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Details Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Category & Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (product.category ?: "Handmade Craft").uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        letterSpacing = 0.5.sp
                    )

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = TextGray
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(SurfaceWhite)
                        ) {
                            DropdownMenuItem(
                                text = { Text("View Details") },
                                onClick = {
                                    showMenu = false
                                    onClick()
                                },
                                leadingIcon = { Icon(Icons.Outlined.Visibility, contentDescription = null, tint = TextDark) }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isActive) "Mark as Inactive" else "Publish Active") },
                                onClick = {
                                    showMenu = false
                                    onToggleStatus()
                                },
                                leadingIcon = { Icon(Icons.Outlined.ToggleOn, contentDescription = null, tint = PrimaryGreen) }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Product", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                },
                                leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                            )
                        }
                    }
                }

                // Title
                Text(
                    text = product.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Optional Hindi Name / Craft detail
                if (!product.hindiName.isNullOrEmpty()) {
                    Text(
                        text = product.hindiName,
                        fontSize = 12.sp,
                        color = TextGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Price Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val priceVal = product.price ?: product.suggestedPrice ?: 0.0
                    Text(
                        text = "₹${if (priceVal % 1.0 == 0.0) priceVal.toInt() else priceVal}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGreenDark
                    )

                    product.suggestedPrice?.let { sug ->
                        if (sug > (product.price ?: 0.0) && (product.price ?: 0.0) > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AccentGoldLight
                            ) {
                                Text(
                                    text = "AI: ₹${sug.toInt()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AccentGold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Status Pill & Views / Stock info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Status Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isActive -> StatusActiveBg
                            isSoldOut -> StatusSoldOutBg
                            else -> StatusDraftBg
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> StatusActiveText
                                            isSoldOut -> StatusSoldOutText
                                            else -> StatusDraftText
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when {
                                    isActive -> "Active"
                                    isSoldOut -> "Sold Out"
                                    else -> "Inactive"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isActive -> StatusActiveText
                                    isSoldOut -> StatusSoldOutText
                                    else -> StatusDraftText
                                }
                            )
                        }
                    }

                    // Views count
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${product.views ?: 24} views",
                            fontSize = 11.sp,
                            color = TextGray
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// Product Grid Card (2-Column View)
// ----------------------------------------------------
@Composable
fun ProductGridCard(
    product: Product,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val imageUrl = (product.enhancedImage ?: product.originalImage).toAbsoluteUrl()
    val isEnhanced = !product.enhancedImage.isNullOrEmpty()
    val status = product.status ?: "active"
    val isActive = status.equals("active", ignoreCase = true) || status.equals("published", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Square Image Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(CardBeige)
            ) {
                if (!imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Status Chip Overlay
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isActive) StatusActiveBg.copy(alpha = 0.95f) else StatusDraftBg.copy(alpha = 0.95f),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (isActive) "Active" else "Draft",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) StatusActiveText else StatusDraftText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // AI Badge if enhanced
                if (isEnhanced) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryGreen,
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Enhanced",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            // Info Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = (product.category ?: "Craft").uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val priceVal = product.price ?: product.suggestedPrice ?: 0.0
                    Text(
                        text = "₹${if (priceVal % 1.0 == 0.0) priceVal.toInt() else priceVal}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGreenDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${product.views ?: 18}",
                            fontSize = 11.sp,
                            color = TextGray
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// Product Detail Bottom Sheet
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailBottomSheet(
    product: Product,
    onDismiss: () -> Unit,
    onToggleStatus: () -> Unit,
    onAddProductClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val imageUrl = (product.enhancedImage ?: product.originalImage).toAbsoluteUrl()
    val status = product.status ?: "active"
    val isActive = status.equals("active", ignoreCase = true) || status.equals("published", ignoreCase = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
        ) {
            // Header handle & title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Product Details",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Product Preview Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBeige)
            ) {
                if (!imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = AccentGold, modifier = Modifier.size(48.dp))
                    }
                }

                if (!product.enhancedImage.isNullOrEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryGreen,
                        modifier = Modifier
                            .padding(12.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Enhanced Photo", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title & Category
            Text(
                text = (product.category ?: "Handicraft").uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            if (!product.hindiName.isNullOrEmpty()) {
                Text(
                    text = product.hindiName,
                    fontSize = 14.sp,
                    color = TextGray
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Price & Pricing Insight Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardBeige,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Listing Price", fontSize = 12.sp, color = TextGray)
                        Text(
                            text = "₹${product.price ?: product.suggestedPrice ?: "N/A"}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryGreenDark
                        )
                    }

                    product.suggestedPrice?.let { sug ->
                        Column(horizontalAlignment = Alignment.End) {
                            Text("AI Recommended", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "₹${sug.toInt()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Specs Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpecBox(
                    label = "Stock",
                    value = "${product.quantity ?: 1} units",
                    modifier = Modifier.weight(1f)
                )
                SpecBox(
                    label = "Status",
                    value = if (isActive) "Active" else "Inactive",
                    modifier = Modifier.weight(1f)
                )
                SpecBox(
                    label = "Views",
                    value = "${product.views ?: 24}",
                    modifier = Modifier.weight(1f)
                )
            }

            if (!product.shortDescription.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Description", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.shortDescription,
                    fontSize = 13.sp,
                    color = TextGray,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isActive) Color(0xFFD32F2F) else PrimaryGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = if (isActive) "Unpublish" else "Publish",
                        color = if (isActive) Color(0xFFD32F2F) else PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        onDismiss()
                        onAddProductClick()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Similar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SpecBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardBeige,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 11.sp, color = TextGray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
    }
}

// ----------------------------------------------------
// Filter Bottom Sheet
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogFilterBottomSheet(
    currentCategory: String?,
    onSelectCategory: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf(
        "All Categories",
        "Metal Craft",
        "Pottery",
        "Woodcraft",
        "Handloom & Textiles",
        "Jewelry",
        "Tribal Art"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter by Craft Category",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            categories.forEach { category ->
                val isAll = category == "All Categories"
                val isSelected = if (isAll) currentCategory == null else currentCategory.equals(category, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) PrimaryGreenLight else CardBeige,
                    border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            onSelectCategory(if (isAll) null else category)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PrimaryGreenDark else TextDark
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSelectCategory(null) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Reset Filters", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ----------------------------------------------------
// Empty State View
// ----------------------------------------------------
@Composable
fun EmptyCatalogView(
    searchQuery: String,
    onClearSearch: () -> Unit,
    onAddProductClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 60.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(CardBeige),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (searchQuery.isNotEmpty()) Icons.Outlined.SearchOff else Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = AccentGold,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (searchQuery.isNotEmpty()) "No crafts match \"$searchQuery\"" else "Your Catalog is Empty",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (searchQuery.isNotEmpty())
                    "Try adjusting your keywords or clearing the category filters"
                else
                    "Start building your digital handicraft catalog with AI Photo & Pricing assistance",
                fontSize = 13.sp,
                color = TextGray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (searchQuery.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearSearch,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PrimaryGreen)
                ) {
                    Text("Clear Search & Filters", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onAddProductClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Your First Craft", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
