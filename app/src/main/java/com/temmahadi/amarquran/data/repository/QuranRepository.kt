package com.temmahadi.amarquran.data.repository

import com.temmahadi.amarquran.data.local.SurahDao
import com.temmahadi.amarquran.data.model.CombinedAyah
import com.temmahadi.amarquran.data.model.ErrorMessages
import com.temmahadi.amarquran.data.model.Resource
import com.temmahadi.amarquran.data.model.Surah
import com.temmahadi.amarquran.data.model.SurahDetail
import com.temmahadi.amarquran.data.remote.QuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException

/**
 * Repository class that handles data operations.
 * Acts as a single source of truth by combining remote API and local database.
 * Implements offline-first strategy with network caching.
 */
class QuranRepository(
    private val apiService: QuranApiService,
    private val surahDao: SurahDao
) {
    
    /**
     * Get all surahs with offline-first strategy
     * 1. Emit cached data first (if available)
     * 2. Fetch from network
     * 3. Cache new data
     * 4. Emit fresh data
     */
    fun getAllSurahs(): Flow<Resource<List<Surah>>> = flow {
        emit(Resource.Loading())
        
        // Try to get cached data first
        val cachedSurahs = surahDao.getAllSurahs()
        if (cachedSurahs.isNotEmpty()) {
            emit(Resource.Loading(cachedSurahs))
        }
        
        try {
            // Fetch from network
            val response = apiService.getAllSurahs()
            
            if (response.isSuccessful && response.body() != null) {
                val surahs = response.body()!!.data
                if (surahs != null && surahs.isNotEmpty()) {
                    // Cache the data
                    surahDao.deleteAllSurahs()
                    surahDao.insertAllSurahs(surahs)
                    emit(Resource.Success(surahs))
                } else {
                    // No data from API, use cache if available
                    if (cachedSurahs.isNotEmpty()) {
                        emit(Resource.Success(cachedSurahs))
                    } else {
                        emit(Resource.Error(ErrorMessages.NO_DATA))
                    }
                }
            } else {
                // Server error, use cache if available
                if (cachedSurahs.isNotEmpty()) {
                    emit(Resource.Error(ErrorMessages.SERVER_ERROR, cachedSurahs))
                } else {
                    emit(Resource.Error(ErrorMessages.SERVER_ERROR))
                }
            }
        } catch (e: IOException) {
            // Network error, use cache if available
            if (cachedSurahs.isNotEmpty()) {
                emit(Resource.Error(ErrorMessages.NETWORK_ERROR, cachedSurahs))
            } else {
                emit(Resource.Error(ErrorMessages.NETWORK_ERROR))
            }
        } catch (e: Exception) {
            // Unknown error
            if (cachedSurahs.isNotEmpty()) {
                emit(Resource.Error(ErrorMessages.UNKNOWN_ERROR, cachedSurahs))
            } else {
                emit(Resource.Error(ErrorMessages.UNKNOWN_ERROR))
            }
        }
    }.flowOn(Dispatchers.IO)
    
    /**
     * Get Surah details with Arabic text, Bangla translation, and audio URLs
     * @param surahNumber The Surah number (1-114)
     * @return Combined ayah data with all editions
     */
    fun getSurahDetail(surahNumber: Int): Flow<Resource<SurahDetailResult>> = flow {
        emit(Resource.Loading())
        
        try {
            val response = apiService.getSurahWithEditions(surahNumber)
            
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!.data
                
                if (data != null && data.size >= 3) {
                    // data[0] = Arabic (quran-uthmani)
                    // data[1] = Bangla translation (bn.bengali)
                    // data[2] = Audio (ar.alafasy)
                    
                    val arabicSurah = data[0]
                    val banglaSurah = data[1]
                    val audioSurah = data[2]
                    
                    // Combine ayahs from all editions
                    val combinedAyahs = combineAyahs(arabicSurah, banglaSurah, audioSurah)
                    
                    // Get Surah audio URL (first ayah's audio for full surah)
                    val surahAudioUrl = audioSurah.ayahs.firstOrNull()?.audio
                    
                    val result = SurahDetailResult(
                        surahNumber = surahNumber,
                        surahNameArabic = arabicSurah.name,
                        surahNameEnglish = arabicSurah.englishName,
                        surahNameTranslation = arabicSurah.englishNameTranslation,
                        revelationType = arabicSurah.revelationType,
                        totalAyahs = arabicSurah.numberOfAyahs,
                        ayahs = combinedAyahs,
                        surahAudioUrl = surahAudioUrl
                    )
                    
                    emit(Resource.Success(result))
                } else {
                    emit(Resource.Error(ErrorMessages.NO_DATA))
                }
            } else {
                emit(Resource.Error(ErrorMessages.SERVER_ERROR))
            }
        } catch (e: IOException) {
            emit(Resource.Error(ErrorMessages.NETWORK_ERROR))
        } catch (e: Exception) {
            emit(Resource.Error(ErrorMessages.UNKNOWN_ERROR))
        }
    }.flowOn(Dispatchers.IO)
    
    /**
     * Combine Arabic, Bangla, and Audio data into single ayah objects
     */
    private fun combineAyahs(
        arabicSurah: SurahDetail,
        banglaSurah: SurahDetail,
        audioSurah: SurahDetail
    ): List<CombinedAyah> {
        val combinedList = mutableListOf<CombinedAyah>()
        
        for (i in arabicSurah.ayahs.indices) {
            val arabicAyah = arabicSurah.ayahs[i]
            val banglaAyah = banglaSurah.ayahs.getOrNull(i)
            val audioAyah = audioSurah.ayahs.getOrNull(i)
            
            combinedList.add(
                CombinedAyah(
                    numberInSurah = arabicAyah.numberInSurah,
                    arabicText = arabicAyah.text,
                    banglaTranslation = banglaAyah?.text ?: "",
                    audioUrl = audioAyah?.audio
                )
            )
        }
        
        return combinedList
    }
    
    /**
     * Get audio URLs for all ayahs in a surah
     */
    fun getAyahAudioUrls(surahNumber: Int): Flow<Resource<List<String>>> = flow {
        emit(Resource.Loading())
        
        try {
            val response = apiService.getSurahWithEditions(
                surahNumber,
                QuranApiService.AUDIO_EDITION
            )
            
            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!.data
                if (data != null && data.isNotEmpty()) {
                    val audioUrls = data[0].ayahs.mapNotNull { it.audio }
                    emit(Resource.Success(audioUrls))
                } else {
                    emit(Resource.Error(ErrorMessages.NO_DATA))
                }
            } else {
                emit(Resource.Error(ErrorMessages.SERVER_ERROR))
            }
        } catch (e: IOException) {
            emit(Resource.Error(ErrorMessages.NETWORK_ERROR))
        } catch (e: Exception) {
            emit(Resource.Error(ErrorMessages.UNKNOWN_ERROR))
        }
    }.flowOn(Dispatchers.IO)
}

/**
 * Data class to hold combined Surah detail result
 */
data class SurahDetailResult(
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val surahNameTranslation: String,
    val revelationType: String,
    val totalAyahs: Int,
    val ayahs: List<CombinedAyah>,
    val surahAudioUrl: String?
) {
    /**
     * Get revelation type in Bengali
     */
    fun getRevelationTypeBangla(): String {
        return when (revelationType.lowercase()) {
            "meccan" -> "মক্কী"
            "medinan" -> "মাদানী"
            else -> revelationType
        }
    }
}
