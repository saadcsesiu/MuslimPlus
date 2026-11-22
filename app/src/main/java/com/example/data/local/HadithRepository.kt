package com.example.data.local

import kotlinx.coroutines.flow.Flow

class HadithRepository(private val hadithDao: HadithDao) {
    val allHadiths: Flow<List<HadithEntity>> = hadithDao.getAllHadiths()

    fun getHadithById(id: Long): Flow<HadithEntity?> = hadithDao.getHadithById(id)

    suspend fun addHadith(heading: String, body: String): Long {
        val now = System.currentTimeMillis()
        return hadithDao.insertHadith(
            HadithEntity(
                heading = heading.trim(),
                body = body.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateHadith(existing: HadithEntity, newHeading: String, newBody: String) {
        hadithDao.updateHadith(
            existing.copy(
                heading = newHeading.trim(),
                body = newBody.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHadithById(id: Long) {
        hadithDao.deleteHadithById(id)
    }
}
