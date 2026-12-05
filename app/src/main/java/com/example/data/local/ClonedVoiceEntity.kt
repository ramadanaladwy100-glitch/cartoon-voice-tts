package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloned_voices")
data class ClonedVoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameAr: String,
    val baseGeminiVoice: String,
    val pitchFactor: Float,
    val speedFactor: Float,
    val toneDescriptionAr: String,
    val audioProfilePrompt: String,
    val directorsNotesPrompt: String,
    val sampleWavPath: String,
    val createdAt: Long = System.currentTimeMillis()
)
