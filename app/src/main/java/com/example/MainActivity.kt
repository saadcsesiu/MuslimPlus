package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.NotificationHelper
import com.example.ui.DailyContentDeepLink
import com.example.ui.MuslimPlusRoot
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.FeatureExtrasViewModel
import com.example.ui.viewmodel.HadithViewModel
import com.example.ui.viewmodel.IslamicContentViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }
    private var pendingDeepLink by mutableStateOf<DailyContentDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDeepLink = NotificationHelper.parseDailyDeepLink(intent)

        setContent {
            MuslimPlusTheme {
                val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(appContainer.preferencesRepository)
                )
                val hadithViewModel: HadithViewModel = viewModel(
                    factory = HadithViewModel.Factory(appContainer.hadithRepository)
                )
                val featureExtrasViewModel: FeatureExtrasViewModel = viewModel(
                    factory = FeatureExtrasViewModel.Factory(
                        appContainer.applicationContext,
                        appContainer.preferencesRepository
                    )
                )
                val islamicContentViewModel: IslamicContentViewModel = viewModel(
                    factory = IslamicContentViewModel.Factory(
                        appContainer.islamicContentRepository,
                        appContainer.preferencesRepository
                    )
                )

                MuslimPlusRoot(
                    mainViewModel = mainViewModel,
                    hadithViewModel = hadithViewModel,
                    featureExtrasViewModel = featureExtrasViewModel,
                    islamicContentViewModel = islamicContentViewModel,
                    pendingDeepLink = pendingDeepLink,
                    onConsumeDeepLink = { pendingDeepLink = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationHelper.parseDailyDeepLink(intent)?.let { link ->
            pendingDeepLink = link
        }
    }
}
