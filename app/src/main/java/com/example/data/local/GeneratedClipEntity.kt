package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "generated_clips")
data class GeneratedClipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val rawText: String,
    val spokenText: String,
    val voiceId: String,
    val voiceNameAr: String,
    val wavFilePath: String,
    val durationMs: Long,
    val pitch: Float,
    val speed: Float,
    val createdAt: Long = System.currentTimeMillis()
)
