package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.domain.SettingsRepository
import com.example.media.MediaStoreScanner
import com.example.player.MediaEngine
import com.example.ui.library.LibraryViewModel
import com.example.ui.settings.SettingsViewModel

class AppViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    
    // Lazy initialized singletons for the application scope
    private val repository by lazy { MediaStoreScanner(context.applicationContext) }
    private val mediaEngine by lazy { MediaEngine(context.applicationContext) }
    private val settingsRepository by lazy { SettingsRepository(context.applicationContext) }
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LibraryViewModel::class.java) -> {
                LibraryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PlayerViewModel::class.java) -> {
                PlayerViewModel(mediaEngine, settingsRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(settingsRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
