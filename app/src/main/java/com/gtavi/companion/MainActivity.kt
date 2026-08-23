package com.gtavi.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.gtavi.companion.ui.auth.AuthScreen
import com.gtavi.companion.ui.auth.AuthViewModel
import com.gtavi.companion.ui.navigation.*
import com.gtavi.companion.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GTAVICompanionTheme {
                AppEntryPoint()
            }
        }
    }
}

@Composable
fun AppEntryPoint(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    // Track if the user has passed through auth
    var showAuth by remember { mutableStateOf(!authViewModel.isAuthenticated) }

    if (showAuth) {
        AuthScreen(
            onAuthenticated = { showAuth = false },
            viewModel = authViewModel
        )
    } else {
        GTAVIMainScreen()
    }
}

@Composable
fun GTAVIMainScreen(
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    // Auth — trigger sign-in on first load if not signed in
    LaunchedEffect(Unit) {
        mainViewModel.ensureSignedIn()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                username = uiState.username,
                coinBalance = uiState.coinBalance,
                unreadNotifCount = uiState.unreadNotifCount,
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onCoinClick = { navController.navigate(Screen.Profile.route) },
                onNotifClick = { navController.navigate(Screen.Notifications.route) }
            )
        },
        bottomBar = {
            AppBottomNavBar(navController = navController)
        },
        containerColor = Background
    ) { paddingValues ->
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}
