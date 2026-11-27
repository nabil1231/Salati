package com.salati.app.service

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import com.salati.app.model.CalculationMethodOption
import com.salati.app.model.PrayerTimeItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.radians
import kotlin.math.sin
import kotlin.math.sqrt

object PrayerCalculator {

    val CALCULATION_METHODS = listOf(
        CalculationMethodOption("HABOUS", "Maroc (Ministère des Habous)", "Fajr 19° / Isha 17°"),
        CalculationMethodOption("MWL", "Ligue Islamique Mondiale (MWL)", "Fajr 18° / Isha 17°"),
        CalculationMethodOption("UOIF", "France (UOIF - 12°)", "Fajr 12° / Isha 12°"),
        CalculationMethodOption("UMM_AL_QURA", "Umm Al-Qura (La Mecque)", "Fajr 18.5° / Isha 90 min"),
        CalculationMethodOption("EGYPTIAN", "Autorité Générale Égyptienne", "Fajr 19.5° / Isha 17.5°"),
        CalculationMethodOption("ISNA", "Amérique du Nord (ISNA)", "Fajr 15° / Isha 15°")
    )

    private fun getParameters(methodId: String): CalculationParameters {
        return when (methodId) {
            "HABOUS" -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.apply {
                fajrAngle = 19.0
                ishaAngle = 17.0
            }
            "UOIF" -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.apply {
                fajrAngle = 12.0
                ishaAngle = 12.0
            }
            "UMM_AL_QURA" -> CalculationMethod.UMM_AL_QURA.parameters
            "EGYPTIAN" -> CalculationMethod.EGYPTIAN.parameters
            "ISNA" -> CalculationMethod.NORTH_AMERICA.parameters
            else -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        }
    }

    fun calculateDailyPrayers(
        latitude: Double,
        longitude: Double,
        methodId: String,
        now: Date = Date()
    ): List<PrayerTimeItem> {
        val coordinates = Coordinates(latitude, longitude)
        val params = getParameters(methodId)
        val todayComponents = DateComponents.from(now)
        val prayerTimes = PrayerTimes(coordinates, todayComponents, params)

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val nextPrayer = prayerTimes.nextPrayer()

        val rawList = listOf(
            Triple("FAJR", "Fajr" to "الفجر", prayerTimes.fajr),
            Triple("SUNRISE", "Chourouq" to "الشروق", prayerTimes.sunrise),
            Triple("DHUHR", "Dhuhr" to "الظهر", prayerTimes.dhuhr),
            Triple("ASR", "Asr" to "العصر", prayerTimes.asr),
            Triple("MAGHRIB", "Maghrib" to "المغرب", prayerTimes.maghrib),
            Triple("ISHA", "Isha" to "العشاء", prayerTimes.isha)
        )

        val nextKey = when (nextPrayer) {
            Prayer.FAJR -> "FAJR"
            Prayer.SUNRISE -> "SUNRISE"
            Prayer.DHUHR -> "DHUHR"
            Prayer.ASR -> "ASR"
            Prayer.MAGHRIB -> "MAGHRIB"
            Prayer.ISHA -> "ISHA"
            else -> "TOMORROW_FAJR"
        }

        if (nextKey == "TOMORROW_FAJR") {
            val cal = Calendar.getInstance().apply {
                time = now
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowTimes = PrayerTimes(coordinates, DateComponents.from(cal.time), params)
            return rawList.mapIndexed { idx, item ->
                if (idx == 0) {
                    PrayerTimeItem(
                        key = item.first,
                        nameFr = item.second.first,
                        nameAr = item.second.second,
                        timeFormatted = timeFormat.format(tomorrowTimes.fajr),
                        timestampMillis = tomorrowTimes.fajr.time,
                        isNext = true,
                        isPrayer = true
                    )
                } else {
                    PrayerTimeItem(
                        key = item.first,
                        nameFr = item.second.first,
                        nameAr = item.second.second,
                        timeFormatted = timeFormat.format(item.third),
                        timestampMillis = item.third.time,
                        isNext = false,
                        isPrayer = item.first != "SUNRISE"
                    )
                }
            }
        }

        return rawList.map { item ->
            PrayerTimeItem(
                key = item.first,
                nameFr = item.second.first,
                nameAr = item.second.second,
                timeFormatted = timeFormat.format(item.third),
                timestampMillis = item.third.time,
                isNext = item.first == nextKey,
                isPrayer = item.first != "SUNRISE"
            )
        }
    }

    fun getQiblaDirection(latitude: Double, longitude: Double): Double {
        return Qibla(Coordinates(latitude, longitude)).direction
    }

    fun getDistanceToMeccaKm(latitude: Double, longitude: Double): Int {
        val meccaLat = 21.4225
        val meccaLon = 39.8262
        val earthRadiusKm = 6371.0

        val dLat = Math.toRadians(meccaLat - latitude)
        val dLon = Math.toRadians(meccaLon - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(meccaLat)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusKm * c).toInt()
    }
}
