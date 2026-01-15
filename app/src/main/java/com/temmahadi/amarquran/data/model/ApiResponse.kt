package com.temmahadi.amarquran.data.model

import com.google.gson.annotations.SerializedName

/**
 * Generic API response wrapper from Al Quran Cloud API
 */
data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: T?
)

/**
 * Response for all surahs list
 */
data class SurahListResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: List<Surah>?
)

/**
 * Surah detail with ayahs
 */
data class SurahDetail(
    @SerializedName("number")
    val number: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("englishName")
    val englishName: String,
    
    @SerializedName("englishNameTranslation")
    val englishNameTranslation: String,
    
    @SerializedName("revelationType")
    val revelationType: String,
    
    @SerializedName("numberOfAyahs")
    val numberOfAyahs: Int,
    
    @SerializedName("ayahs")
    val ayahs: List<Ayah>,
    
    @SerializedName("edition")
    val edition: Edition?
)

/**
 * Edition information (translation/audio source)
 */
data class Edition(
    @SerializedName("identifier")
    val identifier: String,
    
    @SerializedName("language")
    val language: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("englishName")
    val englishName: String,
    
    @SerializedName("format")
    val format: String,
    
    @SerializedName("type")
    val type: String,
    
    @SerializedName("direction")
    val direction: String?
)

/**
 * Response for multiple editions (Arabic, Translation, Audio)
 */
data class MultiEditionResponse(
    @SerializedName("code")
    val code: Int,
    
    @SerializedName("status")
    val status: String,
    
    @SerializedName("data")
    val data: List<SurahDetail>?
)
