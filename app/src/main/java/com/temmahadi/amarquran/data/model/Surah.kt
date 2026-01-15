package com.temmahadi.amarquran.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Represents a Surah (Chapter) of the Quran
 * Used for both API response and Room database entity
 */
@Entity(tableName = "surahs")
data class Surah(
    @PrimaryKey
    @SerializedName("number")
    val number: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("englishName")
    val englishName: String,
    
    @SerializedName("englishNameTranslation")
    val englishNameTranslation: String,
    
    @SerializedName("numberOfAyahs")
    val numberOfAyahs: Int,
    
    @SerializedName("revelationType")
    val revelationType: String
) {
    /**
     * Returns Bengali name for revelation type
     */
    fun getRevelationTypeBangla(): String {
        return when (revelationType.lowercase()) {
            "meccan" -> "মক্কী"
            "medinan" -> "মাদানী"
            else -> revelationType
        }
    }
    
    /**
     * Returns formatted Surah number in Bengali
     */
    fun getNumberBangla(): String {
        return number.toBanglaNumber()
    }
    
    /**
     * Returns formatted ayah count in Bengali
     */
    fun getAyahCountBangla(): String {
        return "${numberOfAyahs.toBanglaNumber()} আয়াত"
    }
}

/**
 * Extension function to convert integer to Bengali numerals
 */
fun Int.toBanglaNumber(): String {
    val banglaDigits = arrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return this.toString().map { banglaDigits[it.digitToInt()] }.joinToString("")
}
