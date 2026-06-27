package com.andria.carshop.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.andria.carshop.ui.screens.about.AboutScreen
import com.andria.carshop.ui.screens.confirmation.ConfirmationScreen
import com.andria.carshop.ui.screens.orders.OrdersScreen
import com.andria.carshop.ui.screens.payment.PaymentScreen
import com.andria.carshop.ui.screens.shop.ShopScreen

sealed class Screen(val route: String) {
    object Shop : Screen("shop")
    object Orders : Screen("orders")
    object About : Screen("about")
    object Payment : Screen("payment/{carId}") {
        fun createRoute(carId: Int) = "payment/$carId"
    }
    object Confirmation : Screen("confirmation")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Shop, "Shop", Icons.Filled.ShoppingCart),
    BottomNavItem(Screen.Orders, "Orders", Icons.Filled.List),
    BottomNavItem(Screen.About, "About", Icons.Filled.Info)
)

@Composable
fun CarShopNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                CarShopBottomBar(navController, currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Shop.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Shop.route) {
                ShopScreen(
                    onCarClick = { carId ->
                        navController.navigate(Screen.Payment.createRoute(carId))
                    }
                )
            }
            composable(Screen.Orders.route) {
                OrdersScreen()
            }
            composable(Screen.About.route) {
                AboutScreen()
            }
            composable(Screen.Payment.route) { backStackEntry ->
                val carId = backStackEntry.arguments?.getString("carId")?.toIntOrNull() ?: 0
                PaymentScreen(
                    carId = carId,
                    onPaymentSuccess = {
                        navController.navigate(Screen.Confirmation.route) {
                            popUpTo(Screen.Shop.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Confirmation.route) {
                ConfirmationScreen(
                    onBackToShop = {
                        navController.navigate(Screen.Shop.route) {
                            popUpTo(Screen.Shop.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CarShopBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}