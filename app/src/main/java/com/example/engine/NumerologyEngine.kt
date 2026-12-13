package com.example.engine

enum class NumerologySystem(val label: String) {
    CHALDEAN("Chaldean (Vedic Standard)"),
    PYTHAGOREAN("Pythagorean Modern");

    companion object {
        fun fromRaw(raw: String?): NumerologySystem =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CHALDEAN
    }
}

data class PlaneStatus(
    val name: String,
    val digits: List<Int>,
    val completionPercent: Int,
    val insight: String
)

data class NumerologyReport(
    val systemUsed: String,
    val birthNumber: Int,
    val destinyNumber: Int,
    val nameNumber: Int,
    val nameCompoundTotal: Int,
    val kuaNumber: Int,
    val loShuCounts: Map<Int, Int>, // 1..9 -> count
    val missingNumbers: List<Int>,
    val repeatedNumbers: Map<Int, Int>,
    val planes: List<PlaneStatus>,
    val birthNumberAnalysis: String,
    val destinyNumberAnalysis: String,
    val nameHarmonyNote: String,
    val personalNumberSummary: String
)

object NumerologyEngine {

    private val chaldeanMap = mapOf(
        'A' to 1, 'I' to 1, 'J' to 1, 'Q' to 1, 'Y' to 1,
        'B' to 2, 'K' to 2, 'R' to 2,
        'C' to 3, 'G' to 3, 'L' to 3, 'S' to 3,
        'D' to 4, 'M' to 4, 'T' to 4,
        'E' to 5, 'H' to 5, 'N' to 5, 'X' to 5,
        'U' to 6, 'V' to 6, 'W' to 6,
        'O' to 7, 'Z' to 7,
        'F' to 8, 'P' to 8
    )

    private val pythagoreanMap = mapOf(
        'A' to 1, 'J' to 1, 'S' to 1,
        'B' to 2, 'K' to 2, 'T' to 2,
        'C' to 3, 'L' to 3, 'U' to 3,
        'D' to 4, 'M' to 4, 'V' to 4,
        'E' to 5, 'N' to 5, 'W' to 5,
        'F' to 6, 'O' to 6, 'X' to 6,
        'G' to 7, 'P' to 7, 'Y' to 7,
        'H' to 8, 'Q' to 8, 'Z' to 8,
        'I' to 9, 'R' to 9
    )

    fun calculate(
        fullName: String,
        birthDate: String,
        system: NumerologySystem = NumerologySystem.CHALDEAN
    ): NumerologyReport {
        val (year, month, day) = CityDatabase.parseDateParts(birthDate)
        val birthNumber = reduceToSingleDigit(day)
        val allDobDigits = "%04d%02d%02d".format(year, month, day).mapNotNull { it.digitToIntOrNull() }
        val destinyNumber = reduceToSingleDigit(allDobDigits.sum())

        val table = if (system == NumerologySystem.CHALDEAN) chaldeanMap else pythagoreanMap
        val cleanLetters = fullName.uppercase().filter { it in table.keys }
        val compound = cleanLetters.sumOf { table[it] ?: 0 }.coerceAtLeast(1)
        val nameNumber = reduceToSingleDigit(compound)

        // Populate Lo Shu Grid from DOB digits + Birth (if 2-digit day) + Destiny number
        val counts = (1..9).associateWith { 0 }.toMutableMap()
        allDobDigits.filter { it in 1..9 }.forEach { d ->
            counts[d] = (counts[d] ?: 0) + 1
        }
        if (day > 9 && day != 10 && day != 20 && day != 30) {
            counts[birthNumber] = (counts[birthNumber] ?: 0) + 1
        }
        counts[destinyNumber] = (counts[destinyNumber] ?: 0) + 1

        val missing = (1..9).filter { (counts[it] ?: 0) == 0 }
        val repeated = counts.filter { it.value >= 2 }

        val yearSum = reduceToSingleDigit(year.toString().sumOf { it.digitToInt() })
        val kua = reduceToSingleDigit((11 - yearSum).coerceAtLeast(1))

        val planes = listOf(
            evaluatePlane("Mental Plane (Intellect & Vision)", listOf(4, 9, 2), counts),
            evaluatePlane("Emotional Plane (Harmony & Intuition)", listOf(3, 5, 7), counts),
            evaluatePlane("Practical Plane (Execution & Wealth)", listOf(8, 1, 6), counts),
            evaluatePlane("Willpower Plane (Persistence)", listOf(9, 5, 1), counts),
            evaluatePlane("Action Plane (Momentum)", listOf(2, 7, 6), counts),
            evaluatePlane("Golden Rajyog (Prosperity Axis)", listOf(4, 5, 6), counts)
        )

        val nameHarmony = evaluateNameHarmony(birthNumber, destinyNumber, nameNumber, compound)
        val personalSummary = buildPersonalSummary(birthNumber, destinyNumber, nameNumber, missing, repeated)

        return NumerologyReport(
            systemUsed = system.label,
            birthNumber = birthNumber,
            destinyNumber = destinyNumber,
            nameNumber = nameNumber,
            nameCompoundTotal = compound,
            kuaNumber = kua,
            loShuCounts = counts,
            missingNumbers = missing,
            repeatedNumbers = repeated,
            planes = planes,
            birthNumberAnalysis = numberProfile(birthNumber),
            destinyNumberAnalysis = destinyProfile(destinyNumber),
            nameHarmonyNote = nameHarmony,
            personalNumberSummary = personalSummary
        )
    }

    private fun evaluatePlane(name: String, digits: List<Int>, counts: Map<Int, Int>): PlaneStatus {
        val present = digits.count { (counts[it] ?: 0) > 0 }
        val pct = (present * 100) / digits.size
        val insight = when (present) {
            3 -> "Complete plane — strong natural flow and consistent momentum in this axis."
            2 -> "Active partial plane — responds rapidly to small directional and routine corrections."
            1 -> "Emerging plane — benefits from intentional habits and supportive Vastu placement."
            else -> "Dormant axis — strengthen through targeted remedies and complementary partnerships."
        }
        return PlaneStatus(name, digits, pct, insight)
    }

    fun reduceToSingleDigit(value: Int): Int {
        var n = value.coerceAtLeast(1)
        while (n > 9) {
            n = n.toString().sumOf { it.digitToInt() }
        }
        return n
    }

    fun planetForNumber(num: Int): String = when (num) {
        1 -> "Sun (Surya)"
        2 -> "Moon (Chandra)"
        3 -> "Jupiter (Guru)"
        4 -> "Rahu"
        5 -> "Mercury (Budha)"
        6 -> "Venus (Shukra)"
        7 -> "Ketu"
        8 -> "Saturn (Shani)"
        else -> "Mars (Mangal)"
    }

    private fun numberProfile(num: Int): String = when (num) {
        1 -> "Ruled by Sun — pioneering leadership, decisive initiative, clarity of command and independent authority."
        2 -> "Ruled by Moon — diplomatic sensitivity, intuitive relationship building, calm persuasion and creative flow."
        3 -> "Ruled by Jupiter — structured wisdom, advisory brilliance, expansion through knowledge and ethical leadership."
        4 -> "Ruled by Rahu — systematic innovation, unconventional problem solving, discipline and strong technical acumen."
        5 -> "Ruled by Mercury — commercial agility, persuasive communication, networking speed and adaptability."
        6 -> "Ruled by Venus — aesthetic refinement, client hospitality, luxury value creation and material magnetism."
        7 -> "Ruled by Ketu — analytical depth, research mastery, strategic introspection and spiritual precision."
        8 -> "Ruled by Saturn — enduring institutional building, financial governance, karma-driven resilience and scale."
        else -> "Ruled by Mars — courageous execution, high energy, humanitarian vision and decisive turnaround capability."
    }

    private fun destinyProfile(num: Int): String = when (num) {
        1 -> "Life Path 1 guides you toward executive ownership, brand leadership and setting original standards."
        2 -> "Life Path 2 rewards strategic alliances, mediation, client trust and serene workspace alignment."
        3 -> "Life Path 3 unfolds prosperity through consulting, education, finance, or institutional stewardship."
        4 -> "Life Path 4 builds durable legacy through systems, engineering, real estate and operational precision."
        5 -> "Life Path 5 accelerates through commerce, trading, digital reach, travel and multi-channel ventures."
        6 -> "Life Path 6 attracts abundance via design, wellness, hospitality, retail and harmonious brand identity."
        7 -> "Life Path 7 masters niche expertise, analytics, advisory services and disciplined inner focus."
        8 -> "Life Path 8 unlocks long-term wealth through manufacturing, management, law, or scalable enterprise."
        else -> "Life Path 9 achieves impact via leadership initiatives, bold expansion and community-scale ventures."
    }

    private fun evaluateNameHarmony(birth: Int, destiny: Int, name: Int, compound: Int): String {
        val harmoniousWithBirth = name == birth || name == destiny || name in listOf(1, 3, 5, 6)
        return if (harmoniousWithBirth) {
            "Your Name Vibration ($name from compound $compound) resonates constructively with Birth $birth and Destiny $destiny, supporting recognition and smooth client recall."
        } else {
            "Your Name Vibration ($name from compound $compound) creates subtle friction with Birth $birth / Destiny $destiny. Small spelling or signature refinements and directional Vastu alignment can amplify clarity."
        }
    }

    private fun buildPersonalSummary(
        birth: Int,
        destiny: Int,
        name: Int,
        missing: List<Int>,
        repeated: Map<Int, Int>
    ): String {
        val missingText = if (missing.isEmpty()) "none" else missing.joinToString(", ")
        val repeatedText = if (repeated.isEmpty()) "balanced single occurrences" else repeated.entries.joinToString(", ") { "${it.key} (×${it.value})" }
        return "Birth $birth (${planetForNumber(birth)}) combines with Destiny $destiny (${planetForNumber(destiny)}) and Name $name. Repeated frequencies: $repeatedText. Missing Lo Shu digits: $missingText — each missing digit maps to a simple, non-structural Vastu correction."
    }
}
