package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.local.ClonedVoiceEntity
import com.example.domain.model.VoiceAvatarStyle
import com.example.domain.model.VoiceCategory
import com.example.domain.model.VoiceCharacter

/**
 * Extensible registry for Cairo Egyptian Arabic cartoon & comedic voice characters.
 * New characters can be appended to [builtInVoices] or registered dynamically via [registerCustomVoice].
 */
object VoiceCatalog {

    private val customRegisteredVoices = mutableListOf<VoiceCharacter>()

    val builtInVoices: List<VoiceCharacter> = listOf(
        VoiceCharacter(
            id = "spongebob_cairo",
            nameAr = "سبونج بوب",
            roleAr = "الإسفنجي المرح • طاقة عالية",
            badgeAr = "الأشهر",
            category = VoiceCategory.CARTOON,
            geminiVoiceName = "Puck",
            audioProfilePrompt = "Bright, hyper-enthusiastic, bubbly young male cartoon sponge character dubbed in classic Cairo Egyptian Arabic TV cartoon style. Playful nasal-bright resonance, infectious childish joy.",
            directorsNotesPrompt = "Speak in lively, upbeat Cairo Egyptian Colloquial Arabic (العامية المصرية القاهروية). Keep energy sky-high, bright cartoon inflection, upbeat bouncy rhythm, and occasional cheerful cartoon giggle if natural.",
            samplePhraseCairoAr = "يَا سَلَامْ عَلَى الصَّبَاحِ الْجَمِيلِ! إِزَّيَّكُمْ يَا أَصْحَابِي، أَنَا جَاهِزْ النَّهَارْدَه نِعْمِلْ أَحْلَى مُغَامَرَة فِي الدُّنْيَا!",
            defaultPitch = 1.24f,
            defaultSpeed = 1.06f,
            accentColor = Color(0xFFFFC300),
            secondaryColor = Color(0xFF00B4D8),
            avatarStyle = VoiceAvatarStyle.SPONGE
        ),
        VoiceCharacter(
            id = "patrick_cairo",
            nameAr = "بسيط نجم",
            roleAr = "الصاحب الطيب • نبرة بطيئة مرحة",
            badgeAr = "كوميدي",
            category = VoiceCategory.CARTOON,
            geminiVoiceName = "Charon",
            audioProfilePrompt = "Goofy, lovable, dim-witted deep male cartoon starfish character dubbed in Cairo Egyptian Arabic. Warm, slightly sluggish and bewildered friendly tone.",
            directorsNotesPrompt = "Speak in relaxed, slow-paced Cairo Egyptian Arabic with a charmingly confused, big-hearted cartoon delivery. Stretch vowels slightly as if thinking slowly.",
            samplePhraseCairoAr = "هَوَّ إِيهِ السُّؤَالْ الصَّعْبْ دَه؟ أَنَا الصَّرَاحَة مِشْ فَاهِمْ حَاجَة، بَسْ مَوَافِقْ مَعَاكَ مِيَّة فِي الْمِيَّة!",
            defaultPitch = 0.84f,
            defaultSpeed = 0.90f,
            accentColor = Color(0xFFFF6B8B),
            secondaryColor = Color(0xFF8CD867),
            avatarStyle = VoiceAvatarStyle.STAR
        ),
        VoiceCharacter(
            id = "krabs_cairo",
            nameAr = "مستر سلطع",
            roleAr = "أبو القرش • صوت أجش متحمس",
            badgeAr = "حماس",
            category = VoiceCategory.CARTOON,
            geminiVoiceName = "Fenrir",
            audioProfilePrompt = "Gruff, raspy, greedy old sea-captain cartoon boss dubbed in Cairo Egyptian Arabic. Dramatic gravelly bark with comedic obsession over money.",
            directorsNotesPrompt = "Deliver in bold, theatrical, raspy Cairo Egyptian Arabic with punchy emphasis on key words and rapid excited bursts like a cartoon boss.",
            samplePhraseCairoAr = "فُلُوسِي! فُلُوسِي الْحِلْوَة! مَفِيشْ وَلَا قِرْشْ هَيِطْلَعْ مِنْ جِيبِي النَّهَارْدَه، اِسْمَعُوا الْكَلَامْ!",
            defaultPitch = 0.90f,
            defaultSpeed = 1.08f,
            accentColor = Color(0xFFE63946),
            secondaryColor = Color(0xFFFFB703),
            avatarStyle = VoiceAvatarStyle.CRAB
        ),
        VoiceCharacter(
            id = "henedy_cairo",
            nameAr = "محمد هنيدي",
            roleAr = "الكوميديان القاهري • إفيهات سريعة",
            badgeAr = "نجم مصر",
            category = VoiceCategory.COMEDY,
            geminiVoiceName = "Puck",
            audioProfilePrompt = "Classic Egyptian comedy star voice style from downtown Cairo — sharp, witty, fast-talking, expressive high-tenor comedic delivery with playful sarcasm.",
            directorsNotesPrompt = "Speak in authentic, punchy, street-smart Cairo Egyptian Arabic like a beloved Egyptian comedy film actor. Quick comedic pauses, animated rises in pitch on punchlines.",
            samplePhraseCairoAr = "إِيهِ يَا عَمْ الشَّغْلَانَة دِي! دَه إِحْنَا لَوْ كُنَّا بِنْزُقْ عَرَبِيَّة مَكُنَّاشْ هَنِتْأَخَّرْ كِدَه، يَلَّا يَا بَاشَا!",
            defaultPitch = 1.13f,
            defaultSpeed = 1.12f,
            accentColor = Color(0xFFFF8800),
            secondaryColor = Color(0xFF3A86FF),
            avatarStyle = VoiceAvatarStyle.COMEDIAN
        ),
        VoiceCharacter(
            id = "ramez_cairo",
            nameAr = "رامز جلال",
            roleAr = "ملك المقالب • حماس وإثارة",
            badgeAr = "تريند",
            category = VoiceCategory.COMEDY,
            geminiVoiceName = "Orus",
            audioProfilePrompt = "Mischievous, high-energy Egyptian prank show host from Cairo. Dramatic hype, playful teasing, theatrical suspense and rapid enthusiastic bursts.",
            directorsNotesPrompt = "Deliver in high-adrenaline, mischievous Cairo Egyptian Arabic TV showman cadence. Build suspense, sound playful and teasing, emphasize dramatic words.",
            samplePhraseCairoAr = "أَهْلًا بِيكُمْ فِي أَقْوَى مَقْلَبْ فِي التَّارِيخْ! الضَّحِيَّة النَّهَارْدَه مِشْ عَارِفْ إِيهِ الِّي مِسْتَنِّيهِ، رَكِّزْ مَعَايَا!",
            defaultPitch = 1.04f,
            defaultSpeed = 1.12f,
            accentColor = Color(0xFF7B2CBF),
            secondaryColor = Color(0xFFFF006E),
            avatarStyle = VoiceAvatarStyle.PRANKSTER
        ),
        VoiceCharacter(
            id = "squidward_cairo",
            nameAr = "شفيق حبار",
            roleAr = "الجار المتذمر • نبرة ساخرة",
            badgeAr = "ساخر",
            category = VoiceCategory.CARTOON,
            geminiVoiceName = "Charon",
            audioProfilePrompt = "Dry, nasal, perpetually annoyed and sarcastic artistic neighbor cartoon character dubbed in Cairo Egyptian Arabic.",
            directorsNotesPrompt = "Speak in deadpan, slightly weary, sarcastic Cairo Egyptian Arabic with theatrical sighs and unimpressed comedic dryness.",
            samplePhraseCairoAr = "يَا رَبِّي عَلَى الدَّوْشَة دِي! هَوَّ مَفِيشْ حَدْ يِعْرَفْ يِرْتَاحْ شْوَيَّة فِي الْعِمَارَة دِي مِنْ غِيرْ إِزْعَاجْ؟",
            defaultPitch = 0.96f,
            defaultSpeed = 0.96f,
            accentColor = Color(0xFF2EC4B6),
            secondaryColor = Color(0xFF5E60CE),
            avatarStyle = VoiceAvatarStyle.SQUID
        ),
        VoiceCharacter(
            id = "princess_cairo",
            nameAr = "الأميرة مرح",
            roleAr = "كرتون بنات • صوت دافئ مشرق",
            badgeAr = "حكايات",
            category = VoiceCategory.CARTOON,
            geminiVoiceName = "Aoede",
            audioProfilePrompt = "Warm, sparkling, cheerful young animated female heroine dubbed in sweet Cairo Egyptian Arabic.",
            directorsNotesPrompt = "Speak in bright, expressive, melodic Cairo Egyptian Arabic with warmth, wonder, and friendly animated charm.",
            samplePhraseCairoAr = "صَبَاحُ الْخَيْرِ يَا أَصْحَابِي! النَّهَارْدَه عِنْدَنَا حِكَايَة جِدِيدَة وَمُفَاجَأَة حِلْوَة فِي شَوَارِعِ الْقَاهِرَة!",
            defaultPitch = 1.14f,
            defaultSpeed = 1.02f,
            accentColor = Color(0xFFFF4D79),
            secondaryColor = Color(0xFFFFBE0B),
            avatarStyle = VoiceAvatarStyle.PRINCESS
        ),
        VoiceCharacter(
            id = "hakawati_cairo",
            nameAr = "الراوي الحكواتي",
            roleAr = "حكايات القاهرة • صوت رخيم دافئ",
            badgeAr = "إلقاء",
            category = VoiceCategory.STORYTELLER,
            geminiVoiceName = "Fenrir",
            audioProfilePrompt = "Rich, warm, resonant Egyptian storyteller (Hakawati) voice from historic Cairo. Theatrical, soothing, captivating narration.",
            directorsNotesPrompt = "Speak in warm, captivating, clear Cairo Egyptian Arabic with natural storytelling rhythm, gentle pauses, and rich vocal presence.",
            samplePhraseCairoAr = "كَانْ يَا مَا كَانْ، فِي قَلْبِ الْقَاهِرَةِ الْمَحْرُوسَة، حِكَايَة عَجِيبَة هَتِسْمَعُوهَا لِأَوَّلِ مَرَّة النَّهَارْدَه!",
            defaultPitch = 0.95f,
            defaultSpeed = 0.97f,
            accentColor = Color(0xFF3A86FF),
            secondaryColor = Color(0xFFFFB703),
            avatarStyle = VoiceAvatarStyle.STORYTELLER
        )
    )

    fun registerCustomVoice(voice: VoiceCharacter) {
        customRegisteredVoices.removeAll { it.id == voice.id }
        customRegisteredVoices.add(voice)
    }

    fun getAllVoices(clonedEntities: List<ClonedVoiceEntity>): List<VoiceCharacter> {
        val cloned = clonedEntities.map { it.toVoiceCharacter() }
        return cloned + builtInVoices + customRegisteredVoices
    }

    fun ClonedVoiceEntity.toVoiceCharacter(): VoiceCharacter = VoiceCharacter(
        id = "cloned_$id",
        nameAr = nameAr,
        roleAr = "صوت مستنسخ • $toneDescriptionAr",
        badgeAr = "مستنسخ",
        category = VoiceCategory.CLONED,
        geminiVoiceName = baseGeminiVoice,
        audioProfilePrompt = audioProfilePrompt,
        directorsNotesPrompt = directorsNotesPrompt,
        samplePhraseCairoAr = "أَهْلًا بِيكُمْ! دَه صَوْتِي الْمُسْتَنْسَخْ بِيِتْكَلِّمْ بِاللَّهْجَةِ الْمِصْرِيَّة الْقَاهِرِيَّة بِكُلِّ وُضُوحْ!",
        defaultPitch = pitchFactor,
        defaultSpeed = speedFactor,
        accentColor = Color(0xFF00B4D8),
        secondaryColor = Color(0xFFFF4D79),
        avatarStyle = VoiceAvatarStyle.CLONED_MIC,
        isCloned = true,
        toneDescriptionAr = toneDescriptionAr
    )
}
