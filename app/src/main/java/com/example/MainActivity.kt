package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LuminaViewModel
import com.example.ui.Screen
import com.example.ui.components.BottomNavBar
import com.example.ui.components.HeaderAppBar
import com.example.ui.screens.*
import com.example.ui.theme.LuminaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LuminaTheme {
                // Safely instantiate Android ViewModel using Lifecycle Compose helper
                val viewModel: LuminaViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Display Header only on home tabs: Home, Analytics, History
                        if (currentScreen == Screen.Home || currentScreen == Screen.Analytics || currentScreen == Screen.History) {
                            HeaderAppBar(
                                title = when (currentScreen) {
                                    Screen.Analytics -> "Analytics"
                                    Screen.History -> "History"
                                    else -> "Lumina"
                                },
                                onProfileClick = { viewModel.navigateTo(Screen.Profile) },
                                onSettingsClick = { viewModel.navigateTo(Screen.Profile) }
                            )
                        }
                    },
                    bottomBar = {
                        // Display navigation tabs bar on primary screens list
                        if (currentScreen != Screen.Profile && currentScreen != Screen.Success) {
                            BottomNavBar(currentScreen = currentScreen) { tab ->
                                viewModel.navigateTo(tab)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                            when (screen) {
                                Screen.Home -> HomeScreen(viewModel = viewModel)
                                Screen.Add -> AddMealScreen(viewModel = viewModel)
                                Screen.Analysis -> AnalysisScreen(viewModel = viewModel)
                                Screen.Analytics -> AnalyticsScreen(viewModel = viewModel)
                                Screen.History -> HistoryScreen(viewModel = viewModel)
                                Screen.Profile -> ProfileScreen(viewModel = viewModel)
                                Screen.Success -> SuccessScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
