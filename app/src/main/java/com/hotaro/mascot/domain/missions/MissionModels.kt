package com.hotaro.mascot.domain.missions

/**
 * The 7 supported cognitive/reflex alarm dismissal missions.
 * Legacy QR_CODE and CAMERA modes are intentionally excluded.
 */
enum class MissionType(
    val storageKey: String,
    val displayTitleTr: String,
    val shortTitleTr: String,
    val subtitleTr: String
) {
    MATH(
        storageKey = "MATH",
        displayTitleTr = "Matematik",
        shortTitleTr = "Matematik",
        subtitleTr = "İşlemleri çöz ve zihnini uyandır"
    ),
    TYPING(
        storageKey = "TYPING",
        displayTitleTr = "Yazı & Kod",
        shortTitleTr = "Yazı",
        subtitleTr = "Cümle veya dikkat kodunu hatasız yaz"
    ),
    PATTERN(
        storageKey = "PATTERN",
        displayTitleTr = "Sıralı Dokunuş",
        shortTitleTr = "Sıralama",
        subtitleTr = "Sayıları kurala göre sırayla seç"
    ),
    MEMORY(
        storageKey = "MEMORY",
        displayTitleTr = "Hafıza Matrisi",
        shortTitleTr = "Hafıza",
        subtitleTr = "Parlayan kutuları aklında tut ve bul"
    ),
    STROOP(
        storageKey = "STROOP",
        displayTitleTr = "Renk Çelişkisi",
        shortTitleTr = "Renk Testi",
        subtitleTr = "Kelime anlamı ile yazı rengini ayırt et"
    ),
    SHAKE(
        storageKey = "SHAKE",
        displayTitleTr = "Enerji & Refleks",
        shortTitleTr = "Refleks",
        subtitleTr = "Hızlı dokun veya salla, enerjiyi doldur"
    ),
    COMBO(
        storageKey = "COMBO",
        displayTitleTr = "Karışık Zincir",
        shortTitleTr = "Karışık",
        subtitleTr = "5 farklı görevi peş peşe tamamla"
    );

    companion object {
        /**
         * Maps stored or legacy mission keys safely onto one of the 7 valid MissionType values.
         */
        fun fromStorageKey(raw: String?): MissionType {
            val normalized = raw?.trim()?.uppercase() ?: return MATH
            if (normalized.isEmpty()) return MATH
            return when (normalized) {
                "MATH", "QR_CODE", "QR", "QR CODE", "CAMERA", "AI_CAMERA", "NONE" -> MATH
                "TYPING" -> TYPING
                "PATTERN" -> PATTERN
                "MEMORY", "PUZZLE" -> MEMORY
                "STROOP" -> STROOP
                "SHAKE", "REFLEX" -> SHAKE
                "COMBO" -> COMBO
                else -> MATH
            }
        }
    }
}

/**
 * Difficulty level shared across all 7 mission engines.
 */
enum class MissionDifficulty(
    val storageKey: String,
    val displayTr: String
) {
    EASY("EASY", "Kolay"),
    MEDIUM("MEDIUM", "Orta"),
    HARD("HARD", "Zor");

    companion object {
        fun fromStorageKey(raw: String?): MissionDifficulty {
            return when (raw?.trim()?.uppercase()) {
                "MEDIUM", "ORTA" -> MEDIUM
                "HARD", "ZOR" -> HARD
                else -> EASY
            }
        }
    }
}
