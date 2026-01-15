package com.temmahadi.amarquran.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.temmahadi.amarquran.data.model.Resource
import com.temmahadi.amarquran.data.model.Surah
import com.temmahadi.amarquran.data.repository.QuranRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the main Surah list screen
 * Handles fetching and caching of all 114 Surahs
 */
class SurahListViewModel(
    private val repository: QuranRepository
) : ViewModel() {
    
    // LiveData for surah list state
    private val _surahList = MutableLiveData<Resource<List<Surah>>>()
    val surahList: LiveData<Resource<List<Surah>>> = _surahList
    
    // Track if data has been loaded
    private var isDataLoaded = false
    
    init {
        // Load surahs on ViewModel creation
        loadSurahs()
    }
    
    /**
     * Load all surahs from repository
     * Uses offline-first strategy
     */
    fun loadSurahs() {
        viewModelScope.launch {
            repository.getAllSurahs().collect { resource ->
                _surahList.postValue(resource)
                if (resource is Resource.Success) {
                    isDataLoaded = true
                }
            }
        }
    }
    
    /**
     * Refresh surahs from network
     * Called on pull-to-refresh
     */
    fun refreshSurahs() {
        loadSurahs()
    }
    
    /**
     * Search surahs by name (Arabic or English)
     */
    fun searchSurahs(query: String): List<Surah> {
        val currentList = _surahList.value?.data ?: emptyList()
        if (query.isBlank()) return currentList
        
        return currentList.filter { surah ->
            surah.name.contains(query, ignoreCase = true) ||
            surah.englishName.contains(query, ignoreCase = true) ||
            surah.englishNameTranslation.contains(query, ignoreCase = true) ||
            surah.number.toString() == query
        }
    }
    
    /**
     * Factory for creating SurahListViewModel with dependencies
     */
    class Factory(
        private val repository: QuranRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SurahListViewModel::class.java)) {
                return SurahListViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
