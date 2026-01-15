package com.temmahadi.amarquran.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.temmahadi.amarquran.data.model.Surah

/**
 * Room Database for Amar Quran app
 * Stores Surah list for offline access
 */
@Database(
    entities = [Surah::class],
    version = 1,
    exportSchema = false
)
abstract class QuranDatabase : RoomDatabase() {
    
    /**
     * Get SurahDao for database operations
     */
    abstract fun surahDao(): SurahDao
    
    companion object {
        private const val DATABASE_NAME = "amar_quran_db"
        
        @Volatile
        private var INSTANCE: QuranDatabase? = null
        
        /**
         * Get singleton instance of database
         * Thread-safe with double-check locking
         */
        fun getInstance(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        /**
         * Build Room database instance
         */
        private fun buildDatabase(context: Context): QuranDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                QuranDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration() // Simple migration strategy for v1
                .build()
        }
    }
}
