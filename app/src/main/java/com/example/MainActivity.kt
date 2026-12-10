package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MuslimPlusRoot
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.FeatureExtrasViewModel
import com.example.ui.viewmodel.HadithViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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

                MuslimPlusRoot(
                    mainViewModel = mainViewModel,
                    hadithViewModel = hadithViewModel,
                    featureExtrasViewModel = featureExtrasViewModel
                )
            }
        }
    }
}
