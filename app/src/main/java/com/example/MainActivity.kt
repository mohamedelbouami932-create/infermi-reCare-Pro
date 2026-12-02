package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.NurseCareDatabase
import com.example.data.repository.ClinicalRepository
import com.example.firebase.configureAppCheck
import com.example.ui.assistant.AssistantScreen
import com.example.ui.assistant.AssistantViewModel
import com.example.ui.calculators.CalculatorsScreen
import com.example.ui.calculators.CalculatorsViewModel
import com.example.ui.navigation.NurseCareDestination
import com.example.ui.patients.PatientsScreen
import com.example.ui.patients.PatientsViewModel
import com.example.ui.protocols.ProtocolsScreen
import com.example.ui.protocols.ProtocolsViewModel
import com.example.ui.theme.NurseCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isNightShiftOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val darkTheme = isNightShiftOverride ?: systemDark

            NurseCareTheme(darkTheme = darkTheme) {
                NurseCareApp(
                    isDarkTheme = darkTheme,
                    onToggleNightShift = { isNightShiftOverride = !darkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NurseCareApp(
    isDarkTheme: Boolean,
    onToggleNightShift: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) {
        val db = NurseCareDatabase.getInstance(context)
        ClinicalRepository(db.clinicalDao(), context)
    }

    val calculatorsViewModel: CalculatorsViewModel = viewModel()
    val patientsViewModel: PatientsViewModel = viewModel(
        factory = PatientsViewModel.Factory(repository)
    )
    val protocolsViewModel: ProtocolsViewModel = viewModel(
        factory = ProtocolsViewModel.Factory(repository)
    )
    val assistantViewModel: AssistantViewModel = viewModel()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NurseCareDestination.CALCULATEURS.route

    val currentDestination = NurseCareDestination.entries.firstOrNull { it.route == currentRoute }
        ?: NurseCareDestination.CALCULATEURS

    val navigateTo: (NurseCareDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    title = {
                        Row {
                            Icon(
                                imageVector = Icons.Filled.LocalHospital,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = currentDestination.labelFr,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleNightShift,
                            modifier = Modifier.testTag("night_shift_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (isDarkTheme) {
                                    "Passer en mode jour"
                                } else {
                                    "Mode Garde de nuit"
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NurseCareDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.labelFr
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.labelFr,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(destination.testTag)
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NurseCareDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.labelFr
                                    )
                                },
                                label = { Text(destination.labelFr) },
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = NurseCareDestination.CALCULATEURS.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(NurseCareDestination.CALCULATEURS.route) {
                        CalculatorsScreen(viewModel = calculatorsViewModel)
                    }
                    composable(NurseCareDestination.PATIENTS.route) {
                        PatientsScreen(viewModel = patientsViewModel)
                    }
                    composable(NurseCareDestination.PROTOCOLES.route) {
                        ProtocolsScreen(viewModel = protocolsViewModel)
                    }
                    composable(NurseCareDestination.ASSISTANT_IA.route) {
                        AssistantScreen(viewModel = assistantViewModel)
                    }
                }
            }
        }
    }
}
