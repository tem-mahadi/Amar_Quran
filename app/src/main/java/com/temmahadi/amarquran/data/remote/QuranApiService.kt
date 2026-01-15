package com.temmahadi.amarquran.data.remote

import com.temmahadi.amarquran.data.model.MultiEditionResponse
import com.temmahadi.amarquran.data.model.SurahListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit API interface for Al Quran Cloud API
 * Base URL: https://api.alquran.cloud/v1/
 */
interface QuranApiService {
    
    /**
     * Get all 114 Surahs basic information
     */
    @GET("surah")
    suspend fun getAllSurahs(): Response<SurahListResponse>
    
    /**
     * Get a specific Surah with multiple editions
     * @param surahNumber The Surah number (1-114)
     * @param editions Comma-separated edition identifiers
     * 
     * Example: /surah/1/editions/quran-uthmani,bn.bengali,ar.alafasy
     */
    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahWithEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String = EDITIONS
    ): Response<MultiEditionResponse>
    
    /**
     * Get a specific Surah with Arabic text only
     */
    @GET("surah/{surahNumber}/quran-uthmani")
    suspend fun getSurahArabic(
        @Path("surahNumber") surahNumber: Int
    ): Response<MultiEditionResponse>
    
    /**
     * Get Surah with Bangla translation
     */
    @GET("surah/{surahNumber}/bn.bengali")
    suspend fun getSurahBangla(
        @Path("surahNumber") surahNumber: Int
    ): Response<MultiEditionResponse>
    
    companion object {
        const val BASE_URL = "https://api.alquran.cloud/v1/"
        
        // Edition identifiers
        const val ARABIC_EDITION = "quran-uthmani"
        const val BANGLA_EDITION = "bn.bengali"
        const val AUDIO_EDITION = "ar.alafasy"
        
        // Combined editions for single API call
        const val EDITIONS = "$ARABIC_EDITION,$BANGLA_EDITION,$AUDIO_EDITION"
    }
}
