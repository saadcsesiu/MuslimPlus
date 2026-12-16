package com.example

import android.content.Context
import com.example.data.local.HadithRepository
import com.example.data.local.IslamicContentRepository
import com.example.data.local.MuslimPlusDatabase
import com.example.data.local.PreferencesRepository

class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext
    private val appContext = applicationContext
    private val database: MuslimPlusDatabase by lazy {
        MuslimPlusDatabase.getInstance(appContext)
    }

    val hadithRepository: HadithRepository by lazy {
        HadithRepository(database.hadithDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(appContext)
    }

    val islamicContentRepository: IslamicContentRepository by lazy {
        IslamicContentRepository(appContext)
    }
}
