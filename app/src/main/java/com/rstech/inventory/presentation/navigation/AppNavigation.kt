package com.rstech.inventory.presentation.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.rstech.inventory.presentation.auth.RegistrarUsuarioScreen
import com.rstech.inventory.presentation.auth.WelcomeScreen
import com.rstech.inventory.presentation.auth.components.LoginDialog
import com.rstech.inventory.presentation.components.CalculatorDialog
import com.rstech.inventory.presentation.home.HomeScreen
import com.rstech.inventory.presentation.notes.NotesScreen
import com.rstech.inventory.presentation.plan.PlanManagementScreen
import com.rstech.inventory.presentation.products.ProductInventoryScreen
import com.rstech.inventory.presentation.products.ProductRegisterScreen
import com.rstech.inventory.presentation.profile.EditProfileScreen
import com.rstech.inventory.presentation.profile.ProfileScreen
import com.rstech.inventory.presentation.purchase.PurchaseRegisterScreen
import com.rstech.inventory.presentation.reports.ProductReportScreen
import com.rstech.inventory.presentation.reports.components.ReportDialog
import com.rstech.inventory.presentation.reports.sales.SalesReportScreen
import com.rstech.inventory.presentation.sales.SalesHistoryScreen
import com.rstech.inventory.presentation.sales.SalesScreen
import com.rstech.inventory.presentation.settings.SettingsScreen
import com.rstech.inventory.presentation.users.UserDetailScreen
import com.rstech.inventory.presentation.users.UserListScreen
import com.rstech.inventory.presentation.users.UserProductsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var showLoginDialog by remember { mutableStateOf(false) }
    var showReportsDialog by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }

    // Evaluamos si ya hay un usuario logueado en Firebase de forma nativa
    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) "home" else "welcome"

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // 1. Pantalla de Bienvenida
            composable("welcome") {
                WelcomeScreen(
                    onNavigateToRegister = {
                        navController.navigate("register")
                    },
                    onShowLoginDialog = {
                        showLoginDialog = true
                    },
                    onNavigateToHome = {
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                )

                if (showLoginDialog) {
                    LoginDialog(
                        onDismiss = {
                            showLoginDialog = false
                        },
                        onLoginSuccess = {
                            showLoginDialog = false
                            navController.navigate("home") {
                                popUpTo("welcome") { inclusive = true }
                            }
                        }
                    )
                }
            }

            // 2. Pantalla de Registro
            composable("register") {
                RegistrarUsuarioScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                )
            }

            // 3. Pantalla Principal (Home / Inventario)
            composable("home") {
                HomeScreen(
                    viewModel = hiltViewModel(),
                    onNavigateToSales = { navController.navigate("sales") },
                    onNavigateToNotes = { navController.navigate("notes") },
                    onOpenCalculatorBottomSheet = { showCalculatorDialog = true },
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToProductRegister = { navController.navigate("product_register") },
                    onNavigateToPurchaseRegister = { navController.navigate("purchase_register") },
                    onNavigateToInventory = { navController.navigate("inventory") },
                    onNavigateToSalesHistory = { navController.navigate("sales_history") },
                    onOpenReport = { showReportsDialog = true },
                    onNavigateToUsers = { navController.navigate("users") },
                    onSettings = { navController.navigate("settings") },
                    onSignOut = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("welcome") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToEditProfile = {
                        navController.navigate("edit_profile")
                    },
                    onOpenChangePasswordDialog = {
                        // Próximamente: Lógica para el diálogo de cambiar contraseña
                    },
                    onOpenChangedEmaiDialog = {
                        // navController.navigate("change_email")
                    }
                )
            }

            composable("edit_profile") {
                EditProfileScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("plan_management") {
                PlanManagementScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTeam = { navController.navigate("users") }
                )
            }

            composable("product_register") {
                ProductRegisterScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("purchase_register") {
                PurchaseRegisterScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("inventory") {
                ProductInventoryScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAddProduct = {
                        navController.navigate("product_register")
                    },
                    onProductClick = { _ -> }
                )
            }

            composable("sales_history") {
                SalesHistoryScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable("reporte_productos") {
                ProductReportScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("reporte_ventas") {
                SalesReportScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("users") {
                UserListScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() },
                    onUserClick = { user ->
                        val encodedId = Uri.encode(user.id)
                        val encodedName = Uri.encode(user.nombre)
                        val encodedUsername = Uri.encode(user.nombreUsuario)
                        val encodedAge = Uri.encode(user.edad)
                        navController.navigate(
                            "user_detail/$encodedId?name=$encodedName&username=$encodedUsername&age=$encodedAge&active=${user.activo}"
                        )
                    },
                    onNavigateToPlan = { navController.navigate("plan_management") }
                )
            }

            composable(
                route = "user_detail/{userId}?name={name}&username={username}&age={age}&active={active}",
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType; defaultValue = "" },
                    navArgument("username") { type = NavType.StringType; defaultValue = "" },
                    navArgument("age") { type = NavType.StringType; defaultValue = "" },
                    navArgument("active") { type = NavType.BoolType; defaultValue = true }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId").orEmpty()
                val name = backStackEntry.arguments?.getString("name").orEmpty()
                val username = backStackEntry.arguments?.getString("username").orEmpty()
                val age = backStackEntry.arguments?.getString("age").orEmpty()
                val active = backStackEntry.arguments?.getBoolean("active") ?: true

                UserDetailScreen(
                    userId = userId,
                    userName = name,
                    username = username,
                    age = age,
                    isActive = active,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToUserProducts = {
                        val encodedId = Uri.encode(userId)
                        val encodedName = Uri.encode(name)
                        navController.navigate("user_products/$encodedId?name=$encodedName")
                    }
                )
            }

            composable(
                route = "user_products/{userId}?name={name}",
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val targetUserId = backStackEntry.arguments?.getString("userId").orEmpty()
                val targetUserName = backStackEntry.arguments?.getString("name").orEmpty()

                UserProductsScreen(
                    userId = targetUserId,
                    userName = targetUserName,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("settings") {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToProfile = { navController.navigate("profile") },
                    onNavigateToPlanManagement = { navController.navigate("plan_management") },
                    onNavigateToTeam = { navController.navigate("users") }
                )
            }

            composable("sales") {
                SalesScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("notes") {
                NotesScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        if (showCalculatorDialog) {
            CalculatorDialog(
                onDismiss = { showCalculatorDialog = false }
            )
        }

        if (showReportsDialog) {
            ReportDialog(
                onDismiss = { showReportsDialog = false },
                onNavigateToSalesReport = {
                    showReportsDialog = false
                    navController.navigate("reporte_ventas")
                },
                onNavigateToPurchaseReport = {
                    showReportsDialog = false
                    navController.navigate("reporte_compras")
                },
                onNavigateToProductReport = {
                    showReportsDialog = false
                    navController.navigate("reporte_productos")
                }
            )
        }
    }
}