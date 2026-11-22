package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "important_hadiths")
data class HadithEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heading: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
