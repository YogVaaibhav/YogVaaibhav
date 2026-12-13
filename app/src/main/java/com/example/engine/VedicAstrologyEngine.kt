package com.example.engine

import kotlin.math.*

enum class AyanamsaSystem(val label: String, val epoch2000OffsetDeg: Double) {
    LAHIRI("Lahiri (Chitrapaksha)", 23.8547),
    KP("Krishnamurti (KP)", 23.7908),
    RAMAN("B.V. Raman", 22.4114);

    companion object {
        fun fromRaw(raw: String?): AyanamsaSystem =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LAHIRI
    }
}

data class RashiInfo(
    val index: Int, // 0..11
    val sanskritName: String,
    val englishName: String,
    val lord: String,
    val element: String
)

data class PlanetPosition(
    val name: String,
    val sanskritName: String,
    val shortCode: String,
    val siderealLongitude: Double,
    val rashi: RashiInfo,
    val degreeInSign: Double,
    val nakshatra: String,
    val nakshatraLord: String,
    val pada: Int,
    val houseNumber: Int, // 1..12 from Lagna
    val dignity: String,
    val isRetrograde: Boolean
)

data class HouseAnalysisItem(
    val houseNumber: Int,
    val bhavaName: String,
    val rashi: RashiInfo,
    val occupants: List<String>,
    val lifeDomain: String,
    val interpretation: String
)

data class DashaPeriod(
    val planet: String,
    val startYear: Int,
    val endYear: Int,
    val durationYears: Double,
    val isCurrent: Boolean,
    val theme: String
)

data class VedicAstrologyReport(
    val julianDay: Double,
    val ayanamsaName: String,
    val ayanamsaDegrees: Double,
    val lagnaRashi: RashiInfo,
    val lagnaDegree: Double,
    val moonRashi: RashiInfo,
    val moonNakshatra: String,
    val moonNakshatraPada: Int,
    val moonNakshatraLord: String,
    val planets: List<PlanetPosition>,
    val houses: List<HouseAnalysisItem>,
    val dashas: List<DashaPeriod>,
    val currentMahadasha: DashaPeriod,
    val houseToPlanets: Map<Int, List<String>>
)

object VedicAstrologyEngine {

    val rashis: List<RashiInfo> = listOf(
        RashiInfo(0, "Mesha", "Aries", "Mars", "Fire"),
        RashiInfo(1, "Vrishabha", "Taurus", "Venus", "Earth"),
        RashiInfo(2, "Mithuna", "Gemini", "Mercury", "Air"),
        RashiInfo(3, "Karka", "Cancer", "Moon", "Water"),
        RashiInfo(4, "Simha", "Leo", "Sun", "Fire"),
        RashiInfo(5, "Kanya", "Virgo", "Mercury", "Earth"),
        RashiInfo(6, "Tula", "Libra", "Venus", "Air"),
        RashiInfo(7, "Vrishchika", "Scorpio", "Mars", "Water"),
        RashiInfo(8, "Dhanu", "Sagittarius", "Jupiter", "Fire"),
        RashiInfo(9, "Makara", "Capricorn", "Saturn", "Earth"),
        RashiInfo(10, "Kumbha", "Aquarius", "Saturn", "Air"),
        RashiInfo(11, "Meena", "Pisces", "Jupiter", "Water")
    )

    private val nakshatras: List<Pair<String, String>> = listOf(
        "Ashwini" to "Ketu", "Bharani" to "Venus", "Krittika" to "Sun",
        "Rohini" to "Moon", "Mrigashira" to "Mars", "Ardra" to "Rahu",
        "Punarvasu" to "Jupiter", "Pushya" to "Saturn", "Ashlesha" to "Mercury",
        "Magha" to "Ketu", "Purva Phalguni" to "Venus", "Uttara Phalguni" to "Sun",
        "Hasta" to "Moon", "Chitra" to "Mars", "Swati" to "Rahu",
        "Vishakha" to "Jupiter", "Anuradha" to "Saturn", "Jyeshtha" to "Mercury",
        "Mula" to "Ketu", "Purva Ashadha" to "Venus", "Uttara Ashadha" to "Sun",
        "Shravana" to "Moon", "Dhanishta" to "Mars", "Shatabhisha" to "Rahu",
        "Purva Bhadrapada" to "Jupiter", "Uttara Bhadrapada" to "Saturn", "Revati" to "Mercury"
    )

    private val dashaSequence: List<Pair<String, Double>> = listOf(
        "Ketu" to 7.0,
        "Venus" to 20.0,
        "Sun" to 6.0,
        "Moon" to 10.0,
        "Mars" to 7.0,
        "Rahu" to 18.0,
        "Jupiter" to 16.0,
        "Saturn" to 19.0,
        "Mercury" to 17.0
    )

    private val houseMetadata: List<Pair<String, String>> = listOf(
        "Tanu Bhava" to "Self, Vitality & Personality",
        "Dhana Bhava" to "Wealth, Family & Speech",
        "Sahaja Bhava" to "Courage, Skills & Communication",
        "Sukha Bhava" to "Home, Comfort & Inner Peace",
        "Putra Bhava" to "Intellect, Creativity & Investments",
        "Ari Bhava" to "Service, Daily Discipline & Competition",
        "Yuvati Bhava" to "Partnerships, Business & Alliances",
        "Randhra Bhava" to "Transformation, Research & Hidden Assets",
        "Dharma Bhava" to "Fortune, Mentorship & Higher Wisdom",
        "Karma Bhava" to "Career, Authority & Public Reputation",
        "Labha Bhava" to "Gains, Networks & Ambitions",
        "Vyaya Bhava" to "Global Reach, Reflection & Spiritual Balance"
    )

    fun calculate(
        birthDate: String,
        birthTime: String,
        latitude: Double,
        longitude: Double,
        utcOffsetMinutes: Int,
        ayanamsaSystem: AyanamsaSystem = AyanamsaSystem.LAHIRI,
        currentYear: Int = 2026
    ): VedicAstrologyReport {
        val (year, month, day) = CityDatabase.parseDateParts(birthDate)
        val (hour, minute) = CityDatabase.parseTimeParts(birthTime)

        val localDecimalHours = hour + minute / 60.0
        val utDecimalHours = localDecimalHours - (utcOffsetMinutes / 60.0)
        val jd = computeJulianDay(year, month, day, utDecimalHours)
        val d = jd - 2451545.0 // days since J2000.0
        val t = d / 36525.0    // Julian centuries since J2000.0

        // Precession rate ~50.29 arcsec/year => 1.39697 deg/century
        val ayanamsa = normalizeDeg(ayanamsaSystem.epoch2000OffsetDeg + 1.396971 * t)

        // Tropical longitudes computed via standard analytical mean-orbital & equation-of-center elements
        val sunTrop = computeSunLongitude(d)
        val moonTrop = computeMoonLongitude(d)
        val mercTrop = computeInnerPlanetLongitude(252.2509 + 4.09233445 * d, 174.7948 + 4.09233445 * d, 0.2056, sunTrop, 0.3871)
        val venusTrop = computeInnerPlanetLongitude(181.9798 + 1.60213034 * d, 50.4161 + 1.60213034 * d, 0.0068, sunTrop, 0.7233)
        val marsTrop = computeOuterPlanetLongitude(355.4330 + 0.52403295 * d, 19.3730 + 0.52402068 * d, 0.0934, sunTrop, 1.5237)
        val jupTrop = computeOuterPlanetLongitude(34.3515 + 0.08309121 * d, 20.0202 + 0.08308529 * d, 0.0484, sunTrop, 5.2026)
        val satTrop = computeOuterPlanetLongitude(50.0774 + 0.03345965 * d, 317.0207 + 0.03344414 * d, 0.0555, sunTrop, 9.5549)
        val rahuTrop = normalizeDeg(125.04452 - 0.05295376 * d)
        val ketuTrop = normalizeDeg(rahuTrop + 180.0)

        // Exact Ascendant (Lagna) from GMST + observer longitude + geographic latitude
        val gmstDeg = normalizeDeg(280.46061837 + 360.98564736629 * d + 0.000387933 * t * t)
        val lstDeg = normalizeDeg(gmstDeg + longitude)
        val obliquityRad = Math.toRadians(23.439291 - 0.0130042 * t)
        val latRad = Math.toRadians(latitude.coerceIn(-65.0, 65.0))
        val lstRad = Math.toRadians(lstDeg)
        val ascY = -cos(lstRad)
        val ascX = sin(lstRad) * cos(obliquityRad) + tan(latRad) * sin(obliquityRad)
        var lagnaTrop = normalizeDeg(Math.toDegrees(atan2(ascY, ascX)))
        if (ascX < 0) lagnaTrop = normalizeDeg(lagnaTrop)
        val lagnaSid = normalizeDeg(lagnaTrop - ayanamsa)
        val lagnaIndex = (lagnaSid / 30.0).toInt().coerceIn(0, 11)
        val lagnaRashi = rashis[lagnaIndex]
        val lagnaDegree = lagnaSid % 30.0

        val rawPlanets = listOf(
            Triple("Sun", "Surya", "Su") to (normalizeDeg(sunTrop - ayanamsa) to false),
            Triple("Moon", "Chandra", "Mo") to (normalizeDeg(moonTrop - ayanamsa) to false),
            Triple("Mars", "Mangal", "Ma") to (normalizeDeg(marsTrop - ayanamsa) to isRetrogradeOuter(sunTrop, marsTrop)),
            Triple("Mercury", "Budha", "Me") to (normalizeDeg(mercTrop - ayanamsa) to false),
            Triple("Jupiter", "Guru", "Ju") to (normalizeDeg(jupTrop - ayanamsa) to isRetrogradeOuter(sunTrop, jupTrop)),
            Triple("Venus", "Shukra", "Ve") to (normalizeDeg(venusTrop - ayanamsa) to false),
            Triple("Saturn", "Shani", "Sa") to (normalizeDeg(satTrop - ayanamsa) to isRetrogradeOuter(sunTrop, satTrop)),
            Triple("Rahu", "Rahu", "Ra") to (normalizeDeg(rahuTrop - ayanamsa) to true),
            Triple("Ketu", "Ketu", "Ke") to (normalizeDeg(ketuTrop - ayanamsa) to true)
        )

        val planetPositions = rawPlanets.map { (meta, lonAndRetro) ->
            val (name, sanskrit, short) = meta
            val (sidLon, retro) = lonAndRetro
            val rashiIdx = (sidLon / 30.0).toInt().coerceIn(0, 11)
            val rashi = rashis[rashiIdx]
            val degInSign = sidLon % 30.0
            val nakFloat = sidLon / (360.0 / 27.0)
            val nakIdx = nakFloat.toInt().coerceIn(0, 26)
            val pada = (((nakFloat - nakIdx) * 4.0).toInt() + 1).coerceIn(1, 4)
            val (nakName, nakLord) = nakshatras[nakIdx]
            val houseNum = ((rashiIdx - lagnaIndex + 12) % 12) + 1
            PlanetPosition(
                name = name,
                sanskritName = sanskrit,
                shortCode = short,
                siderealLongitude = sidLon,
                rashi = rashi,
                degreeInSign = degInSign,
                nakshatra = nakName,
                nakshatraLord = nakLord,
                pada = pada,
                houseNumber = houseNum,
                dignity = evaluateDignity(name, rashiIdx),
                isRetrograde = retro
            )
        }

        val moonPos = planetPositions.first { it.name == "Moon" }
        val houseToPlanets = (1..12).associateWith { h ->
            planetPositions.filter { it.houseNumber == h }.map { it.shortCode }
        }

        val houses = (1..12).map { h ->
            val rashiIdx = (lagnaIndex + h - 1) % 12
            val rashi = rashis[rashiIdx]
            val occupants = planetPositions.filter { it.houseNumber == h }
            val (bhavaName, domain) = houseMetadata[h - 1]
            val interp = buildHouseInterpretation(h, rashi, occupants)
            HouseAnalysisItem(
                houseNumber = h,
                bhavaName = bhavaName,
                rashi = rashi,
                occupants = occupants.map { it.name },
                lifeDomain = domain,
                interpretation = interp
            )
        }

        val dashas = computeVimshottariDasha(
            moonSiderealLon = moonPos.siderealLongitude,
            birthYear = year,
            currentYear = currentYear
        )
        val currentMahadasha = dashas.firstOrNull { it.isCurrent } ?: dashas.first()

        return VedicAstrologyReport(
            julianDay = jd,
            ayanamsaName = ayanamsaSystem.label,
            ayanamsaDegrees = ayanamsa,
            lagnaRashi = lagnaRashi,
            lagnaDegree = lagnaDegree,
            moonRashi = moonPos.rashi,
            moonNakshatra = moonPos.nakshatra,
            moonNakshatraPada = moonPos.pada,
            moonNakshatraLord = moonPos.nakshatraLord,
            planets = planetPositions,
            houses = houses,
            dashas = dashas,
            currentMahadasha = currentMahadasha,
            houseToPlanets = houseToPlanets
        )
    }

    private fun computeJulianDay(year: Int, month: Int, day: Int, utHours: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + (utHours / 24.0) + b - 1524.5
    }

    private fun computeSunLongitude(d: Double): Double {
        val g = Math.toRadians(normalizeDeg(357.5291 + 0.98560028 * d))
        val q = normalizeDeg(280.459 + 0.98564736 * d)
        return normalizeDeg(q + 1.915 * sin(g) + 0.020 * sin(2 * g))
    }

    private fun computeMoonLongitude(d: Double): Double {
        val l = normalizeDeg(218.316 + 13.176396 * d)
        val m = Math.toRadians(normalizeDeg(134.963 + 13.064993 * d))
        val f = Math.toRadians(normalizeDeg(93.272 + 13.229350 * d))
        val ms = Math.toRadians(normalizeDeg(357.529 + 0.985600 * d))
        val dElong = Math.toRadians(normalizeDeg(297.850 + 12.190749 * d))
        return normalizeDeg(
            l + 6.289 * sin(m) +
                1.274 * sin(2 * dElong - m) +
                0.658 * sin(2 * dElong) -
                0.186 * sin(ms) -
                0.114 * sin(2 * f)
        )
    }

    private fun computeInnerPlanetLongitude(
        meanLonDeg: Double,
        meanAnomDeg: Double,
        ecc: Double,
        sunLonDeg: Double,
        au: Double
    ): Double {
        val mRad = Math.toRadians(normalizeDeg(meanAnomDeg))
        val helioLon = Math.toRadians(normalizeDeg(meanLonDeg + Math.toDegrees(2 * ecc * sin(mRad))))
        val earthLon = Math.toRadians(normalizeDeg(sunLonDeg + 180.0))
        val x = au * cos(helioLon) - cos(earthLon)
        val y = au * sin(helioLon) - sin(earthLon)
        return normalizeDeg(Math.toDegrees(atan2(y, x)))
    }

    private fun computeOuterPlanetLongitude(
        meanLonDeg: Double,
        meanAnomDeg: Double,
        ecc: Double,
        sunLonDeg: Double,
        au: Double
    ): Double {
        val mRad = Math.toRadians(normalizeDeg(meanAnomDeg))
        val helioLon = Math.toRadians(normalizeDeg(meanLonDeg + Math.toDegrees(2 * ecc * sin(mRad))))
        val earthLon = Math.toRadians(normalizeDeg(sunLonDeg + 180.0))
        val x = au * cos(helioLon) - cos(earthLon)
        val y = au * sin(helioLon) - sin(earthLon)
        return normalizeDeg(Math.toDegrees(atan2(y, x)))
    }

    private fun isRetrogradeOuter(sunLon: Double, planetLon: Double): Boolean {
        val diff = abs(normalizeDeg(planetLon - sunLon) - 180.0)
        return diff < 45.0
    }

    private fun evaluateDignity(planet: String, rashiIdx: Int): String = when (planet) {
        "Sun" -> when (rashiIdx) {
            0 -> "Exalted"
            4 -> "Own Sign"
            6 -> "Debilitated"
            else -> "Balanced"
        }
        "Moon" -> when (rashiIdx) {
            1 -> "Exalted"
            3 -> "Own Sign"
            7 -> "Debilitated"
            else -> "Balanced"
        }
        "Mars" -> when (rashiIdx) {
            9 -> "Exalted"
            0, 7 -> "Own Sign"
            3 -> "Debilitated"
            else -> "Balanced"
        }
        "Mercury" -> when (rashiIdx) {
            5 -> "Exalted / Own"
            2 -> "Own Sign"
            11 -> "Debilitated"
            else -> "Balanced"
        }
        "Jupiter" -> when (rashiIdx) {
            3 -> "Exalted"
            8, 11 -> "Own Sign"
            9 -> "Debilitated"
            else -> "Balanced"
        }
        "Venus" -> when (rashiIdx) {
            11 -> "Exalted"
            1, 6 -> "Own Sign"
            5 -> "Debilitated"
            else -> "Balanced"
        }
        "Saturn" -> when (rashiIdx) {
            6 -> "Exalted"
            9, 10 -> "Own Sign"
            0 -> "Debilitated"
            else -> "Balanced"
        }
        else -> "Karmic Node"
    }

    private fun buildHouseInterpretation(
        house: Int,
        rashi: RashiInfo,
        occupants: List<PlanetPosition>
    ): String {
        val occupantText = if (occupants.isEmpty()) {
            "Ruled cleanly by ${rashi.lord} in ${rashi.sanskritName} (${rashi.element} energy), expressing steady foundational momentum."
        } else {
            val names = occupants.joinToString(", ") { "${it.name} (${it.dignity})" }
            "Activated by $names in ${rashi.sanskritName}, bringing focused prominence to this area of life."
        }
        return when (house) {
            1 -> "Ascendant ${rashi.sanskritName} shapes outer presence and vitality. $occupantText"
            2 -> "Financial reserves and family harmony follow ${rashi.lord}'s rhythm. $occupantText"
            7 -> "Partnerships and commercial alliances reflect ${rashi.sanskritName} qualities. $occupantText"
            10 -> "Career trajectory and public standing align with ${rashi.lord}. $occupantText"
            11 -> "Income streams and network expansion thrive through ${rashi.element} balance. $occupantText"
            else -> occupantText
        }
    }

    private fun computeVimshottariDasha(
        moonSiderealLon: Double,
        birthYear: Int,
        currentYear: Int
    ): List<DashaPeriod> {
        val nakSpan = 360.0 / 27.0
        val nakFloat = moonSiderealLon / nakSpan
        val nakIdx = nakFloat.toInt().coerceIn(0, 26)
        val fractionElapsed = nakFloat - nakIdx
        val startLord = nakshatras[nakIdx].second
        val startSeqIdx = dashaSequence.indexOfFirst { it.first == startLord }.coerceAtLeast(0)

        var cursorYear = birthYear.toDouble()
        val periods = mutableListOf<DashaPeriod>()
        for (step in 0 until 9) {
            val (planet, fullYears) = dashaSequence[(startSeqIdx + step) % 9]
            val years = if (step == 0) fullYears * (1.0 - fractionElapsed) else fullYears
            val startY = cursorYear.roundToInt()
            cursorYear += years
            val endY = cursorYear.roundToInt().coerceAtLeast(startY + 1)
            val isCurrent = currentYear in startY..endY
            periods.add(
                DashaPeriod(
                    planet = planet,
                    startYear = startY,
                    endYear = endY,
                    durationYears = (years * 10).roundToInt() / 10.0,
                    isCurrent = isCurrent,
                    theme = dashaTheme(planet)
                )
            )
        }
        return periods
    }

    private fun dashaTheme(planet: String): String = when (planet) {
        "Sun" -> "Leadership visibility, institutional authority & clarity of purpose"
        "Moon" -> "Emotional renewal, public goodwill, home harmony & travel"
        "Mars" -> "Decisive execution, property initiatives & competitive drive"
        "Mercury" -> "Commercial expansion, advisory intellect, communication & trade"
        "Jupiter" -> "Wisdom growth, ethical prosperity, mentorship & auspicious expansion"
        "Venus" -> "Brand elegance, luxury ventures, harmonious partnerships & wealth"
        "Saturn" -> "Disciplined foundations, long-term assets & structured mastery"
        "Rahu" -> "Unconventional breakthroughs, global ambition & rapid scaling"
        else -> "Inner refinement, strategic detachment & spiritual focus"
    }

    private fun normalizeDeg(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    fun formatDegree(deg: Double): String {
        val d = deg.toInt()
        val m = ((deg - d) * 60.0).toInt().coerceIn(0, 59)
        return "%02d°%02d'".format(d, m)
    }
}
