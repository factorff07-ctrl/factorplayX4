package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val preferredAudioLanguage = repository.preferredAudioLanguage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "System Default"
    )

    fun setPreferredAudioLanguage(lang: String) {
        viewModelScope.launch {
            repository.setPreferredAudioLanguage(lang)
        }
    }
}
