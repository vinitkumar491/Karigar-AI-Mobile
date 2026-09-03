package com.teamsquadx.karigarai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.teamsquadx.karigarai.ui.screens.*
import com.teamsquadx.karigarai.ui.theme.KarigarAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KarigarAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            ArtisanDashboardScreen(
                                navController = navController,
                                onAddProductClick = {
                                    navController.navigate("add_product")
                                }
                            )
                        }
                        composable("products") {
                            ProductsScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onAddProductClick = {
                                    navController.navigate("add_product")
                                }
                            )
                        }
                        composable("add_product") {
                            AddProductScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("orders") {
                            OrdersScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onOpenShippingCalc = {
                                    navController.navigate("shipping_calc")
                                }
                            )
                        }
                        composable("messages") {
                            MessagesScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("reports") {
                            ReportsScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("marketplace") {
                            MarketplaceScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onOpenMessages = {
                                    navController.navigate("messages")
                                }
                            )
                        }
                        composable("shipping_calc") {
                            ShippingCalculatorScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("profile") {
                            ProfileSettingsScreen(
                                navController = navController,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
