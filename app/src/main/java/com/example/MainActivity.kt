package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.VarnikaTheme
import com.example.ui.viewmodel.ScreenState
import com.example.ui.viewmodel.VarnikaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Supports full edge-to-edge bleed UI as outlined in frontend design rules
        enableEdgeToEdge()
        
        setContent {
            VarnikaTheme {
                val vm: VarnikaViewModel = viewModel()
                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()
                
                val showToast = { message: String ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    // Animated Transition (Sleek fade-and-slide motion) between pages
                    AnimatedContent(
                        targetState = vm.currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(250)) + slideInHorizontally(
                                animationSpec = tween(250),
                                initialOffsetX = { fullWidth -> fullWidth / 4 }
                            ) togetherWith fadeOut(animationSpec = tween(180))
                        },
                        label = "ScreenTransition",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) { targetScreen ->
                        when (targetScreen) {
                            is ScreenState.Landing -> {
                                LandingScreen(
                                    onNavigateToLogin = { vm.navigateTo(ScreenState.Login) },
                                    onNavigateToRegister = { vm.navigateTo(ScreenState.Register) },
                                    onExplorePressed = {
                                        // Take them right to login to explore presets or load preview directly
                                        vm.navigateTo(ScreenState.Login)
                                        showToast("Sign in with email or click Google to browse our sample spaces!")
                                    }
                                )
                            }
                            is ScreenState.Login -> {
                                LoginScreen(
                                    onNavigateToRegister = { vm.navigateTo(ScreenState.Register) },
                                    onNavigateToForgotPassword = { vm.navigateTo(ScreenState.ForgotPassword) },
                                    onLoginSuccess = { email ->
                                        vm.navigateTo(ScreenState.Dashboard)
                                        showToast("Welcome to Varnika Studio!")
                                    },
                                    onCheckLoginCredentials = { email, password ->
                                        vm.checkCredentials(email, password)
                                    },
                                    onShowSnackbar = { showToast(it) }
                                )
                            }
                            is ScreenState.Register -> {
                                RegisterScreen(
                                    onNavigateToLogin = { vm.navigateTo(ScreenState.Login) },
                                    onRegisterSubmit = { name, email, password, style, budget ->
                                        vm.registerNewUser(name, email, password, style, budget)
                                    },
                                    onShowSnackbar = { showToast(it) }
                                )
                            }
                            is ScreenState.ForgotPassword -> {
                                ForgotPasswordScreen(
                                    onNavigateToLogin = { vm.navigateTo(ScreenState.Login) },
                                    onShowSnackbar = { showToast(it) }
                                )
                            }
                            is ScreenState.Dashboard -> {
                                val savedRooms by vm.savedRoomsState.collectAsState()
                                val wishlistItems by vm.wishlistState.collectAsState()
                                
                                DashboardScreen(
                                    userEmail = vm.loggedInEmail,
                                    userName = vm.loggedInName,
                                    initialStyle = vm.defaultStylePreference,
                                    onLogout = { vm.doLogout() },
                                    savedProjects = savedRooms,
                                    wishlistItems = wishlistItems,
                                    onSaveRoomProject = { vm.saveRoomProject(it) },
                                    onDeleteRoomProject = { vm.deleteRoomProject(it) },
                                    onAddWishlist = { vm.addToWishlist(it) },
                                    onRemoveWishlist = { vm.removeFromWishlist(it) },
                                    onCheckWishlistExists = { vm.isItemInWishlist(it) },
                                    onQueryGemini = { roomType, style ->
                                        vm.queryGeminiRedesign(roomType, style)
                                    },
                                    onShowSnackbar = { showToast(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
