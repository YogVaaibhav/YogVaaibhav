package com.example.engine

data class ElementBalance(
    val elementName: String,
    val sanskritName: String,
    val direction: String,
    val scorePercent: Int,
    val status: String
)

data class ProblemSolutionItem(
    val area: String,
    val observedPattern: String,
    val practicalCorrection: String,
    val recommendedProductCode: String
)

data class DnaVastuReport(
    val archetypeTitle: String,
    val personalNumberPattern: String,
    val favorableDirection: String,
    val cautionDirection: String,
    val favorableColors: List<String>,
    val elements: List<ElementBalance>,
    val strengths: List<String>,
    val challenges: List<String>,
    val personalGuidance: String,
    val correctiveActions: List<String>,
    val problemSolutions: List<ProblemSolutionItem>
)

data class CareerGuidanceReport(
    val primaryPath: String, // JOB, BUSINESS, SELF_EMPLOYMENT
    val primaryPathLabel: String,
    val jobSuitabilityPercent: Int,
    val businessSuitabilityPercent: Int,
    val selfEmploymentPercent: Int,
    val professionalStrengths: List<String>,
    val suggestedBusinessSectors: List<String>,
    val practicalGuidance: String
)

data class ProductRecommendation(
    val productCode: String,
    val priorityLabel: String,
    val personalizedReason: String
)

data class FullYogVaaibhavReport(
    val fullName: String,
    val birthDate: String,
    val birthTime: String,
    val birthCity: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val utcOffsetFormatted: String,
    val vedic: VedicAstrologyReport,
    val numerology: NumerologyReport,
    val dnaVastu: DnaVastuReport,
    val career: CareerGuidanceReport,
    val recommendedProducts: List<ProductRecommendation>
)

object DnaVastuAndCareerEngine {

    fun generateFullReport(
        fullName: String,
        birthDate: String,
        birthTime: String,
        birthCity: String,
        latitude: Double,
        longitude: Double,
        timezoneId: String,
        utcOffsetMinutes: Int,
        ayanamsaSystem: AyanamsaSystem = AyanamsaSystem.LAHIRI,
        numerologySystem: NumerologySystem = NumerologySystem.CHALDEAN,
        dnaVastuStrictMode: Boolean = true
    ): FullYogVaaibhavReport {
        val vedic = VedicAstrologyEngine.calculate(
            birthDate = birthDate,
            birthTime = birthTime,
            latitude = latitude,
            longitude = longitude,
            utcOffsetMinutes = utcOffsetMinutes,
            ayanamsaSystem = ayanamsaSystem
        )
        val numerology = NumerologyEngine.calculate(
            fullName = fullName,
            birthDate = birthDate,
            system = numerologySystem
        )
        val dnaVastu = buildDnaVastu(vedic, numerology, dnaVastuStrictMode)
        val career = buildCareerGuidance(vedic, numerology)
        val recommendations = buildProductRecommendations(vedic, numerology, dnaVastu)

        return FullYogVaaibhavReport(
            fullName = fullName.ifBlank { "Valued Seeker" },
            birthDate = birthDate,
            birthTime = birthTime,
            birthCity = birthCity,
            latitude = latitude,
            longitude = longitude,
            timezoneId = timezoneId,
            utcOffsetFormatted = CityDatabase.formatUtcOffset(utcOffsetMinutes),
            vedic = vedic,
            numerology = numerology,
            dnaVastu = dnaVastu,
            career = career,
            recommendedProducts = recommendations
        )
    }

    private fun buildDnaVastu(
        vedic: VedicAstrologyReport,
        num: NumerologyReport,
        strictMode: Boolean
    ): DnaVastuReport {
        val counts = num.loShuCounts
        val waterScore = computeElementScore(listOf(1, 2), counts, vedic.moonRashi.element == "Water")
        val woodAirScore = computeElementScore(listOf(3, 4), counts, vedic.lagnaRashi.element == "Air")
        val fireScore = computeElementScore(listOf(9), counts, vedic.lagnaRashi.element == "Fire")
        val earthScore = computeElementScore(listOf(2, 5, 8), counts, vedic.lagnaRashi.element == "Earth")
        val spaceMetalScore = computeElementScore(listOf(6, 7), counts, strictMode && num.destinyNumber in listOf(6, 7))

        val elements = listOf(
            ElementBalance("Water", "Jal Tattva", "North / North-East", waterScore, statusLabel(waterScore)),
            ElementBalance("Air & Growth", "Vayu Tattva", "East / South-East", woodAirScore, statusLabel(woodAirScore)),
            ElementBalance("Fire & Cashflow", "Agni Tattva", "South-East / South", fireScore, statusLabel(fireScore)),
            ElementBalance("Earth & Stability", "Prithvi Tattva", "South-West / Center", earthScore, statusLabel(earthScore)),
            ElementBalance("Space & Support", "Akash Tattva", "West / North-West", spaceMetalScore, statusLabel(spaceMetalScore))
        )

        val archetype = when (num.birthNumber) {
            1, 9 -> "Solar-Agni Executive Signature"
            2, 7 -> "Lunar-Intuitive Harmonizer Signature"
            3, 6 -> "Guru-Shukra Prosperity Architect"
            4, 8 -> "Prithvi-Karma Structural Builder"
            else -> "Budha-Vayu Commercial Catalyst"
        }

        val favorableDirection = when (num.birthNumber) {
            1, 3 -> "East & North-East"
            2, 6 -> "North-West & North"
            4, 8 -> "West & South-West"
            5 -> "North & East"
            7 -> "North-East & West"
            else -> "South-East & East"
        }

        val cautionDirection = when (num.birthNumber) {
            1, 9 -> "Cluttered South-West or dim North-West corners"
            2, 7 -> "Excessive fire/red elements in North-East"
            3, 5 -> "Blocked East entrance or heavy storage in Center (Brahmasthan)"
            else -> "Water leakage in South-East or unlit main threshold"
        }

        val colors = when (num.birthNumber) {
            1 -> listOf("Warm Gold", "Saffron Ivory", "Cream")
            2 -> listOf("Pearl White", "Silver Mist", "Soft Sea Green")
            3 -> listOf("Turmeric Gold", "Warm Amber", "Sandalwood")
            4 -> listOf("Slate Blue", "Muted Beige", "Teal")
            5 -> listOf("Emerald Green", "Mint Ivory", "Warm Sand")
            6 -> listOf("Royal White", "Champagne Gold", "Rose Quartz")
            7 -> listOf("Indigo Mist", "Ivory", "Soft Ochre")
            8 -> listOf("Deep Navy", "Charcoal Gold", "Earthy Taupe")
            else -> listOf("Terracotta", "Coral Gold", "Warm Cream")
        }

        val pattern = "DNA Vastu Number Axis ${num.birthNumber}-${num.destinyNumber}-${num.nameNumber} " +
            "(${vedic.lagnaRashi.sanskritName} Lagna · ${vedic.moonRashi.sanskritName} Rashi). " +
            "Missing frequencies [${num.missingNumbers.joinToString(", ").ifEmpty { "None" }}] define your highest-leverage spatial corrections."

        val strengths = listOf(
            "Natural resonance with ${favorableDirection} orientation for daily decisions and meetings.",
            "Strong ${elements.maxByOrNull { it.scorePercent }?.elementName ?: "Earth"} elemental anchor supporting consistency.",
            "${vedic.currentMahadasha.planet} Mahadasha currently amplifies ${vedic.currentMahadasha.theme.lowercase()}."
        )

        val weakElement = elements.minByOrNull { it.scorePercent } ?: elements.first()
        val challenges = buildList {
            add("Under-supported ${weakElement.elementName} (${weakElement.direction}) can cause hesitation or energy leakage when workspace zones are misaligned.")
            if (num.missingNumbers.contains(5)) {
                add("Missing center digit 5 highlights the importance of keeping the home/office center (Brahmasthan) uncluttered for balanced execution.")
            }
            if (num.missingNumbers.contains(6)) {
                add("Missing digit 6 suggests strengthening North-West networking and brand presentation for smoother wealth inflow.")
            }
            if (num.missingNumbers.contains(9)) {
                add("Missing digit 9 calls for activating South-East Agni zone to keep cashflow velocity steady.")
            }
            if (size < 2) {
                add("Maintain steady morning mindfulness to prevent over-extension across competing commitments.")
            }
        }

        val correctiveActions = buildList {
            add("Face ${favorableDirection.substringBefore(" &")} during important financial calls, planning sessions, and client negotiations.")
            add("Keep the North-East and center (Brahmasthan) light, fragrant, and free from heavy metal clutter.")
            if (fireScore < 65) add("Activate South-East (Agni corner) with AgniOn 1X to stabilize cashflow liquidity and payment recoveries.")
            if (waterScore < 65) add("Place SomOn in the North-West / North zone to calm mental overthinking and strengthen intuition.")
            add("Keep Vaastu Mini Ganesha at your main work desk or North-East sanctum to harmonize entrances and remove operational friction.")
            add("Practice 5 minutes of rhythmic morning mantra reflection using JapOn before checking messages.")
        }

        val problemSolutions = listOf(
            ProblemSolutionItem(
                area = "Cashflow & Business Momentum",
                observedPattern = if (fireScore < 65 || num.missingNumbers.contains(9)) {
                    "Agni / South-East zone shows low activation (${fireScore}%), occasionally creating delayed realizations."
                } else {
                    "Healthy Agni base (${fireScore}%) ready to scale with structured South-East energization."
                },
                practicalCorrection = "Position AgniOn 1X cleanly in the South-East desk/office quadrant and keep invoices organized in warm gold folders.",
                recommendedProductCode = "AGNION_1X"
            ),
            ProblemSolutionItem(
                area = "Mental Clarity & Decision Calm",
                observedPattern = "Moon in ${vedic.moonRashi.sanskritName} (${vedic.moonNakshatra}) benefits from calm lunar grounding during high-stakes weeks.",
                practicalCorrection = "Place SomOn in the North-West zone and schedule morning intention setting with JapOn.",
                recommendedProductCode = "SOMON"
            ),
            ProblemSolutionItem(
                area = "Opportunities, Travel & Brand Aura",
                observedPattern = "Destiny ${num.destinyNumber} combined with Name ${num.nameNumber} responds strongly to auspicious personal prosperity symbols.",
                practicalCorrection = "Carry FaMa Passport Gold in your daily portfolio or workspace drawer to reinforce North-West support and opportunities.",
                recommendedProductCode = "FAMA_PASSPORT_GOLD"
            ),
            ProblemSolutionItem(
                area = "Workspace Entrance & Obstacle Clearance",
                observedPattern = "Lagna ${vedic.lagnaRashi.sanskritName} thrives when entryways are welcoming, well-lit, and anchored with sacred geometry.",
                practicalCorrection = "Install Vaastu Mini Ganesha facing North/East at the desk or home-office entrance to invite steady auspicious beginnings.",
                recommendedProductCode = "VAASTU_MINI_GANESHA"
            )
        )

        val personalGuidance = "YogVaaibhav's DNA Vastu philosophy focuses on 'Small Corrections, Big Transformation' — " +
            "aligning your personal number blueprint (${num.birthNumber}/${num.destinyNumber}) with directional harmony without structural demolition. " +
            "Prioritizing ${weakElement.direction} balance and consistent morning discipline unlocks measurable clarity."

        return DnaVastuReport(
            archetypeTitle = archetype,
            personalNumberPattern = pattern,
            favorableDirection = favorableDirection,
            cautionDirection = cautionDirection,
            favorableColors = colors,
            elements = elements,
            strengths = strengths,
            challenges = challenges,
            personalGuidance = personalGuidance,
            correctiveActions = correctiveActions,
            problemSolutions = problemSolutions
        )
    }

    private fun buildCareerGuidance(
        vedic: VedicAstrologyReport,
        num: NumerologyReport
    ): CareerGuidanceReport {
        var jobScore = 58
        var bizScore = 58
        var selfScore = 58

        when (num.birthNumber) {
            1, 5, 6, 8 -> bizScore += 22
            2, 4 -> jobScore += 18
            3, 7, 9 -> selfScore += 20
        }
        when (num.destinyNumber) {
            1, 5, 8 -> bizScore += 14
            3, 6, 9 -> selfScore += 14
            2, 4, 7 -> jobScore += 12
        }
        val house10Count = vedic.houseToPlanets[10]?.size ?: 0
        val house7Count = vedic.houseToPlanets[7]?.size ?: 0
        val house6Count = vedic.houseToPlanets[6]?.size ?: 0
        val house11Count = vedic.houseToPlanets[11]?.size ?: 0

        bizScore += (house7Count * 6) + (house11Count * 5)
        jobScore += (house6Count * 7) + (house10Count * 4)
        selfScore += (house10Count * 6) + if ((num.loShuCounts[5] ?: 0) > 0) 8 else 2

        val jobPct = jobScore.coerceIn(48, 94)
        val bizPct = bizScore.coerceIn(48, 96)
        val selfPct = selfScore.coerceIn(50, 95)

        val (primaryCode, primaryLabel) = when {
            bizPct >= jobPct && bizPct >= selfPct -> "BUSINESS" to "Business & Scalable Enterprise"
            selfPct >= jobPct && selfPct >= bizPct -> "SELF_EMPLOYMENT" to "Independent Practice & Advisory"
            else -> "JOB" to "Executive Leadership & Structured Career"
        }

        val sectors = when (num.birthNumber) {
            1, 9 -> listOf("Executive Consulting", "Infrastructure & Energy", "Manufacturing", "Brand Leadership")
            2, 6 -> listOf("Hospitality & Wellness", "Design & Luxury Retail", "Media & Branding", "Client Advisory")
            3, 7 -> listOf("Finance & Wealth Advisory", "EdTech & Training", "Analytics & Research", "Legal / Compliance")
            4, 8 -> listOf("Technology & Engineering", "Real Estate & Architecture", "Logistics & Operations", "Industrial Supply")
            else -> listOf("E-Commerce & Trading", "Digital Marketing", "Import-Export", "Financial Brokerage")
        }

        val strengths = listOf(
            "10th House in ${vedic.houses[9].rashi.sanskritName} (${vedic.houses[9].rashi.lord}) gives dependable authority and work ethic.",
            "Birth ${num.birthNumber} & Destiny ${num.destinyNumber} synergy enhances strategic decision speed.",
            "Current ${vedic.currentMahadasha.planet} cycle supports ${vedic.currentMahadasha.theme.lowercase()}."
        )

        val guidance = when (primaryCode) {
            "BUSINESS" -> "Your chart and number matrix strongly favor Business ownership ($bizPct%). Pair scalable systems with a harmonious brand logo and aligned North/South-East workspace zones before expanding headcount."
            "SELF_EMPLOYMENT" -> "Independent practice or specialist consultancy ($selfPct%) gives you maximum leverage. Build a signature personal brand, clear retainer packages, and focused North-East planning routines."
            else -> "Structured executive roles ($jobPct%) provide strong upward trajectory and wealth accumulation. Aim for P&L leadership tracks while building parallel long-term investments."
        }

        return CareerGuidanceReport(
            primaryPath = primaryCode,
            primaryPathLabel = primaryLabel,
            jobSuitabilityPercent = jobPct,
            businessSuitabilityPercent = bizPct,
            selfEmploymentPercent = selfPct,
            professionalStrengths = strengths,
            suggestedBusinessSectors = sectors,
            practicalGuidance = guidance
        )
    }

    private fun buildProductRecommendations(
        vedic: VedicAstrologyReport,
        num: NumerologyReport,
        vastu: DnaVastuReport
    ): List<ProductRecommendation> {
        val list = mutableListOf<ProductRecommendation>()
        val fireScore = vastu.elements.firstOrNull { it.elementName.startsWith("Fire") }?.scorePercent ?: 60
        val waterScore = vastu.elements.firstOrNull { it.elementName.startsWith("Water") }?.scorePercent ?: 60

        list.add(
            ProductRecommendation(
                productCode = "VAASTU_MINI_GANESHA",
                priorityLabel = "Primary Space Anchor",
                personalizedReason = "Recommended for ${vedic.lagnaRashi.sanskritName} Lagna to harmonize your workspace entrance and clear subtle operational hurdles."
            )
        )
        list.add(
            ProductRecommendation(
                productCode = "AGNION_1X",
                priorityLabel = if (fireScore < 65) "High Priority · Agni Balance" else "Cashflow Accelerator",
                personalizedReason = "Strengthens South-East Agni Tattva (${fireScore}%) to support steady cashflow, execution pace, and commercial growth."
            )
        )
        list.add(
            ProductRecommendation(
                productCode = "SOMON",
                priorityLabel = if (waterScore < 65) "High Priority · Lunar Calm" else "Intuition & Harmony",
                personalizedReason = "Balances ${vedic.moonRashi.sanskritName} Moon (${vedic.moonNakshatra}) for composed decision-making and peaceful home/office energy."
            )
        )
        list.add(
            ProductRecommendation(
                productCode = "FAMA_PASSPORT_GOLD",
                priorityLabel = "Prosperity & Support",
                personalizedReason = "Aligned with Destiny ${num.destinyNumber} & Name ${num.nameNumber} to reinforce personal magnetism, goodwill, and business opportunity flow."
            )
        )
        list.add(
            ProductRecommendation(
                productCode = "JAPON",
                priorityLabel = "Daily Mindful Discipline",
                personalizedReason = "Essential daily companion for 5-minute morning mantra focus during ${vedic.currentMahadasha.planet} Mahadasha."
            )
        )
        return list
    }

    private fun computeElementScore(
        digits: List<Int>,
        counts: Map<Int, Int>,
        zodiacBoost: Boolean
    ): Int {
        val hits = digits.sumOf { (counts[it] ?: 0).coerceAtMost(2) }
        val base = 42 + (hits * 18) + if (zodiacBoost) 12 else 0
        return base.coerceIn(38, 96)
    }

    private fun statusLabel(score: Int): String = when {
        score >= 78 -> "Strong"
        score >= 58 -> "Moderate"
        else -> "Needs Correction"
    }
}
