package com.mohit.shivarpan.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class City(val id: String, val name: String, val lat: Double, val lng: Double)

object Cities {
    val all = listOf(
        City("delhi", "दिल्ली", 28.6139, 77.2090),
        City("mumbai", "मुंबई", 19.0760, 72.8777),
        City("pune", "पुणे", 18.5204, 73.8567),
        City("nagpur", "नागपुर", 21.1458, 79.0882),
        City("ujjain", "उज्जैन", 23.1765, 75.7885),
        City("bhopal", "भोपाल", 23.2599, 77.4126),
        City("varanasi", "वाराणसी", 25.3176, 82.9739),
        City("lucknow", "लखनऊ", 26.8467, 80.9462),
        City("patna", "पटना", 25.5941, 85.1376),
        City("kolkata", "कोलकाता", 22.5726, 88.3639),
        City("jaipur", "जयपुर", 26.9124, 75.7873),
        City("ahmedabad", "अहमदाबाद", 23.0225, 72.5714),
        City("hyderabad", "हैदराबाद", 17.3850, 78.4867),
        City("bengaluru", "बेंगलुरु", 12.9716, 77.5946),
        City("chennai", "चेन्नई", 13.0827, 80.2707)
    )

    fun byId(id: String): City = all.firstOrNull { it.id == id } ?: all.first()
}

data class DayTimes(
    val sunrise: LocalTime?,
    val sunset: LocalTime?,
    val rahuStart: LocalTime?,
    val rahuEnd: LocalTime?
)

/**
 * सूर्योदय, सूर्यास्त और राहु काल गणित से निकाले जाते हैं (किसी API की ज़रूरत नहीं)।
 * ये अनुमानित समय हैं; सटीक पंचांग चाहिए तो Admin Panel से dailyInfo में राहु काल लिख सकते हैं।
 */
object Panchang {
    private val IST: ZoneId = ZoneId.of("Asia/Kolkata")
    private val fmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)

    fun fmt(t: LocalTime?): String = t?.format(fmt) ?: "—"

    fun times(date: LocalDate, city: City): DayTimes {
        val offset = IST.rules.getOffset(date.atTime(12, 0)).totalSeconds / 3600.0
        val rise = calc(date, city.lat, city.lng, offset, true)
        val set = calc(date, city.lat, city.lng, offset, false)
        if (rise == null || set == null) return DayTimes(null, null, null, null)

        val segment = (set - rise) / 8.0
        val index = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 6
            DayOfWeek.WEDNESDAY -> 4
            DayOfWeek.THURSDAY -> 5
            DayOfWeek.FRIDAY -> 3
            DayOfWeek.SATURDAY -> 2
            DayOfWeek.SUNDAY -> 7
        }
        val rahuStart = rise + index * segment
        return DayTimes(toTime(rise), toTime(set), toTime(rahuStart), toTime(rahuStart + segment))
    }

    private fun toTime(hours: Double): LocalTime {
        val secs = (hours * 3600.0).toLong().coerceIn(0L, 86399L)
        return LocalTime.ofSecondOfDay(secs)
    }

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun mod(v: Double, m: Double): Double = ((v % m) + m) % m

    /** NOAA/Almanac-आधारित सूर्योदय-सूर्यास्त एल्गोरिद्म; स्थानीय समय घंटों में लौटाता है। */
    private fun calc(date: LocalDate, lat: Double, lng: Double, offset: Double, sunrise: Boolean): Double? {
        val n = date.dayOfYear
        val lngHour = lng / 15.0
        val t = n + ((if (sunrise) 6.0 else 18.0) - lngHour) / 24.0
        val m = 0.9856 * t - 3.289
        val l = mod(m + 1.916 * sin(rad(m)) + 0.020 * sin(2 * rad(m)) + 282.634, 360.0)
        var ra = mod(deg(atan(0.91764 * tan(rad(l)))), 360.0)
        ra += floor(l / 90.0) * 90.0 - floor(ra / 90.0) * 90.0
        ra /= 15.0
        val sinDec = 0.39782 * sin(rad(l))
        val cosDec = cos(asin(sinDec))
        val cosH = (cos(rad(90.833)) - sinDec * sin(rad(lat))) / (cosDec * cos(rad(lat)))
        if (cosH > 1.0 || cosH < -1.0) return null
        val h = (if (sunrise) 360.0 - deg(acos(cosH)) else deg(acos(cosH))) / 15.0
        val localMean = h + ra - 0.06571 * t - 6.622
        val ut = mod(localMean - lngHour, 24.0)
        return mod(ut + offset, 24.0)
    }
}

object HindiDate {
    private val days = listOf("सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार", "रविवार")
    private val months = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )
    val weekdayShort = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")

    fun full(d: LocalDate) = "${days[d.dayOfWeek.value - 1]}, ${d.dayOfMonth} ${months[d.monthValue - 1]} ${d.year}"
    fun month(ym: YearMonth) = "${months[ym.monthValue - 1]} ${ym.year}"
    fun short(d: LocalDate) = "${d.dayOfMonth} ${months[d.monthValue - 1]}"
}

fun todayKey(): String = LocalDate.now().toString()
