package com.example

import com.example.data.calc.PanchangCalculator
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.CityLocation
import com.example.data.model.Rashi
import com.example.data.model.TempleCatalog
import com.example.ui.i18n.PanchangTermLocalizer
import com.example.ui.i18n.stringsFor
import com.example.ui.share.FestivalIcsExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class VedicFeaturesUnitTest {

    @Test
    fun templeCatalogHasOver100UniqueShrinesWithValidCoordinates() {
        val all = TempleCatalog.ALL
        assertTrue("Expected 100+ temples, got ${all.size}", all.size >= 100)
        val ids = all.map { it.id }.toSet()
        assertEquals("Duplicate temple IDs detected", all.size, ids.size)
        all.forEach { t ->
            assertTrue("Invalid lat for ${t.id}", t.latitude in -90.0..90.0)
            assertTrue("Invalid lon for ${t.id}", t.longitude in -180.0..180.0)
        }
    }

    @Test
    fun dishaShoolCoversEveryWeekdayWithRemedy() {
        DayOfWeek.entries.forEach { day ->
            val info = VedicExtrasCalculator.dishaShoolFor(day)
            assertTrue(info.direction.isNotBlank())
            assertTrue(info.directionHi.isNotBlank())
            assertTrue(info.remedy.isNotBlank())
            assertTrue(info.remedyHi.isNotBlank())
        }
    }

    @Test
    fun personalBalaReturnsBoundedScoreAndHouse() {
        val p = PanchangCalculator.calculate(LocalDate.of(2026, 12, 21), CityLocation.DEFAULT)
        val bala = VedicExtrasCalculator.calculatePersonalBala(Rashi.MESHA, 0, p)
        assertTrue(bala.tarabalaNumber in 1..9)
        assertTrue(bala.chandrabalaHouse in 1..12)
        assertTrue(bala.combinedScore in 0..100)
    }

    @Test
    fun haversineComputesReasonableDelhiToVaranasiDistance() {
        val km = VedicExtrasCalculator.haversineKm(28.6139, 77.2090, 25.3176, 82.9739)
        assertTrue("Expected ~680 km, got $km", km in 620..760)
    }

    @Test
    fun festivalIcsExporterGeneratesValidRfc5545Calendar() {
        val ics = FestivalIcsExporter.buildIcsContent(LocalDate.of(2026, 1, 1), monthsAhead = 3)
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("BEGIN:VEVENT"))
        assertTrue(ics.contains("END:VCALENDAR"))
    }

    @Test
    fun hindiLocalizationTranslatesUiAndPanchangTerms() {
        val hi = stringsFor(AppLanguage.HINDI)
        val en = stringsFor(AppLanguage.ENGLISH)
        assertNotEquals(en.tabToday, hi.tabToday)
        assertNotEquals(en.settingsTitle, hi.settingsTitle)
        assertNotEquals(en.showAdsLabel, hi.showAdsLabel)
        assertEquals("एकादशी", PanchangTermLocalizer.tithi("Ekadashi", AppLanguage.HINDI))
        assertEquals("रोहिणी", PanchangTermLocalizer.nakshatra("Rohini", AppLanguage.HINDI))
        assertEquals("शुक्ल पक्ष", PanchangTermLocalizer.paksha("Shukla Paksha", AppLanguage.HINDI))
    }

    @Test
    fun dailySubhashitamAndVratVidhiArePopulated() {
        val quote = VedicExtrasCalculator.subhashitamFor(LocalDate.of(2026, 12, 21))
        assertTrue(quote.sanskrit.isNotBlank())
        assertTrue(quote.meaningEn.isNotBlank())
        assertTrue(quote.meaningHi.isNotBlank())
        assertTrue(VedicExtrasCalculator.VRAT_VIDHI_GUIDES.isNotEmpty())
    }

    @Test
    fun chalisasHaveAllFortyChaupaisAndGitaHasAllEighteenChapters() {
        assertEquals(41, com.example.data.model.DevotionalChalisas.HANUMAN_CHALISA.verses.size)
        assertEquals(41, com.example.data.model.DevotionalChalisas.SHIV_CHALISA.verses.size)
        assertEquals(18, com.example.data.model.BhagavadGitaLibrary.CHAPTERS.size)
        assertTrue(com.example.data.model.DevotionalChalisas.HANUMAN_CHALISA.openingVerse.isNotBlank())
        assertTrue(com.example.data.model.DevotionalChalisas.SHIV_CHALISA.openingVerse.isNotBlank())
    }

    @Test
    fun reverseTithiFinderAndSevenDayPersonalBalaReturnValidMatches() {
        val start = LocalDate.of(2026, 12, 21)
        val matches = VedicExtrasCalculator.findNextDateForTithi(
            targetPaksha = "Shukla",
            targetTithiNumber = 11,
            targetMonthKeyword = null,
            fromDate = start,
            city = CityLocation.DEFAULT
        )
        assertTrue("Expected at least one matching Ekadashi date", matches.isNotEmpty())
        assertTrue(matches.all { it.tithiNumber == 11 && it.paksha.contains("Shukla", ignoreCase = true) })

        val week = VedicExtrasCalculator.calculate7DayPersonalBala(
            birthRashi = Rashi.MESHA,
            birthNakshatraIndex = 0,
            startDate = start,
            city = CityLocation.DEFAULT
        )
        assertEquals(7, week.size)
        assertTrue(week.all { it.bala.combinedScore in 0..100 })
    }

    @Test
    fun stotraLibraryContainsVerifiedCompleteTexts() {
        assertEquals(15, com.example.data.model.StotraLibrary.SHIVA_TANDAVA.verses.size)
        assertEquals(31, com.example.data.model.StotraLibrary.ADITYA_HRIDAYA.verses.size)
        assertTrue(com.example.data.model.StotraLibrary.RAM_RAKSHA.verses.size >= 15)
        assertTrue(com.example.data.model.StotraLibrary.KANAKADHARA.verses.size >= 8)
    }

    @Test
    fun moonPhaseSadeSatiAntardashaAndSankalpWorkCorrectly() {
        val today = LocalDate.of(2026, 12, 22)
        val moon = com.example.data.calc.MoonPhaseCalculator.calculate(today, CityLocation.DEFAULT)
        assertTrue(moon.illuminationPercent in 0..100)
        val upcoming = com.example.data.calc.MoonPhaseCalculator.upcomingEvents(today, CityLocation.DEFAULT)
        assertTrue(upcoming.nextPurnima != null && upcoming.nextAmavasya != null)

        val sadeSati = com.example.data.calc.AstrologyExtendedCalculator.computeSadeSati(Rashi.MEENA, today)
        assertEquals("Peak", sadeSati.severity)

        val chart = com.example.data.calc.KundaliCalculator.computeKundali("A", LocalDate.of(1995, 5, 10), java.time.LocalTime.of(8, 0), CityLocation.DEFAULT)
        val chart2 = com.example.data.calc.KundaliCalculator.computeKundali("B", LocalDate.of(1997, 8, 18), java.time.LocalTime.of(7, 30), CityLocation.DEFAULT)
        val milan = com.example.data.calc.KundaliCalculator.computeGunMilan(chart2, chart)
        assertEquals(8, milan.kootas.size)
        assertTrue(milan.totalScore in 0.0..36.0)

        val antardashas = com.example.data.calc.AstrologyExtendedCalculator.computeAntardashas(chart.dashas.first())
        assertEquals(9, antardashas.size)

        val p = PanchangCalculator.calculate(today, CityLocation.DEFAULT)
        val sankalp = com.example.data.calc.AstrologyExtendedCalculator.buildSankalpEnglish(
            com.example.data.calc.SankalpInput("Amit", "Kashyapa", "Peace", "शांति", p)
        )
        assertTrue(sankalp.contains("Varanasi") && sankalp.contains("Amit"))
        assertEquals(4, com.example.data.calc.AstrologyExtendedCalculator.computeSandhyaTimes(p.sunriseTime, p.sunsetTime).size)
    }

    @Test
    fun advancedJyotishDivisionalChartsSavAndPowerMuhuratWork() {
        val chart = com.example.data.calc.KundaliCalculator.computeKundali(
            name = "Test",
            birthDate = LocalDate.of(1995, 5, 10),
            birthTime = java.time.LocalTime.of(8, 15),
            city = CityLocation.DEFAULT
        )
        listOf(
            com.example.data.calc.DivisionalChartType.D1,
            com.example.data.calc.DivisionalChartType.D9,
            com.example.data.calc.DivisionalChartType.D10
        ).forEach { type ->
            val res = com.example.data.calc.AdvancedJyotishCalculator.computeDivisionalChart(chart, type)
            assertEquals("Expected 9 planets for ${type.code}", 9, res.placements.size)
        }

        val sav = com.example.data.calc.AdvancedJyotishCalculator.computeSarvashtakavarga(chart)
        assertEquals(12, sav.houseBindus.size)
        assertEquals(337, sav.totalBindus)

        val muhurats = com.example.data.calc.AdvancedJyotishCalculator.findTopMuhurats(
            eventType = com.example.data.calc.PowerEventType.GRIHA_PRAVESH,
            birthRashi = Rashi.MESHA,
            birthNakshatraIndex = 0,
            city = CityLocation.DEFAULT,
            startDate = LocalDate.of(2026, 12, 22),
            daysToScan = 90
        )
        assertTrue("Expected non-empty muhurat list", muhurats.isNotEmpty())
        assertTrue(muhurats.all { it.score in 15..99 })
        val scores = muhurats.map { it.score }
        assertEquals("Muhurats should be sorted descending by score", scores.sortedDescending(), scores)
    }

    @Test
    fun globalCitiesCatalogValidatesCustomCoordinatesAndDstOffset() {
        assertTrue(com.example.data.model.GlobalCitiesCatalog.WORLD_CITIES.size >= 40)
        val ok = com.example.data.model.GlobalCitiesCatalog.buildCustomCity("Test Place", 25.3, 82.9, 5.5)
        assertTrue(ok.isSuccess)
        assertEquals("Test Place", ok.getOrThrow().name)

        val badLat = com.example.data.model.GlobalCitiesCatalog.buildCustomCity("Invalid", 99.0, 77.0, 5.5)
        assertTrue(badLat.isFailure)

        val london = com.example.data.model.GlobalCitiesCatalog.WORLD_CITIES.first { it.city.name == "London" }
        val resolved = com.example.data.model.GlobalCitiesCatalog.withCurrentDstOffset(london)
        assertTrue(resolved.timezoneOffsetHours in -12.0..14.0)
    }
}
