package com.teamsquadx.karigarai.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.teamsquadx.karigarai.ui.theme.CardBorder
import com.teamsquadx.karigarai.ui.theme.PrimaryGreen
import com.teamsquadx.karigarai.ui.theme.SurfaceWhite
import com.teamsquadx.karigarai.ui.theme.TextDark
import com.teamsquadx.karigarai.ui.theme.TextGray

@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = SurfaceWhite,
        contentColor = TextDark
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentRoute == "dashboard",
            modifier = Modifier.testTag("nav_home"),
            onClick = {
                if (currentRoute != "dashboard") {
                    navController.navigate("dashboard") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryGreen,
                selectedTextColor = PrimaryGreen,
                indicatorColor = PrimaryGreen.copy(alpha = 0.12f),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Inventory2, contentDescription = "Products") },
            label = { Text("Products") },
            selected = currentRoute == "products",
            modifier = Modifier.testTag("nav_products"),
            onClick = {
                if (currentRoute != "products") {
                    navController.navigate("products") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryGreen,
                selectedTextColor = PrimaryGreen,
                indicatorColor = PrimaryGreen.copy(alpha = 0.12f),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.ShoppingBag, contentDescription = "Orders") },
            label = { Text("Orders") },
            selected = currentRoute == "orders",
            modifier = Modifier.testTag("nav_orders"),
            onClick = {
                if (currentRoute != "orders") {
                    navController.navigate("orders") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryGreen,
                selectedTextColor = PrimaryGreen,
                indicatorColor = PrimaryGreen.copy(alpha = 0.12f),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Storefront, contentDescription = "Marketplace") },
            label = { Text("Market") },
            selected = currentRoute == "marketplace",
            modifier = Modifier.testTag("nav_marketplace"),
            onClick = {
                if (currentRoute != "marketplace") {
                    navController.navigate("marketplace") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryGreen,
                selectedTextColor = PrimaryGreen,
                indicatorColor = PrimaryGreen.copy(alpha = 0.12f),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages") },
            label = { Text("Messages") },
            selected = currentRoute == "messages",
            modifier = Modifier.testTag("nav_messages"),
            onClick = {
                if (currentRoute != "messages") {
                    navController.navigate("messages") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryGreen,
                selectedTextColor = PrimaryGreen,
                indicatorColor = PrimaryGreen.copy(alpha = 0.12f),
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
    }
}
