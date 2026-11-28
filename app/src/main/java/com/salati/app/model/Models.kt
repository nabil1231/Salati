package com.salati.app.model

data class CityOption(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethodId: String
)

data class CalculationMethodOption(
    val id: String,
    val nameFr: String,
    val description: String
)

data class PrayerTimeItem(
    val key: String,
    val nameFr: String,
    val nameAr: String,
    val timeFormatted: String,
    val timestampMillis: Long,
    val isNext: Boolean,
    val isPrayer: Boolean = true
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val nameFr: String,
    val meaningFr: String,
    val ayahCount: Int,
    val revelationType: String
)

data class AyahItem(
    val numberInSurah: Int,
    val textAr: String,
    val textFr: String,
    val tafsirAr: String = "",
    val tafsirFr: String = ""
)

data class HadithItem(
    val id: Int,
    val titleFr: String,
    val category: String,
    val textAr: String,
    val textFr: String,
    val source: String
)

data class DhikrItem(
    val id: Int,
    val category: String,
    val textAr: String,
    val transliteration: String,
    val textFr: String,
    val targetCount: Int
)

data class ProphetStoryItem(
    val id: Int,
    val nameFr: String,
    val nameAr: String,
    val titleFr: String,
    val isUluAlAzm: Boolean,
    val quranReference: String,
    val summaryFr: String,
    val summaryAr: String,
    val lessonsFr: String,
    val videoArchiveItemId: String,
    val videoTrackIndex: Int,
    val audioArchiveItemId: String,
    val audioTrackIndex: Int
)

data class QuranStoryItem(
    val id: Int,
    val titleFr: String,
    val titleAr: String,
    val subtitleFr: String,
    val surahName: String,
    val quranReference: String,
    val summaryFr: String,
    val summaryAr: String,
    val lessonsFr: String,
    val videoArchiveItemId: String,
    val videoTrackIndex: Int,
    val audioArchiveItemId: String,
    val audioTrackIndex: Int
)
