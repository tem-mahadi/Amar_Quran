package com.temmahadi.amarquran.ui.viewmodel

import android.media.MediaPlayer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.temmahadi.amarquran.data.model.CombinedAyah
import com.temmahadi.amarquran.data.model.Resource
import com.temmahadi.amarquran.data.repository.QuranRepository
import com.temmahadi.amarquran.data.repository.SurahDetailResult
import kotlinx.coroutines.launch

/**
 * ViewModel for Surah detail screen
 * Handles fetching Surah details and audio playback
 */
class SurahDetailViewModel(
    private val repository: QuranRepository
) : ViewModel() {
    
    // LiveData for surah detail state
    private val _surahDetail = MutableLiveData<Resource<SurahDetailResult>>()
    val surahDetail: LiveData<Resource<SurahDetailResult>> = _surahDetail
    
    // Audio playback state
    private val _isPlaying = MutableLiveData(false)
    val isPlaying: LiveData<Boolean> = _isPlaying
    
    private val _currentAyahPlaying = MutableLiveData(-1)
    val currentAyahPlaying: LiveData<Int> = _currentAyahPlaying
    
    private val _audioProgress = MutableLiveData(0)
    val audioProgress: LiveData<Int> = _audioProgress
    
    private val _isAudioLoading = MutableLiveData(false)
    val isAudioLoading: LiveData<Boolean> = _isAudioLoading
    
    // MediaPlayer instance
    private var mediaPlayer: MediaPlayer? = null
    private var currentAudioUrls: List<String> = emptyList()
    private var currentAyahIndex = 0
    
    // Current surah number being displayed
    private var currentSurahNumber: Int = 0
    
    /**
     * Load Surah details by number
     */
    fun loadSurahDetail(surahNumber: Int) {
        currentSurahNumber = surahNumber
        viewModelScope.launch {
            repository.getSurahDetail(surahNumber).collect { resource ->
                _surahDetail.postValue(resource)
                
                // Store audio URLs when data is loaded
                if (resource is Resource.Success) {
                    currentAudioUrls = resource.data?.ayahs?.mapNotNull { it.audioUrl } ?: emptyList()
                }
            }
        }
    }
    
    /**
     * Play all ayahs sequentially starting from a specific ayah
     */
    fun playFromAyah(ayahIndex: Int = 0) {
        if (currentAudioUrls.isEmpty()) return
        
        currentAyahIndex = ayahIndex.coerceIn(0, currentAudioUrls.size - 1)
        playCurrentAyah()
    }
    
    /**
     * Play a specific ayah
     */
    fun playAyah(ayah: CombinedAyah) {
        val index = currentAudioUrls.indexOfFirst { 
            _surahDetail.value?.data?.ayahs?.getOrNull(currentAudioUrls.indexOf(it))?.numberInSurah == ayah.numberInSurah 
        }
        if (index >= 0) {
            currentAyahIndex = index
            playCurrentAyah()
        }
    }
    
    /**
     * Play the current ayah audio
     */
    private fun playCurrentAyah() {
        if (currentAyahIndex >= currentAudioUrls.size) {
            stopPlayback()
            return
        }
        
        val audioUrl = currentAudioUrls[currentAyahIndex]
        
        _isAudioLoading.postValue(true)
        
        releaseMediaPlayer()
        
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(audioUrl)
                setOnPreparedListener {
                    _isAudioLoading.postValue(false)
                    _isPlaying.postValue(true)
                    _currentAyahPlaying.postValue(currentAyahIndex + 1)
                    start()
                }
                setOnCompletionListener {
                    // Move to next ayah
                    currentAyahIndex++
                    if (currentAyahIndex < currentAudioUrls.size) {
                        playCurrentAyah()
                    } else {
                        stopPlayback()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _isAudioLoading.postValue(false)
                    _isPlaying.postValue(false)
                    true
                }
                prepareAsync()
            } catch (e: Exception) {
                _isAudioLoading.postValue(false)
                _isPlaying.postValue(false)
            }
        }
    }
    
    /**
     * Toggle play/pause
     */
    fun togglePlayPause() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
                _isPlaying.postValue(false)
            } else {
                player.start()
                _isPlaying.postValue(true)
            }
        } ?: run {
            // Start from beginning if no player exists
            playFromAyah(0)
        }
    }
    
    /**
     * Pause playback
     */
    fun pausePlayback() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isPlaying.postValue(false)
            }
        }
    }
    
    /**
     * Resume playback
     */
    fun resumePlayback() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                _isPlaying.postValue(true)
            }
        }
    }
    
    /**
     * Stop playback and reset
     */
    fun stopPlayback() {
        releaseMediaPlayer()
        _isPlaying.postValue(false)
        _currentAyahPlaying.postValue(-1)
        _audioProgress.postValue(0)
        currentAyahIndex = 0
    }
    
    /**
     * Skip to next ayah
     */
    fun skipToNext() {
        if (currentAyahIndex < currentAudioUrls.size - 1) {
            currentAyahIndex++
            playCurrentAyah()
        }
    }
    
    /**
     * Skip to previous ayah
     */
    fun skipToPrevious() {
        if (currentAyahIndex > 0) {
            currentAyahIndex--
            playCurrentAyah()
        }
    }
    
    /**
     * Release media player resources
     */
    private fun releaseMediaPlayer() {
        mediaPlayer?.apply {
            try {
                if (isPlaying) stop()
                release()
            } catch (e: Exception) {
                // Ignore
            }
        }
        mediaPlayer = null
    }
    
    /**
     * Clean up resources when ViewModel is destroyed
     */
    override fun onCleared() {
        super.onCleared()
        releaseMediaPlayer()
    }
    
    /**
     * Factory for creating SurahDetailViewModel with dependencies
     */
    class Factory(
        private val repository: QuranRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SurahDetailViewModel::class.java)) {
                return SurahDetailViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
