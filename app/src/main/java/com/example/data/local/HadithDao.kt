package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HadithDao {
    @Query("SELECT * FROM important_hadiths ORDER BY createdAt DESC, id DESC")
    fun getAllHadiths(): Flow<List<HadithEntity>>

    @Query("SELECT * FROM important_hadiths WHERE id = :id LIMIT 1")
    fun getHadithById(id: Long): Flow<HadithEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadith(hadith: HadithEntity): Long

    @Update
    suspend fun updateHadith(hadith: HadithEntity)

    @Query("DELETE FROM important_hadiths WHERE id = :id")
    suspend fun deleteHadithById(id: Long)
}
