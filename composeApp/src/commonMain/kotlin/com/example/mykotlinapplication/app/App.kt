package com.example.mykotlinapplication.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mykotlinapplication.app.screens.auth.LoginScreen
import com.example.mykotlinapplication.app.screens.auth.SignUpScreen
import com.example.mykotlinapplication.app.screens.results.ResultsScreen
import com.example.mykotlinapplication.app.screens.search.SearchScreen

@Composable
@Preview
fun App() {
    val controller = remember { AppController() }

    DisposableEffect(controller) {
        onDispose { controller.onDispose() }
    }

    SkyHopTheme {
        AppContent(controller = controller)
    }
}

@Composable
private fun AppContent(controller: AppController) {
    val uiState = controller.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val message = uiState.errorMessage ?: uiState.infoMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding()),
        ) {
            when {
                uiState.currentUser == null && uiState.showLogin ->
                    LoginScreen(uiState = uiState, controller = controller)
                uiState.currentUser == null ->
                    SignUpScreen(uiState = uiState, controller = controller)
                uiState.currentScreen == Screen.RESULTS ->
                    ResultsScreen(uiState = uiState, controller = controller)
                else ->
                    SearchScreen(uiState = uiState, controller = controller)
            }
        }
    }
}
