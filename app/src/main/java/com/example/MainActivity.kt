package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.VrikshaViewModel
import com.example.ui.components.AccountDialog
import com.example.ui.screens.CalendarGrowthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeGardenScreen
import com.example.ui.screens.IdentifyEncyclopediaScreen
import com.example.ui.theme.VrikshaCareTheme

object VrikshaRoutes {
    const val GARDEN = "garden"
    const val IDENTIFY = "identify"
    const val CALENDAR = "calendar"
    const val COMMUNITY = "community"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VrikshaCareTheme {
                VrikshaAppRoot()
            }
        }
    }
}

@Composable
fun VrikshaAppRoot() {
    val context = LocalContext.current
    val viewModel: VrikshaViewModel = viewModel(factory = VrikshaViewModel.factory(context))

    val sessionPrefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val allAccounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    val userPlants by viewModel.userPlants.collectAsStateWithLifecycle()
    val wateringLogs by viewModel.wateringLogs.collectAsStateWithLifecycle()
    val growthLogs by viewModel.growthLogs.collectAsStateWithLifecycle()
    val communityPosts by viewModel.communityPosts.collectAsStateWithLifecycle()
    val weatherStatus by viewModel.weatherStatus.collectAsStateWithLifecycle()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val recognitionState by viewModel.recognitionState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: VrikshaRoutes.GARDEN

    val snackbarHostState = remember { SnackbarHostState() }
    var showAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val destinations = remember {
        listOf(
            NavDestinationItem(
                route = VrikshaRoutes.GARDEN,
                label = "Garden",
                selectedIcon = Icons.Filled.Eco,
                unselectedIcon = Icons.Outlined.Eco
            ),
            NavDestinationItem(
                route = VrikshaRoutes.IDENTIFY,
                label = "Identify",
                selectedIcon = Icons.Filled.Search,
                unselectedIcon = Icons.Outlined.Search
            ),
            NavDestinationItem(
                route = VrikshaRoutes.CALENDAR,
                label = "Tracker",
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth
            ),
            NavDestinationItem(
                route = VrikshaRoutes.COMMUNITY,
                label = "Community",
                selectedIcon = Icons.Filled.Groups,
                unselectedIcon = Icons.Outlined.Groups
            )
        )
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = VrikshaRoutes.GARDEN
                        ) {
                            composable(VrikshaRoutes.GARDEN) {
                                HomeGardenScreen(
                                    activeAccount = activeAccount,
                                    userPlants = userPlants,
                                    weatherStatus = weatherStatus,
                                    isWeatherLoading = isWeatherLoading,
                                    rainOverrideDemo = sessionPrefs?.rainOverrideDemo ?: false,
                                    onOpenAccountDialog = { showAccountDialog = true },
                                    onSelectCity = viewModel::selectCity,
                                    onUpdateCoordinates = viewModel::updateCoordinates,
                                    onRefreshWeather = viewModel::refreshWeather,
                                    onToggleRainOverride = viewModel::toggleRainOverrideDemo,
                                    onSendReminderNotification = viewModel::sendSmartReminderNotification,
                                    onWaterPlant = viewModel::waterPlant,
                                    onSkipPlantForRain = viewModel::skipPlantForRain,
                                    onDeletePlant = viewModel::deleteUserPlant,
                                    onOpenCatalogTab = { navigateTo(VrikshaRoutes.IDENTIFY) },
                                    onOpenGrowthTab = { navigateTo(VrikshaRoutes.CALENDAR) },
                                    onShowMessage = viewModel::showMessage
                                )
                            }

                            composable(VrikshaRoutes.IDENTIFY) {
                                IdentifyEncyclopediaScreen(
                                    catalogState = catalogState,
                                    recognitionState = recognitionState,
                                    onSearchChange = viewModel::updateCatalogSearch,
                                    onSelectCategory = viewModel::selectCatalogCategory,
                                    onIdentifyPlant = viewModel::identifyPlant,
                                    onClearRecognition = viewModel::clearRecognition,
                                    onAddPlantToGarden = viewModel::addPlantToGarden,
                                    onShowMessage = viewModel::showMessage
                                )
                            }

                            composable(VrikshaRoutes.CALENDAR) {
                                CalendarGrowthScreen(
                                    userPlants = userPlants,
                                    wateringLogs = wateringLogs,
                                    growthLogs = growthLogs,
                                    isRainingToday = weatherStatus?.shouldSkipOutdoorWatering == true,
                                    onAddGrowthLog = viewModel::addGrowthLog
                                )
                            }

                            composable(VrikshaRoutes.COMMUNITY) {
                                CommunityScreen(
                                    activeAccount = activeAccount,
                                    posts = communityPosts,
                                    commentsFlowProvider = viewModel::commentsForPost,
                                    onOpenAccountDialog = { showAccountDialog = true },
                                    onPublishVideoPost = viewModel::publishVideoPost,
                                    onToggleLike = viewModel::toggleLike,
                                    onToggleRepost = viewModel::toggleRepost,
                                    onAddComment = viewModel::addComment
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccountDialog) {
        AccountDialog(
            activeAccount = activeAccount,
            allAccounts = allAccounts,
            onSwitchAccount = viewModel::switchAccount,
            onCreateAccount = viewModel::createAccount,
            onDismiss = { showAccountDialog = false }
        )
    }
}
