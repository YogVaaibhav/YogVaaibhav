package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

object CatalogDefaults {

    val defaultProducts: List<CatalogProduct> = listOf(
        CatalogProduct(
            id = "japon",
            code = "JAPON",
            name = "JapOn",
            priceInr = 45L,
            description = "Compact Vedic mindfulness & mantra rhythm companion designed to anchor daily spiritual consistency and mental calm.",
            intendedPurpose = "Supports daily mantra discipline, stress release, and steady planetary harmony during active Mahadasha transitions.",
            usageInstructions = "Hold gently during 5–10 minutes of morning or evening mantra reflection while facing East or North-East.",
            recommendationCategory = "Daily Mindfulness & Spiritual Discipline",
            active = true
        ),
        CatalogProduct(
            id = "vaastu_mini_ganesha",
            code = "VAASTU_MINI_GANESHA",
            name = "Vaastu Mini Ganesha",
            priceInr = 5400L,
            description = "Precision-crafted antique brass & gold-finish Vaastu Ganesha sculpture proportioned for office desks, entrances, and home sanctums.",
            intendedPurpose = "Harmonizes entryways, clears operational bottlenecks, and invites auspicious clarity for new business and career milestones.",
            usageInstructions = "Place cleanly on a raised surface in the North-East or on the upper-left quadrant of your work desk facing North or East.",
            recommendationCategory = "Entrance & Obstacle Clearance",
            active = true
        ),
        CatalogProduct(
            id = "somon",
            code = "SOMON",
            name = "SomOn",
            priceInr = 3600L,
            description = "Signature lunar-element Vastu harmonizer crafted with geometric rings and crystal prism to balance water and lunar zones.",
            intendedPurpose = "Calms restless thought loops, balances Moon & North-West energy, and strengthens intuitive clarity in leadership decisions.",
            usageInstructions = "Position in the North-West or North sector of your bedroom or study away from clutter; wipe gently with a dry cloth weekly.",
            recommendationCategory = "Lunar Calm & Intuition Balance",
            active = true
        ),
        CatalogProduct(
            id = "fama_passport_gold",
            code = "FAMA_PASSPORT_GOLD",
            name = "FaMa Passport Gold",
            priceInr = 1800L,
            description = "Brushed 24K gold-plated sacred geometric prosperity yantra card encased in a royal velvet presentation sleeve.",
            intendedPurpose = "Reinforces personal prosperity vibration, client goodwill, international travel alignment, and North-West support networks.",
            usageInstructions = "Carry inside your business portfolio, travel folder, or place inside the cash/documents drawer facing North.",
            recommendationCategory = "Prosperity, Travel & Goodwill",
            active = true
        ),
        CatalogProduct(
            id = "agnion_1x",
            code = "AGNION_1X",
            name = "AgniOn 1X",
            priceInr = 3600L,
            description = "Architectural copper-and-brass fire-element pyramid energizer calibrated for South-East (Agni) zone activation without demolition.",
            intendedPurpose = "Activates South-East cashflow velocity, payment recoveries, execution vigor, and missing Fire/Number 9 frequencies.",
            usageInstructions = "Place firmly in the South-East corner of your office, shop, or study desk; keep surrounding area dry and clutter-free.",
            recommendationCategory = "Agni Corner & Cashflow Momentum",
            active = true
        )
    )

    val defaultServices: List<CatalogService> = listOf(
        CatalogService(
            id = "dna_vastu_person",
            code = "DNA_VASTU_PERSON",
            title = "DNA Vastu of Person",
            priceInr = 7500L,
            durationMinutes = 60L,
            description = "Deep 1-on-1 personal DNA Vastu blueprint mapping your birth chart, Lo Shu frequencies, favorable directions, colors, and non-structural space corrections.",
            deliverables = "60-min senior consultant video/in-person session · Custom Personal Direction & Zone Map · 90-day Small Corrections Action Plan (PDF)",
            active = true
        ),
        CatalogService(
            id = "scientific_logo_business",
            code = "SCIENTIFIC_LOGO_BUSINESS",
            title = "Scientific Logo For Business Expand",
            priceInr = 11000L,
            durationMinutes = 75L,
            description = "Geometry, elemental color psychology, and Chaldean name-vibration alignment to craft or refine a growth-oriented business logo.",
            deliverables = "Logo Numerology & Geometry Audit · 3 Aligned Concept Directions · Elemental Palette & Brand Usage Guide",
            active = true
        ),
        CatalogService(
            id = "negativity_clearance_workplace",
            code = "NEGATIVITY_CLEARANCE_WORKPLACE",
            title = "Negativity Clearance from Workplace",
            priceInr = 9500L,
            durationMinutes = 90L,
            description = "Structured workplace energy audit diagnosing stagnant zones, seating conflicts, entrance drains, and practical non-demolition remedies.",
            deliverables = "Floorplan Directional Diagnosis · Team & Leadership Seating Matrix · Complete Non-Structural Clearance Protocol",
            active = true
        ),
        CatalogService(
            id = "business_growth_vaastu",
            code = "BUSINESS_GROWTH_VAASTU",
            title = "Business Growth Vaastu",
            priceInr = 15000L,
            durationMinutes = 90L,
            description = "Comprehensive commercial Vaastu consultation for offices, factories, clinics, and retail studios targeting cashflow, client conversion, and scalability.",
            deliverables = "Full Commercial Zone Mapping (16 Directions) · Cashbox, Agni & North Opportunity Activation · Follow-up Review Call",
            active = true
        )
    )

    @DrawableRes
    fun productDrawableFor(code: String): Int = when (code.uppercase()) {
        "JAPON" -> R.drawable.img_prod_japon_1797099309137
        "VAASTU_MINI_GANESHA" -> R.drawable.img_prod_ganesha_1797099310531
        "SOMON" -> R.drawable.img_prod_somon_1797099311484
        "FAMA_PASSPORT_GOLD" -> R.drawable.img_prod_fama_gold_1797099311662
        "AGNION_1X" -> R.drawable.img_prod_agnion_1797099328327
        else -> R.drawable.img_yogvaaibhav_logo
    }

    val availableAppointmentSlots: List<String> = listOf(
        "10:00 AM – 11:00 AM IST",
        "11:30 AM – 12:30 PM IST",
        "02:30 PM – 03:30 PM IST",
        "04:30 PM – 05:30 PM IST",
        "06:30 PM – 07:30 PM IST"
    )
}
