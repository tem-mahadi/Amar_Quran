package com.temmahadi.amarquran.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represents an Ayah (Verse) of the Quran
 */
data class Ayah(
    @SerializedName("number")
    val number: Int,
    
    @SerializedName("text")
    val text: String,
    
    @SerializedName("numberInSurah")
    val numberInSurah: Int,
    
    @SerializedName("juz")
    val juz: Int,
    
    @SerializedName("manzil")
    val manzil: Int,
    
    @SerializedName("page")
    val page: Int,
    
    @SerializedName("ruku")
    val ruku: Int,
    
    @SerializedName("hizbQuarter")
    val hizbQuarter: Int,
    
    @SerializedName("sajda")
    val sajda: Any? = null, // Can be Boolean or Object
    
    @SerializedName("audio")
    val audio: String? = null,
    
    @SerializedName("audioSecondary")
    val audioSecondary: List<String>? = null
) {
    /**
     * Returns ayah number in Bengali format
     */
    fun getNumberInSurahBangla(): String {
        return numberInSurah.toBanglaNumber()
    }
    
    /**
     * Check if this ayah has sajda
     */
    fun hasSajda(): Boolean {
        return when (sajda) {
            is Boolean -> sajda
            is Map<*, *> -> true
            else -> false
        }
    }
}

/**
 * Combined Ayah data with Arabic text, translation, and audio
 */
data class CombinedAyah(
    val numberInSurah: Int,
    val arabicText: String,
    val banglaTranslation: String,
    val audioUrl: String?
) {
    fun getNumberBangla(): String {
        return numberInSurah.toBanglaNumber()
    }
}
