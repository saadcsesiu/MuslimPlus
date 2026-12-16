package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.IslamicContentRepository
import com.example.data.local.PreferencesRepository
import com.example.data.model.JummahContent
import com.example.data.model.PdfHadisEntry
import com.example.data.model.QuranEntry
import com.example.data.model.SunnahEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IslamicContentUiState(
    val isLoading: Boolean = true,
    val quranEntries: List<QuranEntry> = emptyList(),
    val hadisEntries: List<PdfHadisEntry> = emptyList(),
    val jummahContent: JummahContent? = null,
    val sunnahEntries: List<SunnahEntry> = emptyList(),
    val readQuranIds: Set<Int> = emptySet(),
    val readPdfHadisIds: Set<Int> = emptySet(),
    val loadError: String? = null
)

class IslamicContentViewModel(
    private val islamicContentRepository: IslamicContentRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private data class LoadedContent(
        val isLoading: Boolean = true,
        val quranEntries: List<QuranEntry> = emptyList(),
        val hadisEntries: List<PdfHadisEntry> = emptyList(),
        val jummahContent: JummahContent? = null,
        val sunnahEntries: List<SunnahEntry> = emptyList(),
        val loadError: String? = null
    )

    private val loadedContentFlow = MutableStateFlow(LoadedContent())

    init {
        viewModelScope.launch {
            runCatching {
                val quran = islamicContentRepository.getQuranEntries()
                val hadis = islamicContentRepository.getHadisEntries()
                val jummah = islamicContentRepository.getJummahContent()
                val sunnah = islamicContentRepository.getSunnahEntries()
                LoadedContent(
                    isLoading = false,
                    quranEntries = quran,
                    hadisEntries = hadis,
                    jummahContent = jummah,
                    sunnahEntries = sunnah,
                    loadError = null
                )
            }.onSuccess { content ->
                loadedContentFlow.value = content
            }.onFailure { err ->
                loadedContentFlow.value = LoadedContent(
                    isLoading = false,
                    loadError = err.localizedMessage ?: "তথ্য লোড করা যায়নি।"
                )
            }
        }
    }

    val uiState: StateFlow<IslamicContentUiState> = combine(
        loadedContentFlow,
        preferencesRepository.userPreferencesFlow
    ) { content, prefs ->
        IslamicContentUiState(
            isLoading = content.isLoading,
            quranEntries = content.quranEntries,
            hadisEntries = content.hadisEntries,
            jummahContent = content.jummahContent,
            sunnahEntries = content.sunnahEntries,
            readQuranIds = prefs.readQuranIds,
            readPdfHadisIds = prefs.readPdfHadisIds,
            loadError = content.loadError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IslamicContentUiState()
    )

    fun markQuranRead(id: Int) {
        viewModelScope.launch {
            preferencesRepository.markQuranRead(id)
        }
    }

    fun markPdfHadisRead(id: Int) {
        viewModelScope.launch {
            preferencesRepository.markPdfHadisRead(id)
        }
    }

    class Factory(
        private val islamicContentRepository: IslamicContentRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IslamicContentViewModel(
                islamicContentRepository = islamicContentRepository,
                preferencesRepository = preferencesRepository
            ) as T
        }
    }
}
