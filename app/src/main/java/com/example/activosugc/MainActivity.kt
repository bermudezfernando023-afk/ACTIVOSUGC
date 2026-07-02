package com.example.activosugc

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.activosugc.ui.assets.AddAssetScreen
import com.example.activosugc.ui.assets.AssetDetailScreen
import com.example.activosugc.ui.assets.AssetListScreen
import com.example.activosugc.ui.assets.ScannerScreen
import com.example.activosugc.ui.auth.LoginScreen
import com.example.activosugc.ui.auth.SplashScreen
import com.example.activosugc.ui.dashboard.DashboardScreen
import com.example.activosugc.ui.users.AddUserScreen
import com.example.activosugc.ui.users.UserListScreen
import com.example.activosugc.ui.theme.ACTIVOSUGCTheme
import com.example.activosugc.viewmodel.AssetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ACTIVOSUGCTheme {
                val navController = rememberNavController()
                val assetViewModel: AssetViewModel = viewModel()
                val context = LocalContext.current
                
                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(onTimeout = { navController.navigate("login") { popUpTo("splash") { inclusive = true } } })
                    }
                    composable("login") {
                        LoginScreen(onLoginSuccess = { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } })
                    }
                    composable("dashboard") {
                        val assets by assetViewModel.assets.collectAsState()
                        DashboardScreen(
                            assets = assets,
                            onViewListClick = { navController.navigate("list") },
                            onViewUsersClick = { navController.navigate("userList") },
                            onScanClick = { navController.navigate("scanner") },
                            onLogoutClick = { navController.navigate("login") { popUpTo("dashboard") { inclusive = true } } }
                        )
                    }
                    composable("list") {
                        val filteredAssets by assetViewModel.filteredAssets.collectAsState()
                        val searchQuery by assetViewModel.searchQuery.collectAsState()
                        val selectedCategory by assetViewModel.selectedCategory.collectAsState()
                        AssetListScreen(
                            assets = filteredAssets, searchQuery = searchQuery, onSearchChange = { assetViewModel.onSearchQueryChange(it) },
                            selectedCategory = selectedCategory, onCategoryChange = { assetViewModel.onCategoryChange(it) },
                            onAssetClick = { navController.navigate("detail/${it.id}") }, onAddAssetClick = { navController.navigate("add") },
                            onScanClick = { navController.navigate("scanner") }, onBackClick = { navController.popBackStack() },
                            onExportClick = { 
                                val currentUsers = assetViewModel.users.value
                                com.example.activosugc.util.PdfExporter.generateAssetReport(context, filteredAssets, currentUsers) 
                            }
                        )
                    }
                    composable("userList") {
                        val users by assetViewModel.users.collectAsState()
                        UserListScreen(
                            users = users,
                            onAddUserClick = { navController.navigate("addUser") },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable("addUser") {
                        AddUserScreen(
                            onBack = { navController.popBackStack() },
                            onSave = { nombre, cargo, dep -> 
                                assetViewModel.addUser(nombre, cargo, dep)
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("add") {
                        AddAssetScreen(onBack = { navController.popBackStack() }, onSave = { n, c, u, e, img -> 
                            assetViewModel.addAsset(n, c, u, e, img)
                            navController.popBackStack()
                        })
                    }
                    composable(
                        route = "detail/{assetId}",
                        arguments = listOf(navArgument("assetId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val assets by assetViewModel.assets.collectAsState()
                        val users by assetViewModel.users.collectAsState()
                        val assetId = backStackEntry.arguments?.getString("assetId")
                        val activo = assets.find { it.id == assetId }
                        AssetDetailScreen(
                            activo = activo, users = users, onBack = { navController.popBackStack() },
                            onDelete = { assetId?.let { assetViewModel.deleteAsset(it) }; navController.popBackStack() },
                            onUpdate = { assetViewModel.updateAsset(it) },
                            onAssignUser = { userId -> assetId?.let { assetViewModel.assignAssetToUser(it, userId) } }
                        )
                    }
                    composable("scanner") {
                        ScannerScreen(onBack = { navController.popBackStack() }, onScanSuccess = { qrCode -> 
                            Toast.makeText(context, "Código detectado: $qrCode", Toast.LENGTH_LONG).show()
                            navController.popBackStack()
                        })
                    }
                }
            }
        }
    }
}
