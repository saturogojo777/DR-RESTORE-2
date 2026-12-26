package com.drrestore.app.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import com.drrestore.app.screens.AnalysisScreen
import com.drrestore.app.screens.HomeScreen
import com.drrestore.app.screens.MessagesScreen
import com.drrestore.app.screens.OnboardingScreen
import com.drrestore.app.screens.PreviewScreen
import com.drrestore.app.screens.ResultsScreen
import com.drrestore.app.screens.ScanningScreen
import com.drrestore.app.screens.SettingsScreen
import com.drrestore.app.screens.SplashScreen
import com.drrestore.app.screens.StorageAccessScreen
import com.drrestore.app.screens.ThreadScreen
import com.drrestore.app.screens.WhatsAppSetupScreen
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.SurfaceContainerDark

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination("home", "Home", Icons.Outlined.Home),
    BottomDestination("results", "Recovered", Icons.Outlined.FileDownload),
    BottomDestination("settings", "Settings", Icons.Outlined.Settings)
)

private val bottomRoutes = bottomDestinations.map { it.route }.toSet()

@Composable
fun DrRestoreApp() {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = androidx.compose.runtime.rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun showNotice(message: String) {
        // Short, honest messages (errors, results of an action) appear as a snackbar.
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                NavigationBar(containerColor = SurfaceContainerDark) {
                    bottomDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryMint,
                                indicatorColor = PrimaryContainerDark,
                                selectedTextColor = PrimaryMint,
                                unselectedIconColor = OnSurfaceMuted,
                                unselectedTextColor = OnSurfaceMuted
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(padding)
        ) {
            composable("splash") {
                SplashScreen(
                    onFinished = {
                        // First launch shows onboarding; later launches go straight to Home.
                        val next = if (com.drrestore.app.data.AppFlags.onboarded(context)) "home" else "onboarding"
                        navController.navigate(next) {
                            popUpTo("splash") { inclusive = true }
                        }
                    },
                    onError = { showNotice(it) }
                )
            }
            composable("onboarding") {
                OnboardingScreen(
                    onSkip = {
                        com.drrestore.app.data.AppFlags.markOnboarded(context)
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onDone = { toPermissions ->
                        com.drrestore.app.data.AppFlags.markOnboarded(context)
                        navController.navigate(if (toPermissions) "storage" else "home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onSettingsFailed = { showNotice(it) }
                )
            }
            composable("storage") {
                StorageAccessScreen(
                    onBack = { navController.popBackStack() },
                    onContinue = {
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                    onNotice = { showNotice(it) }
                )
            }
            composable("home") {
                HomeScreen(
                    onOpenSettings = { navController.navigate("settings") },
                    onScan = { navController.navigate("scanning") },
                    onOpenResults = { navController.navigate("results") },
                    onOpenMessages = { navController.navigate("messages") },
                    onOpenAnalysis = { tab ->
                        navController.navigate("analysis?tab=$tab")
                    },
                    onOpenWhatsSetup = { navController.navigate("whatsappSetup") },
                    onOpenStorage = { navController.navigate("storage") },
                    onPreview = { id -> navController.navigate("preview/$id") },
                    onNotice = { showNotice(it) }
                )
            }
            composable("scanning") {
                ScanningScreen(
                    onBack = { navController.popBackStack() },
                    onComplete = {
                        navController.navigate("results") {
                            popUpTo("home")
                        }
                    },
                    onNotice = { showNotice(it) }
                )
            }
            composable("results") {
                ResultsScreen(
                    onBack = { navController.popBackStack() },
                    onScan = { navController.navigate("scanning") },
                    onPreview = { id -> navController.navigate("preview/$id") },
                    onNotice = { showNotice(it) }
                )
            }
            composable(
                route = "preview/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("itemId").orEmpty()
                PreviewScreen(
                    itemId = id,
                    onBack = { navController.popBackStack() },
                    onNotice = { showNotice(it) }
                )
            }
            composable("whatsappSetup") {
                WhatsAppSetupScreen(
                    onBack = { navController.popBackStack() },
                    onOpenMessages = { navController.navigate("messages") },
                    onNotice = { showNotice(it) }
                )
            }
            composable("messages") {
                MessagesScreen(
                    onBack = { navController.popBackStack() },
                    onOpenThread = { id -> navController.navigate("thread/$id") },
                    onOpenSetup = { navController.navigate("whatsappSetup") },
                    onNotice = { showNotice(it) }
                )
            }
            composable(
                route = "thread/{threadId}",
                arguments = listOf(navArgument("threadId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("threadId").orEmpty()
                ThreadScreen(
                    threadId = id,
                    onBack = { navController.popBackStack() },
                    onNotice = { showNotice(it) }
                )
            }
            composable(
                route = "analysis?tab={tab}",
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.StringType
                        defaultValue = "sms"
                    }
                )
            ) { entry ->
                val tab = entry.arguments?.getString("tab") ?: "sms"
                AnalysisScreen(
                    initialTab = tab,
                    onBack = { navController.popBackStack() },
                    onNotice = { showNotice(it) }
                )
            }
            composable("settings") {
                SettingsScreen(
                    onOpenStorage = { navController.navigate("storage") },
                    onOpenWhatsSetup = { navController.navigate("whatsappSetup") },
                    onGoRecovery = { navController.navigate("results") },
                    onNotice = { showNotice(it) }
                )
            }
        }
    }
}
