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
}
