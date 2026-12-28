package com.example.swimfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.swimfit.ui.theme.SwimFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwimFitTheme {
                SwimFitApp()
            }
        }
    }
}

data class NavItem(
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwimFitApp() {
    val context = LocalContext.current
    val repository = remember { WorkoutRepository(context) }
    var workouts by remember { mutableStateOf(repository.loadWorkouts()) }

    val navItems = listOf(
        NavItem("Start", Icons.Default.Home),
        NavItem("Plany", Icons.AutoMirrored.Filled.List),
        NavItem("Stoper", Icons.Default.PlayArrow),
        NavItem("Historia", Icons.Default.DateRange)
    )

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("SwimFit – ${navItems[selectedTab].label}") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> StartScreen(
                    workouts = workouts,
                    onAddWorkout = { newWorkout ->
                        workouts = repository.addWorkout(newWorkout)
                    },
                    onNavigateToTab = { tabIndex ->
                        selectedTab = tabIndex
                    }
                )
                1 -> PlansScreen(
                    onCompletePlan = { newWorkout ->
                        workouts = repository.addWorkout(newWorkout)
                    },
                    onNavigateToStopwatch = {
                        selectedTab = 2
                    }
                )
                2 -> StopwatchScreen(
                    onSaveWorkout = { newWorkout ->
                        workouts = repository.addWorkout(newWorkout)
                    }
                )
                3 -> HistoryScreen(
                    workouts = workouts,
                    onDeleteWorkout = { workoutId ->
                        workouts = repository.deleteWorkout(workoutId)
                    },
                    onAddWorkout = { newWorkout ->
                        workouts = repository.addWorkout(newWorkout)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SwimFitAppPreview() {
    SwimFitTheme {
        SwimFitApp()
    }
}