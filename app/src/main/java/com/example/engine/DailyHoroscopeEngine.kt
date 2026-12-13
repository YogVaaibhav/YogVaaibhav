package com.example.engine

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.sin

data class DailyHoroscopePillar(
    val title: String,
    val scorePercent: Int,
    val guidance: String
)

data class DailyHoroscopeReading(
    val rashi: RashiInfo,
    val dateLabel: String,
    val dayOffset: Int, // -1 Yesterday, 0 Today, +1 Tomorrow
    val weekdayName: String,
    val weekdayLord: String,
    val tithiName: String,
    val pakshaName: String,
    val transitMoonRashi: RashiInfo,
    val transitNakshatra: String,
    val transitHouseFromNatal: Int, // 1..12
    val transitPhaseLabel: String,
    val overallScorePercent: Int,
    val headline: String,
    val overview: String,
    val careerPillar: DailyHoroscopePillar,
    val financePillar: DailyHoroscopePillar,
    val healthPillar: DailyHoroscopePillar,
    val harmonyPillar: DailyHoroscopePillar,
    val luckyColorName: String,
    val luckyColorHex: Long,
    val luckyNumber: Int,
    val luckyDirection: String,
    val auspiciousWindow: String,
    val smallCorrectionTip: String,
    val recommendedMantra: String
)

/**
 * Deterministic Vedic Daily Horoscope (Dainik Rashifal) engine driven by real-time
 * sidereal Sun/Moon longitude (Lahiri Ayanamsa), Tithi, Nakshatra, and classical
 * Chandra Gochar (Moon transit house 1..12 from Janma Rashi).
 */
object DailyHoroscopeEngine {

    private val tithiNames = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima"
    )

    private val nakshatraNames = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val colorPalette = listOf(
        "Saffron Gold" to 0xFFD98A1F,
        "Lotus Ivory" to 0xFFE6DCC8,
        "Vastu Emerald" to 0xFF2D7A5E,
        "Royal Indigo" to 0xFF392B68,
        "Sacred Coral" to 0xFFC95A3A,
        "Turmeric Ochre" to 0xFFC7922B,
        "Sky Turquoise" to 0xFF2E7D8A,
        "Warm Sandalwood" to 0xFFB8864D,
        "Ruby Crimson" to 0xFFA6343F
    )

    private val directions = listOf(
        "North-East (Ishanya)",
        "East (Purva)",
        "North (Uttara)",
        "South-East (Agneya)",
        "North-West (Vayavya)",
        "West (Paschima)",
        "South-West (Nairutya)",
        "Center (Brahmasthan)"
    )

    fun generateForRashi(
        rashi: RashiInfo,
        dayOffset: Int = 0
    ): DailyHoroscopeReading {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat

        val dateLabel = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH).format(cal.time)
        val (weekdayName, weekdayLord) = when (dayOfWeek) {
            Calendar.SUNDAY -> "Sunday" to "Sun (Surya)"
            Calendar.MONDAY -> "Monday" to "Moon (Chandra)"
            Calendar.TUESDAY -> "Tuesday" to "Mars (Mangal)"
            Calendar.WEDNESDAY -> "Wednesday" to "Mercury (Budha)"
            Calendar.THURSDAY -> "Thursday" to "Jupiter (Guru)"
            Calendar.FRIDAY -> "Friday" to "Venus (Shukra)"
            else -> "Saturday" to "Saturn (Shani)"
        }

        // Compute Julian Day at noon IST (06:30 UTC)
        val jd = julianDay(year, month, day, 6.5)
        val t = (jd - 2451545.0) / 36525.0
        val ayanamsa = 23.8547 + 1.39697 * t

        // Tropical longitudes -> Sidereal longitudes (Lahiri)
        val sunMean = normalizeDeg(280.46646 + 36000.76983 * t)
        val sunAnom = Math.toRadians(normalizeDeg(357.52911 + 35999.05029 * t))
        val sunTrop = normalizeDeg(sunMean + 1.9146 * sin(sunAnom) + 0.02 * sin(2 * sunAnom))
        val sunSid = normalizeDeg(sunTrop - ayanamsa)

        val moonMean = normalizeDeg(218.31645 + 481267.88123 * t)
        val moonAnom = Math.toRadians(normalizeDeg(134.9634 + 477198.8675 * t))
        val moonElong = Math.toRadians(normalizeDeg(297.8502 + 445267.1114 * t))
        val moonTrop = normalizeDeg(
            moonMean + 6.2888 * sin(moonAnom) + 1.274 * sin(2 * moonElong - moonAnom) + 0.6583 * sin(2 * moonElong)
        )
        val moonSid = normalizeDeg(moonTrop - ayanamsa)

        // Panchang elements
        val elongation = normalizeDeg(moonSid - sunSid)
        val tithiIndex = floor(elongation / 12.0).toInt().coerceIn(0, 29)
        val isShukla = tithiIndex < 15
        val pakshaName = if (isShukla) "Shukla Paksha" else "Krishna Paksha"
        val tithiName = if (tithiIndex == 29) "Amavasya" else tithiNames[tithiIndex % 15]

        val transitMoonRashi = VedicAstrologyEngine.rashis[floor(moonSid / 30.0).toInt() % 12]
        val transitNakshatra = nakshatraNames[floor(moonSid / (360.0 / 27.0)).toInt() % 27]

        // Classical Chandra Gochar house (1..12) from Natal Rashi
        val transitHouse = ((transitMoonRashi.index - rashi.index + 12) % 12) + 1
        val seed = year * 372 + month * 31 + day + rashi.index * 17 + transitHouse * 7

        val (phaseLabel, baseScore, headline, overview) = transitInterpretation(
            rashi = rashi,
            transitHouse = transitHouse,
            transitMoonRashi = transitMoonRashi,
            weekdayLord = weekdayLord
        )

        val careerScore = (baseScore + ((seed % 11) - 4)).coerceIn(58, 96)
        val financeScore = (baseScore + (((seed / 3) % 13) - 6)).coerceIn(55, 95)
        val healthScore = (baseScore + (((seed / 5) % 11) - 5)).coerceIn(60, 96)
        val harmonyScore = (baseScore + (((seed / 7) % 11) - 4)).coerceIn(60, 96)
        val overallScore = ((careerScore + financeScore + healthScore + harmonyScore) / 4).coerceIn(58, 95)

        val (luckyColorName, luckyColorHex) = colorPalette[(rashi.index + dayOfWeek + transitHouse) % colorPalette.size]
        val luckyNumber = ((rashi.index + day + month) % 9) + 1
        val luckyDirection = directions[(rashi.index + transitHouse) % directions.size]
        val auspiciousWindow = when ((dayOfWeek + rashi.index) % 4) {
            0 -> "08:30 AM – 10:15 AM IST"
            1 -> "11:45 AM – 12:35 PM IST (Abhijit)"
            2 -> "02:15 PM – 04:00 PM IST"
            else -> "06:10 PM – 07:45 PM IST"
        }

        val careerText = buildCareerAdvice(rashi, transitHouse, weekdayLord)
        val financeText = buildFinanceAdvice(rashi, transitHouse)
        val healthText = buildHealthAdvice(rashi, transitHouse)
        val harmonyText = buildHarmonyAdvice(rashi, transitHouse)
        val microRemedy = buildSmallCorrectionTip(rashi, luckyDirection, transitHouse)
        val mantra = mantraForLord(rashi.lord)

        return DailyHoroscopeReading(
            rashi = rashi,
            dateLabel = dateLabel,
            dayOffset = dayOffset,
            weekdayName = weekdayName,
            weekdayLord = weekdayLord,
            tithiName = tithiName,
            pakshaName = pakshaName,
            transitMoonRashi = transitMoonRashi,
            transitNakshatra = transitNakshatra,
            transitHouseFromNatal = transitHouse,
            transitPhaseLabel = phaseLabel,
            overallScorePercent = overallScore,
            headline = headline,
            overview = overview,
            careerPillar = DailyHoroscopePillar("Career & Business", careerScore, careerText),
            financePillar = DailyHoroscopePillar("Wealth & Finance", financeScore, financeText),
            healthPillar = DailyHoroscopePillar("Health & Vitality", healthScore, healthText),
            harmonyPillar = DailyHoroscopePillar("Family & Harmony", harmonyScore, harmonyText),
            luckyColorName = luckyColorName,
            luckyColorHex = luckyColorHex,
            luckyNumber = luckyNumber,
            luckyDirection = luckyDirection,
            auspiciousWindow = auspiciousWindow,
            smallCorrectionTip = microRemedy,
            recommendedMantra = mantra
        )
    }

    private data class TransitQuad(
        val phaseLabel: String,
        val baseScore: Int,
        val headline: String,
        val overview: String
    )

    private fun transitInterpretation(
        rashi: RashiInfo,
        transitHouse: Int,
        transitMoonRashi: RashiInfo,
        weekdayLord: String
    ): TransitQuad = when (transitHouse) {
        1 -> TransitQuad(
            "Auspicious · 1st House Janma Chandra",
            86,
            "Renewed Clarity & Personal Magnetism",
            "Moon transiting your own ${rashi.sanskritName} Rashi under ${weekdayLord} sharpens intuition and personal presence. Prioritize high-impact decisions and present your ideas with calm authority."
        )
        2 -> TransitQuad(
            "Balanced · 2nd House Dhana Gochar",
            76,
            "Steady Resource Stewardship & Measured Speech",
            "Moon illuminates your wealth and communication house in ${transitMoonRashi.sanskritName}. Keep financial discussions crisp, review cashflow documents carefully, and choose warm diplomatic words."
        )
        3 -> TransitQuad(
            "Auspicious · 3rd House Parakrama Gochar",
            89,
            "Bold Initiative & Productive Outreach",
            "A classic momentum transit from ${rashi.sanskritName}. Follow up with clients, pitch business collaborations, and finish pending outreach—your effort multiplies quickly today."
        )
        4 -> TransitQuad(
            "Mindful · 4th House Sukha Gochar",
            69,
            "Protect Emotional Calm & Domestic Harmony",
            "Moon crossing your 4th Bhava asks you to slow down and declutter your desk or home corner before rushing into major commitments. Quiet preparation outperforms impulsive action."
        )
        5 -> TransitQuad(
            "Supportive · 5th House Buddhi Gochar",
            81,
            "Creative Strategy & Smart Problem Solving",
            "Fresh intellectual insight flows naturally for ${rashi.sanskritName}. Excellent day for branding concepts, learning, mentoring, and structured long-term planning."
        )
        6 -> TransitQuad(
            "Auspicious · 6th House Vijay Gochar",
            88,
            "Breakthrough Over Obstacles & Competition",
            "Chandra in the 6th house favors decisive execution, clearing backlogs, resolving bottlenecks, and winning negotiations through disciplined facts."
        )
        7 -> TransitQuad(
            "Auspicious · 7th House Sahayog Gochar",
            87,
            "Strong Partnerships & Client Alignment",
            "Moon energizes your partnership axis from ${transitMoonRashi.sanskritName}. Ideal window for meetings, client onboarding, agreements, and strengthening personal bonds."
        )
        8 -> TransitQuad(
            "Mindful · 8th House Chandrashtama",
            64,
            "Pause, Observe & Avoid Risky Shortcuts",
            "Today's 8th-house Moon transit favors behind-the-scenes research, auditing, and inner stillness rather than hasty deals. Double-check details and keep your schedule uncluttered."
        )
        9 -> TransitQuad(
            "Supportive · 9th House Bhagya Gochar",
            83,
            "Guided Wisdom & Expanding Horizons",
            "Favorable alignment with elders, mentors, and higher learning. Seeking expert counsel or mapping your next quarterly expansion brings clarity and peace of mind."
        )
        10 -> TransitQuad(
            "Auspicious · 10th House Karma Gochar",
            91,
            "Peak Professional Visibility & Recognition",
            "One of the strongest work transits for ${rashi.sanskritName}. Lead important conversations, publish results, and take ownership of visible milestones."
        )
        11 -> TransitQuad(
            "Highly Auspicious · 11th House Labha Gochar",
            93,
            "Gains, Fulfillment & Network Support",
            "Moon in your 11th house of gains opens doors through peers, referrals, and timely opportunities. Follow through on open invoices, proposals, and strategic introductions."
        )
        else -> TransitQuad(
            "Reflective · 12th House Vyaya Gochar",
            67,
            "Rest, Reset & Intentional Spending",
            "Moon transiting your 12th Bhava encourages quiet recharge, mindful budgeting, and closing loose ends before launching new initiatives tomorrow."
        )
    }

    private fun buildCareerAdvice(rashi: RashiInfo, house: Int, weekdayLord: String): String = when (house) {
        1, 3, 6, 10, 11 -> "Strong execution window for ${rashi.sanskritName} (${rashi.element} element). Focus on your top two priorities during the auspicious time window and leverage ${weekdayLord} discipline."
        5, 7, 9 -> "Collaborative brainstorming, client calls, and advisory sessions flow smoothly. Document commitments clearly so momentum carries through the week."
        else -> "Stick to routine operations, system audits, and preparation rather than rushed career pivots. Calm consistency safeguards your reputation."
    }

    private fun buildFinanceAdvice(rashi: RashiInfo, house: Int): String = when (house) {
        2, 11 -> "Favorable flow for receivables, disciplined savings, and structured business invoicing. Review recurring subscriptions to trim quiet leaks."
        6, 7, 10 -> "Practical value-based spending brings solid return. Negotiate supplier terms calmly and avoid unverified speculative tips."
        else -> "Postpone impulsive high-ticket purchases today. Keep working capital liquid and verify all billing figures twice before approving transfers."
    }

    private fun buildHealthAdvice(rashi: RashiInfo, house: Int): String = when (house) {
        1, 3, 6, 9, 10, 11 -> "Vitality responds well to warm hydration, morning sunlight, and 15 minutes of rhythmic pranayama to balance your ${rashi.element} constitution."
        else -> "Guard against mental fatigue and screen strain. Step away for a brief afternoon stretch, favor light freshly cooked meals, and wind down 30 minutes earlier tonight."
    }

    private fun buildHarmonyAdvice(rashi: RashiInfo, house: Int): String = when (house) {
        1, 5, 7, 11 -> "Warmth and mutual understanding come naturally. A brief gratitude message or unhurried family meal deepens trust and domestic peace."
        else -> "Listen patiently before reacting to minor misunderstandings. Soft tone and clear boundaries keep home and workplace energy harmonious."
    }

    private fun buildSmallCorrectionTip(rashi: RashiInfo, direction: String, house: Int): String = when (house % 3) {
        0 -> "Face $direction for 5 minutes while planning today's top 3 goals, and clear any loose paper clutter from your work desk."
        1 -> "Place a clean glass of fresh water in the $direction corner of your desk or room during morning hours and keep the entrance well-lit."
        else -> "Wear or carry a subtle accent of your lucky color, pause for 11 deep breaths before major calls, and keep the $direction zone neat and airy."
    }

    private fun mantraForLord(lord: String): String = when (lord) {
        "Sun" -> "Om Suryaya Namah (11 times at sunrise)"
        "Moon" -> "Om Som Somaya Namah (11 calm breaths)"
        "Mars" -> "Om Kraam Kreem Kraum Sah Bhaumaya Namah"
        "Mercury" -> "Om Bum Budhaya Namah"
        "Jupiter" -> "Om Brim Brihaspataye Namah"
        "Venus" -> "Om Shum Shukraya Namah"
        else -> "Om Sham Shanicharaya Namah"
    }

    private fun julianDay(year: Int, month: Int, day: Int, utcHours: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + (utcHours / 24.0) + b - 1524.5
    }

    private fun normalizeDeg(angle: Double): Double {
        var x = angle % 360.0
        if (x < 0) x += 360.0
        return x
    }
}
