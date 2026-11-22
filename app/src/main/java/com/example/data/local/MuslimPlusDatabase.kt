package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HadithEntity::class], version = 1, exportSchema = false)
abstract class MuslimPlusDatabase : RoomDatabase() {
    abstract fun hadithDao(): HadithDao

    companion object {
        @Volatile
        private var INSTANCE: MuslimPlusDatabase? = null

        fun getInstance(context: Context): MuslimPlusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MuslimPlusDatabase::class.java,
                    "muslim_plus_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
