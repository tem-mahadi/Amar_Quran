package com.temmahadi.amarquran.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.temmahadi.amarquran.data.model.Surah

/**
 * Data Access Object for Surah entity
 * Provides methods to interact with the surahs table
 */
@Dao
interface SurahDao {
    
    /**
     * Get all surahs from database
     */
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    suspend fun getAllSurahs(): List<Surah>
    
    /**
     * Get a specific surah by number
     */
    @Query("SELECT * FROM surahs WHERE number = :surahNumber")
    suspend fun getSurahByNumber(surahNumber: Int): Surah?
    
    /**
     * Insert a list of surahs
     * Replaces existing data on conflict
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSurahs(surahs: List<Surah>)
    
    /**
     * Insert a single surah
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurah(surah: Surah)
    
    /**
     * Delete all surahs from database
     */
    @Query("DELETE FROM surahs")
    suspend fun deleteAllSurahs()
    
    /**
     * Get count of surahs in database
     */
    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int
    
    /**
     * Check if database has cached data
     */
    suspend fun hasCachedData(): Boolean {
        return getSurahCount() > 0
    }
}
