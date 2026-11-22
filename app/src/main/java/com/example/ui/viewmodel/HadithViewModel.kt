package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HadithEntity
import com.example.data.local.HadithRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HadithViewModel(
    private val repository: HadithRepository
) : ViewModel() {

    val hadiths: StateFlow<List<HadithEntity>> = repository.allHadiths
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeHadith(id: Long): Flow<HadithEntity?> = repository.getHadithById(id)

    fun addHadith(heading: String, body: String) {
        if (heading.isBlank() || body.isBlank()) return
        viewModelScope.launch {
            repository.addHadith(heading, body)
        }
    }

    fun updateHadith(existing: HadithEntity, heading: String, body: String) {
        if (heading.isBlank() || body.isBlank()) return
        viewModelScope.launch {
            repository.updateHadith(existing, heading, body)
        }
    }

    fun deleteHadith(id: Long) {
        viewModelScope.launch {
            repository.deleteHadithById(id)
        }
    }

    class Factory(
        private val repository: HadithRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HadithViewModel(repository) as T
        }
    }
}
