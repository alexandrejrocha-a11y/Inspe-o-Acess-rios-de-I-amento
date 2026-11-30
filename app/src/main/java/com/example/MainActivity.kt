package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.storage.local.AppDatabase
import com.example.storage.media.MediaAndDriveHelper
import com.example.storage.repository.RiggingRepository
import com.example.domain.MaterialType
import com.example.ui.RiggingViewModel
import com.example.ui.components.EquipmentRegistrationDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EquipmentDetailScreen
import com.example.ui.screens.EquipmentListScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.InspectionDetailScreen
import com.example.ui.screens.InspectionWizardScreen
import com.example.ui.theme.IcaCheckTheme

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_EQUIPMENT = "equipment"
const val ROUTE_EQUIPMENT_DETAIL = "equipment/{equipmentId}"
const val ROUTE_INSPECT = "inspect"
const val ROUTE_HISTORY = "history"
const val ROUTE_INSPECTION_DETAIL = "inspection/{inspectionId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_dashboard"
    ),
    TopLevelDestination(
        route = ROUTE_EQUIPMENT,
        labelRes = R.string.nav_equipment,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_tab_equipment"
    ),
    TopLevelDestination(
        route = ROUTE_INSPECT,
        labelRes = R.string.nav_inspect,
        selectedIcon = Icons.Filled.FactCheck,
        unselectedIcon = Icons.Outlined.FactCheck,
        testTag = "nav_tab_inspect"
    ),
    TopLevelDestination(
        route = ROUTE_HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IcaCheckTheme {
                IcaCheckApp()
            }
        }
    }
}

@Composable
private fun IcaCheckApp() {
    val context = LocalContext.current
    val viewModel: RiggingViewModel = viewModel(
        factory = remember(context) {
            val db = AppDatabase.getInstance(context)
            val repo = RiggingRepository(db.riggingDao())
            val mediaHelper = MediaAndDriveHelper(context)
            RiggingViewModel.Factory(repo, mediaHelper)
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val allEquipment by viewModel.allEquipment.collectAsStateWithLifecycle()
    val allInspections by viewModel.allInspections.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val wizardState by viewModel.wizardState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var registerDialogType by remember { mutableStateOf<MaterialType?>(null) }
    var selectInWizardAfterRegister by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val isTopLevelRoute = TopLevelDestinations.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && isTopLevelRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (useNavRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            DashboardScreen(
                                summary = dashboardSummary,
                                recentInspections = allInspections,
                                onStartInspection = { navigateTopLevel(ROUTE_INSPECT) },
                                onInspectMaterialType = { type ->
                                    viewModel.selectPreviewMaterialType(type)
                                    navigateTopLevel(ROUTE_INSPECT)
                                },
                                onAddEquipment = {
                                    selectInWizardAfterRegister = false
                                    registerDialogType = MaterialType.CINTA_PLANA
                                },
                                onOpenInspectionDetail = { id ->
                                    navController.navigate("inspection/$id")
                                },
                                onOpenHistory = { navigateTopLevel(ROUTE_HISTORY) }
                            )
                        }

                        composable(ROUTE_EQUIPMENT) {
                            EquipmentListScreen(
                                equipmentList = allEquipment,
                                onAddEquipment = {
                                    selectInWizardAfterRegister = false
                                    registerDialogType = MaterialType.CINTA_PLANA
                                },
                                onOpenEquipmentDetail = { id ->
                                    navController.navigate("equipment/$id")
                                },
                                onInspectEquipment = { eq ->
                                    viewModel.startInspectionForEquipment(eq)
                                    navigateTopLevel(ROUTE_INSPECT)
                                }
                            )
                        }

                        composable(
                            route = ROUTE_EQUIPMENT_DETAIL,
                            arguments = listOf(navArgument("equipmentId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getLong("equipmentId") ?: 0L
                            EquipmentDetailScreen(
                                equipmentId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onStartInspection = { navigateTopLevel(ROUTE_INSPECT) },
                                onOpenInspectionDetail = { inspId ->
                                    navController.navigate("inspection/$inspId")
                                }
                            )
                        }

                        composable(ROUTE_INSPECT) {
                            InspectionWizardScreen(
                                wizardState = wizardState,
                                allEquipment = allEquipment,
                                viewModel = viewModel,
                                onRequestAddEquipment = { type ->
                                    selectInWizardAfterRegister = true
                                    registerDialogType = type
                                },
                                onInspectionSaved = { savedId ->
                                    navController.navigate("inspection/$savedId")
                                }
                            )
                        }

                        composable(ROUTE_HISTORY) {
                            HistoryScreen(
                                inspections = allInspections,
                                onOpenInspectionDetail = { id ->
                                    navController.navigate("inspection/$id")
                                },
                                onStartInspection = { navigateTopLevel(ROUTE_INSPECT) }
                            )
                        }

                        composable(
                            route = ROUTE_INSPECTION_DETAIL,
                            arguments = listOf(navArgument("inspectionId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getLong("inspectionId") ?: 0L
                            InspectionDetailScreen(
                                inspectionId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenEquipment = { eqId ->
                                    navController.navigate("equipment/$eqId")
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    registerDialogType?.let { initialType ->
        EquipmentRegistrationDialog(
            initialType = initialType,
            suggestTag = { viewModel.suggestNextTagCode(it) },
            onDismiss = { registerDialogType = null },
            onConfirm = { tag, serial, name, type, capacity, manufacturer, location, certNum ->
                registerDialogType = null
                viewModel.createEquipment(
                    tagCode = tag,
                    serialNumber = serial,
                    name = name,
                    materialType = type,
                    capacityLabel = capacity,
                    manufacturer = manufacturer,
                    location = location,
                    certificateNumber = certNum,
                    autoSelectInWizard = selectInWizardAfterRegister
                )
            }
        )
    }
}
