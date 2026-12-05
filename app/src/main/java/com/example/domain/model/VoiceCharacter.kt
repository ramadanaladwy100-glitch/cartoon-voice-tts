package com.example.domain.model

import androidx.compose.ui.graphics.Color

enum class VoiceCategory(val labelAr: String) {
    ALL("الكل"),
    CARTOON("أصوات كرتون"),
    COMEDY("كوميديا مصرية"),
    STORYTELLER("حكايات وإلقاء"),
    CLONED("أصواتي المستنسخة")
}

enum class VoiceAvatarStyle {
    SPONGE,
    STAR,
    CRAB,
    COMEDIAN,
    PRANKSTER,
    SQUID,
    PRINCESS,
    STORYTELLER,
    CLONED_MIC
}

/**
 * Extensible Voice Character definition for Cairo Egyptian Arabic TTS.
 * Add new characters by registering a [VoiceCharacter] instance inside [com.example.data.catalog.VoiceCatalog].
 */
data class VoiceCharacter(
    val id: String,
    val nameAr: String,
    val roleAr: String,
    val badgeAr: String,
    val category: VoiceCategory,
    val geminiVoiceName: String,
    val audioProfilePrompt: String,
    val directorsNotesPrompt: String,
    val samplePhraseCairoAr: String,
    val defaultPitch: Float = 1.0f,
    val defaultSpeed: Float = 1.0f,
    val accentColor: Color,
    val secondaryColor: Color,
    val avatarStyle: VoiceAvatarStyle,
    val isCloned: Boolean = false,
    val toneDescriptionAr: String = ""
)
