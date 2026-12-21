package com.example.data.calc

import com.example.data.model.DailyPanchang
import com.example.data.model.DailyRashifal
import com.example.data.model.Rashi
import kotlin.math.abs

/**
 * Generates Vedic Gochar (Moon-transit) Daily Rashifal based on the actual calculated
 * lunar Rashi for the selected date relative to each user's Janma Rashi.
 */
object RashifalEngine {

    private val LUCKY_COLORS = listOf(
        "Saffron Gold", "Temple Crimson", "Tulsi Green", "Royal Indigo",
        "Sandalwood Cream", "Lotus Rose", "Amber Ochre", "Pearl White",
        "Copper Bronze", "Deep Emerald", "Sky Azure", "Warm Turquoize"
    )

    private val MANTRAS = mapOf(
        Rashi.MESHA to "Om Kraam Kreem Kraum Sah Bhaumaya Namah",
        Rashi.VRISHABHA to "Om Draam Dreem Draum Sah Shukraya Namah",
        Rashi.MITHUNA to "Om Braam Breem Braum Sah Budhaya Namah",
        Rashi.KARKA to "Om Shraam Shreem Shraum Sah Chandraya Namah",
        Rashi.SIMHA to "Om Hraam Hreem Hraum Sah Suryaya Namah",
        Rashi.KANYA to "Om Braam Breem Braum Sah Budhaya Namah",
        Rashi.TULA to "Om Draam Dreem Draum Sah Shukraya Namah",
        Rashi.VRISHCHIKA to "Om Kraam Kreem Kraum Sah Bhaumaya Namah",
        Rashi.DHANU to "Om Graam Greem Graum Sah Gurave Namah",
        Rashi.MAKARA to "Om Praam Preem Praum Sah Shanaye Namah",
        Rashi.KUMBHA to "Om Praam Preem Praum Sah Shanaye Namah",
        Rashi.MEENA to "Om Graam Greem Graum Sah Gurave Namah"
    )

    fun compute(rashi: Rashi, panchang: DailyPanchang): DailyRashifal {
        val userIdx = rashi.ordinal
        val moonIdx = panchang.moonSignIndex
        // Classical Chandra Gochar house from Janma Rashi (1..12)
        val house = ((moonIdx - userIdx + 12) % 12) + 1
        val seed = abs(panchang.date.toEpochDay().toInt() * 31 + userIdx * 17)

        val favorable = house in setOf(1, 3, 6, 7, 10, 11)
        val score = when (house) {
            11 -> 94
            10 -> 91
            3 -> 88
            1 -> 86
            6 -> 84
            7 -> 82
            2 -> 75
            9 -> 78
            5 -> 74
            4 -> 66
            12 -> 61
            else -> 58
        } + (seed % 5 - 2)
        val clampedScore = score.coerceIn(54, 97)

        val moodLabel = when {
            clampedScore >= 88 -> "Highly Auspicious"
            clampedScore >= 78 -> "Favorable Day"
            clampedScore >= 68 -> "Balanced Energy"
            else -> "Mindful & Steady"
        }

        val (overview, career, harmony, wellness) = when (house) {
            1 -> Quad(
                "With the Moon transiting your Janma Rashi (${panchang.moonSign.sanskritName}), mental clarity and inner poise align today. ${panchang.varaSanskrit} favors starting with a calm morning Sankalpa.",
                "Take initiative on tasks that require personal conviction. Direct communication wins steady support from elders or mentors.",
                "Express warmth openly; family conversations bring reassurance and quiet joy before evening.",
                "Prioritize warm, fresh sattvic meals and gentle stretching during Brahma Muhurat."
            )
            2 -> Quad(
                "Moon in the 2nd house highlights resources, speech, and family traditions. Thoughtful words carry extra harmony under ${panchang.tithiName}.",
                "Ideal for reviewing budgets, planning savings, or clarifying terms rather than rushing purchases.",
                "Share a meal or call a relative; honoring small traditions strengthens lasting bonds.",
                "Rest your voice and stay hydrated through the afternoon hours."
            )
            3 -> Quad(
                "A dynamic 3rd-house lunar transit encourages courage, short travel, and decisive follow-through under ${panchang.nakshatraName} nakshatra.",
                "Momentum builds on creative proposals, outreach, and collaborative sprints. Follow your first disciplined instinct.",
                "Siblings or close friends offer timely encouragement; make space for honest listening.",
                "Brisk morning walks or Surya Namaskar recharge vitality nicely."
            )
            4 -> Quad(
                "Moon softens focus toward home, peace of mind, and emotional foundations. Slowing down today yields clearer insight later this week.",
                "Steady completion beats expansion today. Organize your desk and clear pending follow-ups.",
                "Nurture calm at home—lighting an evening diya during Godhuli Muhurat settles the atmosphere.",
                "Avoid heavy late dinners and prioritize restful sleep before midnight."
            )
            5 -> Quad(
                "Moon illuminates intellect, learning, and devotion. Reflection during ${panchang.auspiciousMuhurats.firstOrNull()?.timingWindow ?: "dawn"} sharpens intuition.",
                "Study, mentoring, and strategic writing flow effortlessly. Double-check speculative commitments.",
                "Playfulness and appreciation deepen rapport with children and loved ones.",
                "Short pranayama breaks ease mental tension between busy blocks."
            )
            6 -> Quad(
                "Classic Chandra Bala places the Moon in the 6th house—excellent for overcoming delays, organizing routines, and decisive progress.",
                "Clear lingering obstacles systematically. Detailed planning brings visible appreciation.",
                "Keep patience during small misunderstandings; gentle humility resolves friction immediately.",
                "Great day to renew a consistent sleep, hydration, or walking discipline."
            )
            7 -> Quad(
                "Lunar transit through your 7th house favors partnerships, hospitality, and balanced agreements under ${panchang.yogaName} yoga.",
                "Client discussions and joint ventures progress smoothly when terms remain transparent.",
                "Mutual respect shines today—plan a quiet shared activity with your partner or close friend.",
                "Balance activity with restful hydration and light evening fruit."
            )
            8 -> Quad(
                "Moon crosses the reflective 8th house today. Move deliberately, respect ${panchang.rahuKaal.timingWindow} (Rahu Kaal), and favor inward stillness.",
                "Research, audits, and quiet troubleshooting outperform public launches today.",
                "Pause before reacting; empathy and unhurried dialogue keep trust strong.",
                "Keep meals simple, favor herbal tea, and take unhurried deep breaths."
            )
            9 -> Quad(
                "Dharma and gratitude shape today's 9th-house lunar influence. Guidance from tradition, teachers, or sacred reading lifts perspective.",
                "Big-picture thinking, learning, and long-horizon plans gain steady clarity.",
                "Sharing gratitude with elders invites warm blessings across the household.",
                "Morning sunlight and calm posture elevate mood and endurance."
            )
            10 -> Quad(
                "One of the strongest career transits—Moon in the 10th house amplifies visibility, purposeful action, and respect for disciplined effort.",
                "Step forward on key deliverables during ${panchang.auspiciousMuhurats.getOrNull(1)?.timingWindow ?: "Abhijit Muhurat"}.",
                "Protect evening time for loved ones after a productive daytime push.",
                "Maintain steady hydration and avoid skipping midday nourishment."
            )
            11 -> Quad(
                "Peak auspicious Chandra Bala! Moon in the 11th house supports gains, fulfilled intentions, and supportive community connections.",
                "Network thoughtfully, collect pending approvals, and celebrate incremental milestones.",
                "Joyful gatherings or warm messages lift spirits across your circle.",
                "Energy stays resilient—channel surplus drive into mindful movement."
            )
            else -> Quad(
                "Moon rests in the contemplative 12th house, inviting quiet release, charity, and spiritual grounding ahead of your next cycle.",
                "Wrap up behind-the-scenes duties and avoid unnecessary expenses today.",
                "Forgiveness and quiet presence speak louder than long debates.",
                "Prioritize early rest, screen-free evenings, and gentle meditation."
            )
        }

        val luckyNumber = ((seed + house * 3) % 9) + 1
        val luckyColor = LUCKY_COLORS[(seed + userIdx) % LUCKY_COLORS.size]
        val luckyTime = panchang.auspiciousMuhurats.getOrNull(if (favorable) 1 else 2)?.timingWindow
            ?: "11:45 AM - 12:30 PM"

        return DailyRashifal(
            date = panchang.date,
            rashi = rashi,
            transitHouse = house,
            transitMoonSign = panchang.moonSign,
            score = clampedScore,
            moodLabel = moodLabel,
            overview = overview,
            career = career,
            harmony = harmony,
            wellness = wellness,
            luckyNumber = luckyNumber,
            luckyColor = luckyColor,
            luckyTime = luckyTime,
            mantra = MANTRAS[rashi] ?: "Om Namah Shivaya",
            favorable = favorable
        )
    }

    private data class Quad(
        val first: String,
        val second: String,
        val third: String,
        val fourth: String
    )
}
