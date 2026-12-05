package com.funderla.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.funderla.ui.screens.explore.ExploreScreen
import com.funderla.ui.screens.goals.GoalsScreen
import com.funderla.ui.screens.home.HomeScreen
import com.funderla.ui.screens.profile_setup.ProfileSetupScreen
import com.funderla.ui.screens.settings.SettingsScreen
import com.funderla.ui.screens.splash.SplashScreen
import com.funderla.ui.screens.stats.StatsScreen
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.viewmodel.AppViewModel

object FunderlaRoutes {
    const val SPLASH = "splash"
    const val PROFILE_SETUP = "profile_setup"
}

@Composable
fun FunderlaNavGraph(
    viewModel: AppViewModel
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = FunderlaTheme.colors

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in FunderlaTab.items.map { it.route }

    val navigateToTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(FunderlaTab.Beranda.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.primaryDark,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = FunderlaRoutes.SPLASH,
                enterTransition = {
                    fadeIn(animationSpec = tween(200)) + slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(200),
                        initialOffset = { it / 12 }
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(200))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(200)) + slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(200),
                        initialOffset = { it / 12 }
                    )
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(200))
                }
            ) {
                composable(FunderlaRoutes.SPLASH) {
                    SplashScreen(
                        onTimeout = {
                            navController.navigate(FunderlaTab.Beranda.route) {
                                popUpTo(FunderlaRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(FunderlaTab.Beranda.route) {
                    HomeScreen(
                        state = state,
                        onToggleBalanceHidden = viewModel::toggleBalanceHidden,
                        onOpenProfileSetup = {
                            navController.navigate(FunderlaRoutes.PROFILE_SETUP)
                        },
                        onNavigateToTab = navigateToTab,
                        onTransferOrPay = viewModel::transferOrPay,
                        onTopUp = viewModel::topUp,
                        onRequestMoney = viewModel::requestMoney,
                        onMarkNotificationsRead = viewModel::markNotificationsRead,
                        onToggleNotifications = viewModel::toggleInstantNotifications,
                        onToggleBiometric = viewModel::toggleBiometric,
                        onToggleDarkMode = viewModel::toggleDarkMode
                    )
                }

                composable(FunderlaRoutes.PROFILE_SETUP) {
                    ProfileSetupScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleInterest = viewModel::toggleInterest,
                        onSaveAndContinue = { primaryEnabled ->
                            viewModel.saveProfileSetup(primaryEnabled)
                            navController.navigate(FunderlaTab.Beranda.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(FunderlaTab.Statistik.route) {
                    StatsScreen(
                        state = state,
                        onBack = { navigateToTab(FunderlaTab.Beranda.route) },
                        onSelectMonth = viewModel::selectMonth
                    )
                }

                composable(FunderlaTab.Eksplorasi.route) {
                    ExploreScreen(
                        state = state,
                        onAddBill = viewModel::addBill,
                        onDeleteBill = viewModel::deleteBill,
                        onPayBill = viewModel::payBill,
                        onTransferOrPay = viewModel::transferOrPay,
                        onTopUp = viewModel::topUp,
                        onRequestMoney = viewModel::requestMoney
                    )
                }

                composable(FunderlaTab.Target.route) {
                    GoalsScreen(
                        state = state,
                        onAddFundToGoal = viewModel::addFundToGoal,
                        onAddNewGoal = viewModel::addNewGoal,
                        onDeleteGoal = viewModel::deleteGoal,
                        onInvestMutualFund = viewModel::transferOrPay
                    )
                }

                composable(FunderlaTab.Profil.route) {
                    SettingsScreen(
                        state = state,
                        onOpenProfileSetup = {
                            navController.navigate(FunderlaRoutes.PROFILE_SETUP)
                        },
                        onToggleNotifications = viewModel::toggleInstantNotifications,
                        onToggleBiometric = viewModel::toggleBiometric,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onUpdateUserName = viewModel::updateUserName,
                        onUpdateProfilePhotoPath = viewModel::updateProfilePhotoPath,
                        onConfirmLogout = viewModel::resetSessionOnLogout
                    )
                }
            }
        }
    }
}
