package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BottomNavTab
import com.example.ui.components.FloatingLiquidBottomBar
import com.example.ui.components.rememberAnimationsEnabled
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AzanSettingsScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.FastingReminderScreen
import com.example.ui.screens.FeaturesScreen
import com.example.ui.screens.HadithDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImportantHadithScreen
import com.example.ui.screens.NamazBasicsScreen
import com.example.ui.screens.NamazWaqtRakatScreen
import com.example.ui.screens.PrayerScheduleScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.viewmodel.FeatureExtrasViewModel
import com.example.ui.viewmodel.HadithViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val DUA = "dua"
    const val FEATURES = "features"
    const val HADITH = "hadith"
    const val PRAYER_SCHEDULE = "prayer_schedule"
    const val NAMAZ_BASICS = "namaz_basics"
    const val NAMAZ_WAQT_RAKAT = "namaz_waqt_rakat"
    const val FASTING_REMINDER = "fasting_reminder"
    const val AZAN_SETTINGS = "azan_settings"
    const val QIBLA_COMPASS = "qibla_compass"
    const val HADITH_DETAIL = "hadith_detail/{hadithId}"
    const val SETTINGS = "settings"
    const val ABOUT_US = "about_us"

    fun hadithDetail(id: Long) = "hadith_detail/$id"
}

@Composable
fun MuslimPlusRoot(
    mainViewModel: MainViewModel,
    hadithViewModel: HadithViewModel,
    featureExtrasViewModel: FeatureExtrasViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val animationsEnabled = rememberAnimationsEnabled()

    val prayerUiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val hadiths by hadithViewModel.hadiths.collectAsStateWithLifecycle()
    val extrasUiState by featureExtrasViewModel.uiState.collectAsStateWithLifecycle()

    // Lifecycle-aware 1-second ticker: runs ONLY while the app is RESUMED in foreground.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                mainViewModel.refreshNow()
                delay(1000L)
            }
        }
    }

    val topLevelRoutes = setOf(Routes.HOME, Routes.DUA, Routes.FEATURES, Routes.HADITH)
    val showBottomBar = currentRoute in topLevelRoutes

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = {
                if (animationsEnabled) {
                    fadeIn(animationSpec = tween(240)) +
                        slideInHorizontally(animationSpec = tween(260)) { it / 14 }
                } else {
                    EnterTransition.None
                }
            },
            exitTransition = {
                if (animationsEnabled) {
                    fadeOut(animationSpec = tween(200))
                } else {
                    ExitTransition.None
                }
            },
            popEnterTransition = {
                if (animationsEnabled) {
                    fadeIn(animationSpec = tween(240)) +
                        slideInHorizontally(animationSpec = tween(260)) { -it / 14 }
                } else {
                    EnterTransition.None
                }
            },
            popExitTransition = {
                if (animationsEnabled) {
                    fadeOut(animationSpec = tween(200)) +
                        slideOutHorizontally(animationSpec = tween(260)) { it / 12 }
                } else {
                    ExitTransition.None
                }
            }
        ) {
            composable(
                route = Routes.SPLASH,
                exitTransition = {
                    if (animationsEnabled) fadeOut(animationSpec = tween(380)) else ExitTransition.None
                }
            ) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    uiState = prayerUiState,
                    onPrayerCardClick = {
                        mainViewModel.resetScheduleToToday()
                        navController.navigate(Routes.PRAYER_SCHEDULE)
                    },
                    onSettingsClick = {
                        navController.navigate(Routes.SETTINGS)
                    }
                )
            }

            composable(Routes.PRAYER_SCHEDULE) {
                PrayerScheduleScreen(
                    uiState = prayerUiState,
                    onPreviousDay = { mainViewModel.previousDaySchedule() },
                    onNextDay = { mainViewModel.nextDaySchedule() },
                    onResetToday = { mainViewModel.resetScheduleToToday() },
                    onGoToSettings = { navController.navigate(Routes.SETTINGS) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DUA) {
                DuaScreen()
            }

            composable(Routes.FEATURES) {
                FeaturesScreen(
                    onOpenNamazBasics = { navController.navigate(Routes.NAMAZ_BASICS) },
                    onOpenNamazWaqtRakat = { navController.navigate(Routes.NAMAZ_WAQT_RAKAT) },
                    onOpenFastingReminder = { navController.navigate(Routes.FASTING_REMINDER) },
                    onOpenAzanSettings = { navController.navigate(Routes.AZAN_SETTINGS) },
                    onOpenQiblaCompass = { navController.navigate(Routes.QIBLA_COMPASS) }
                )
            }

            composable(Routes.NAMAZ_BASICS) {
                NamazBasicsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.NAMAZ_WAQT_RAKAT) {
                NamazWaqtRakatScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.FASTING_REMINDER) {
                FastingReminderScreen(
                    uiState = extrasUiState,
                    onToggleFastingReminders = { featureExtrasViewModel.setFastingRemindersEnabled(it) },
                    onToggleAyyamAlBeed = { featureExtrasViewModel.setAyyamAlBeedEnabled(it) },
                    onToggleMondayThursday = { featureExtrasViewModel.setMondayThursdayFastingEnabled(it) },
                    onSelectTiming = { featureExtrasViewModel.setFastingReminderTiming(it) },
                    onSetEveningTime = { h, m -> featureExtrasViewModel.setFastingEveningTime(h, m) },
                    onSetBeforeSuhoorMinutes = { featureExtrasViewModel.setFastingBeforeSuhoorMinutes(it) },
                    onSendTestNotification = { featureExtrasViewModel.sendTestFastingNotification() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.AZAN_SETTINGS) {
                AzanSettingsScreen(
                    uiState = extrasUiState,
                    onRequestGps = { featureExtrasViewModel.fetchGpsLocationOnce() },
                    onGpsPermissionDenied = { featureExtrasViewModel.onLocationPermissionDenied() },
                    onSelectDistrict = { featureExtrasViewModel.selectDistrict(it) },
                    onSelectGlobalCity = { featureExtrasViewModel.selectGlobalCity(it) },
                    onSaveCustomCoordinates = { lat, lng, label, zoneId ->
                        featureExtrasViewModel.setCustomCoordinates(lat, lng, label, zoneId)
                    },
                    onSelectCalculationMethod = { featureExtrasViewModel.selectCalculationMethod(it) },
                    onSelectAsrMethod = { featureExtrasViewModel.selectAsrMethod(it) },
                    onToggleMasterAzan = { featureExtrasViewModel.setMasterAzanEnabled(it) },
                    onTogglePrayerAzan = { prayer, enabled ->
                        featureExtrasViewModel.setPrayerAzanEnabled(prayer, enabled)
                    },
                    onVolumeChange = { featureExtrasViewModel.setAzanVolume(it) },
                    onPlayTestAzan = { featureExtrasViewModel.playTestAzan(it) },
                    onStopTestAzan = { featureExtrasViewModel.stopTestAzan() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.QIBLA_COMPASS) {
                QiblaCompassScreen(
                    uiState = extrasUiState,
                    onRequestGps = { featureExtrasViewModel.fetchGpsLocationOnce() },
                    onGpsPermissionDenied = { featureExtrasViewModel.onLocationPermissionDenied() },
                    onSelectDistrict = { featureExtrasViewModel.selectDistrict(it) },
                    onSelectGlobalCity = { featureExtrasViewModel.selectGlobalCity(it) },
                    onSaveCustomCoordinates = { lat, lng, label, zoneId ->
                        featureExtrasViewModel.setCustomCoordinates(lat, lng, label, zoneId)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.HADITH) {
                ImportantHadithScreen(
                    hadiths = hadiths,
                    onAddHadith = { heading, body ->
                        hadithViewModel.addHadith(heading, body)
                    },
                    onOpenHadith = { id ->
                        navController.navigate(Routes.hadithDetail(id))
                    }
                )
            }

            composable(
                route = Routes.HADITH_DETAIL,
                arguments = listOf(navArgument("hadithId") { type = NavType.LongType })
            ) { entry ->
                val hadithId = entry.arguments?.getLong("hadithId") ?: -1L
                val hadith by hadithViewModel.observeHadith(hadithId)
                    .collectAsStateWithLifecycle(initialValue = null)

                HadithDetailScreen(
                    hadith = hadith,
                    onEdit = { existing, newHeading, newBody ->
                        hadithViewModel.updateHadith(existing, newHeading, newBody)
                    },
                    onDeleteConfirmed = { id ->
                        hadithViewModel.deleteHadith(id)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    uiState = prayerUiState,
                    onSelectDistrict = { mainViewModel.selectDistrict(it) },
                    onSelectCalculationMethod = { mainViewModel.selectCalculationMethod(it) },
                    onSelectAsrMethod = { mainViewModel.selectAsrMethod(it) },
                    onToggle24Hour = { mainViewModel.setUse24HourFormat(it) },
                    onToggleBengaliDate = { mainViewModel.setShowBengaliDate(it) },
                    onToggleHijriDate = { mainViewModel.setShowHijriDate(it) },
                    onSetHijriAdjustment = { mainViewModel.setHijriAdjustment(it) },
                    onOpenAboutUs = { navController.navigate(Routes.ABOUT_US) },
                    onOpenAzanSettings = { navController.navigate(Routes.AZAN_SETTINGS) },
                    onOpenFastingReminder = { navController.navigate(Routes.FASTING_REMINDER) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ABOUT_US) {
                AboutUsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }

        AnimatedVisibility(
            visible = showBottomBar,
            enter = if (animationsEnabled) {
                fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 2 }
            } else {
                EnterTransition.None
            },
            exit = if (animationsEnabled) {
                fadeOut(tween(180)) + slideOutVertically(tween(220)) { it / 2 }
            } else {
                ExitTransition.None
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FloatingLiquidBottomBar(
                currentRoute = currentRoute,
                onTabSelected = { tab: BottomNavTab ->
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
