package com.timelux.hadhramaut.model

enum class ClockStyle(val titleAr: String, val titleEn: String, val descAr: String) {
    MODERN_DIGITAL("رقمية حديثة", "Modern Digital", "خطوط عصرية حادة مع تباين فاخر"),
    WALL_DIGITAL("جدارية رقمية كبيرة", "Large Wall Digital", "أرقام عملاقة واضحة عن بُعد"),
    CLASSIC_ANALOG("تناظرية بالعقارب", "Analog Clock", "عقارب انسيابية وميناء دقيق"),
    LUXURY_CLASSIC("كلاسيكية فاخرة", "Luxury Classic", "أرقام رومانية وإطار ذهبي ملكي"),
    LED_LCD("شاشة LED و LCD", "LED / LCD Matrix", "إضاءة رقمية كلاسيكية عالية الوضوح"),
    FLIP_CLOCK("ساعة Flip المتقلبة", "Flip Clock", "بطاقات أرقام متقلبة ثلاثية الأبعاد"),
    MATRIX_DIGITAL("ماتريكس الرقمية", "Matrix Digital", "أرقام نقطية بإضاءة متوهجة"),
    MINIMAL("بسيطة Minimal", "Minimalist", "نقاء بصري فائق وهدوء تام"),
    THREE_D("ثلاثية الأبعاد 3D", "3D Perspective", "عمق وظلال هندسية مجسمة"),
    GLASSMORPHISM("زجاجية شفافة", "Glassmorphism", "تأثير الزجاج المصنفر الشفاف"),
    FUTURISTIC("مستقبلية", "Futuristic HUD", "حلقات مدارية وتقنية متقدمة"),
    ANIMATED_AMBIENT("خلفية متحركة", "Animated Ambient", "تدرجات شفقية نابضة بالحياة"),
    DESK_PRO("ساعة مكتب احترافية", "Pro Desk Clock", "معلومات متكاملة للمكتب والدراسة")
}

enum class BackgroundTheme(val titleAr: String, val titleEn: String) {
    HADHRAMAUT_DAWN("فجر حضرموت", "Hadhramaut Dawn"),
    MIDNIGHT_OBSIDIAN("أوبسيديان ليلي", "Midnight Obsidian"),
    ROYAL_CHAMPAGNE("شمبانيا فاتح", "Royal Champagne"),
    AURORA_ANIMATED("شفق متحرك", "Animated Aurora"),
    CALM_SAND("رمال تريم الهادئة", "Calm Tarim Sand")
}

enum class ChimeTone(val titleAr: String, val titleEn: String) {
    NONE("بدون نغمة", "None"),
    CRYSTAL_BELL("جرس كريستال ناعم", "Soft Crystal Bell"),
    ROYAL_CHIME("رنين ملكي هادئ", "Royal Soft Chime"),
    ZEN_PULSE("نبضة هادئة", "Zen Pulse")
}

enum class VoiceGender(val titleAr: String, val titleEn: String) {
    FEMALE("صوت نسائي طبيعي", "Natural Female"),
    MALE("صوت رجالي طبيعي", "Natural Male")
}

data class ClockPreset(
    val id: String,
    val name: String,
    val style: ClockStyle,
    val isDark: Boolean,
    val accentHex: Long,
    val digitScale: Float
)

data class WorldCity(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val zoneId: String
)

data class AlarmItem(
    val id: String,
    val hour: Int,
    val minute: Int,
    val label: String,
    val enabled: Boolean,
    val repeatDays: Set<Int> = emptySet() // 1=Mon..7=Sun
)
