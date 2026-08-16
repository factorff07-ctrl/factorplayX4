package com.example.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.MediaItemModel
import com.example.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: MediaRepository) : ViewModel() {

    private val _mediaList = MutableStateFlow<List<MediaItemModel>>(emptyList())
    val mediaList = _mediaList.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadAllMedia()
    }

    fun loadAllMedia() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllMedia()
                .catch { e -> 
                    e.printStackTrace()
                    _isLoading.value = false
                }
                .collect { list ->
                    _mediaList.value = list
                    _isLoading.value = false
                }
        }
    }
}
