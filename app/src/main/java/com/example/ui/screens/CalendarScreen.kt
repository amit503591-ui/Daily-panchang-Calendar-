package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.DailyPanchang
import com.example.data.model.MuhuratCategory
import com.example.data.model.VedicFestival
import com.example.data.model.VratEntry
import java.time.DayOfWeek
import com.example.ui.components.AdsterraBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VratVidhiSection
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.PanchangTermLocalizer
import com.example.ui.theme.SacredSaffron
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)
private val MONTH_YEAR_FMT_HI = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("hi", "IN"))
private val SHORT_DAY_FMT = DateTimeFormatter.ofPattern("d MMM", Locale.US)

@Composable
fun CalendarScreen(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    selectedPanchang: DailyPanchang,
    monthFestivals: List<VedicFestival>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onBookmarkFestival: (VedicFestival) -> Unit,
    todayPanchang: DailyPanchang = selectedPanchang,
    vratEntries: List<VratEntry> = emptyList(),
    onExportCalendarIcs: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val today = remember { LocalDate.now() }
    val todayLoggedVrats = remember(vratEntries, today) {
        val iso = today.toString()
        vratEntries.filter { it.dateIso == iso }
    }
    val weeklyVrat = remember(today, isHi) { weeklyVratFor(today.dayOfWeek, isHi) }
    val festivalDays = remember(monthFestivals) {
        monthFestivals.groupBy { it.date }
    }
    val dayCells = remember(visibleMonth) {
        val firstDay = visibleMonth.atDay(1)
        val leadingEmpty = firstDay.dayOfWeek.value % 7 // Sunday = 0
        val daysInMonth = visibleMonth.lengthOfMonth()
        val cells = mutableListOf<LocalDate?>()
        repeat(leadingEmpty) { cells += null }
        for (d in 1..daysInMonth) {
            cells += visibleMonth.atDay(d)
        }
        while (cells.size % 7 != 0) cells += null
        cells.chunked(7)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Today's Vrat & Observances Card
        item {
            TodayVratCard(
                today = today,
                todayPanchang = todayPanchang,
                weeklyVrat = weeklyVrat,
                loggedVrats = todayLoggedVrats,
                isViewingToday = selectedDate == today && visibleMonth == YearMonth.from(today),
                onJumpToday = { onSelectDate(today) },
                onBookmarkTodayVrat = { fest -> onBookmarkFestival(fest) }
            )
        }

        // Month Switcher Header
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.testTag("prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous month"
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = visibleMonth.format(if (isHi) MONTH_YEAR_FMT_HI else MONTH_YEAR_FMT),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHi) "${PanchangTermLocalizer.month(selectedPanchang.lunarMonthName, s.language)} • संवत् ${selectedPanchang.vikramSamvat}"
                                else "${selectedPanchang.lunarMonthName} • Samvat ${selectedPanchang.vikramSamvat}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next month"
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Weekday header
                    Row(modifier = Modifier.fillMaxWidth()) {
                        val weekdays = if (isHi) listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")
                        else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        weekdays.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Calendar Grid Rows
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        dayCells.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { date ->
                                    if (date == null) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                        )
                                    } else {
                                        val isSelected = date == selectedDate
                                        val isToday = date == today
                                        val dayFestivals = festivalDays[date].orEmpty()
                                        val hasMajor = dayFestivals.any { it.major }

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectDate(date) }
                                                .testTag("calendar_day_${date.dayOfMonth}"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                                else -> Color.Transparent
                                            },
                                            border = if (hasMajor && !isSelected) {
                                                BorderStroke(1.dp, SacredSaffron.copy(alpha = 0.5f))
                                            } else null
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(
                                                    text = date.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                    color = when {
                                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                                        isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                if (dayFestivals.isNotEmpty()) {
                                                    Spacer(Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                else if (hasMajor) SacredSaffron
                                                                else MaterialTheme.colorScheme.tertiary
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Snapshot Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedPanchang.date.format(
                                DateTimeFormatter.ofPattern("EEE, d MMM yyyy", if (isHi) Locale("hi", "IN") else Locale.US)
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPill(
                            text = PanchangTermLocalizer.paksha(selectedPanchang.paksha, s.language),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = if (isHi) "${PanchangTermLocalizer.tithi(selectedPanchang.tithiName, s.language)}  •  ${PanchangTermLocalizer.nakshatra(selectedPanchang.nakshatraName, s.language)} (पाद ${selectedPanchang.nakshatraPada})"
                        else "${selectedPanchang.tithiName}  •  ${selectedPanchang.nakshatraName} (Pada ${selectedPanchang.nakshatraPada})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHi) "योग: ${PanchangTermLocalizer.yoga(selectedPanchang.yogaName, s.language)}  •  करण: ${PanchangTermLocalizer.karana(selectedPanchang.karanaName, s.language)}  •  राहु: ${selectedPanchang.rahuKaal.timingWindow}"
                        else "Yoga: ${selectedPanchang.yogaName}  •  Karana: ${selectedPanchang.karanaName}  •  Rahu: ${selectedPanchang.rahuKaal.timingWindow}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val dateAlerts = remember(selectedPanchang.date, selectedPanchang.nakshatraIndex, selectedPanchang.karanaName) {
                        VedicExtrasCalculator.detectSpecialYogas(selectedPanchang)
                    }
                    if (dateAlerts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            dateAlerts.forEach { alert ->
                                val bg = if (alert.caution) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                val fg = if (alert.caution) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onTertiaryContainer
                                Surface(shape = RoundedCornerShape(10.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = if (isHi) "${alert.titleHi} — ${alert.guidanceHi}" else "${alert.title} — ${alert.guidance}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Adsterra Banner between calendar & festival list
        item { AdsterraBanner(placementTag = "calendar_mid") }

        // Export Yearly Festivals (.ics)
        item {
            OutlinedButton(
                onClick = onExportCalendarIcs,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_calendar_ics_button")
            ) {
                Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(s.exportCalendarIcs)
            }
        }

        // Monthly Festivals & Vratalu
        item {
            SectionHeader(
                title = if (isHi) "प्रमुख पर्व एवं एकादशी" else "Festivals & Ekadashi",
                subtitle = if (isHi) "${visibleMonth.format(MONTH_YEAR_FMT_HI)} के प्रमुख व्रत व त्योहार"
                else "Major Hindu observances in ${visibleMonth.format(MONTH_YEAR_FMT)}"
            )
        }

        if (monthFestivals.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isHi) "इस माह के लिए कोई प्रमुख पर्व नहीं मिला।" else "No major observances calculated for this view.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(
                items = monthFestivals,
                key = { "${it.date}_${it.name}" },
                contentType = { "festival_row" }
            ) { fest ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectDate(fest.date) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (fest.major) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(width = 58.dp, height = 52.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = fest.date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fest.major) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = fest.date.format(DateTimeFormatter.ofPattern("MMM", Locale.US)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fest.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = fest.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onBookmarkFestival(fest) },
                            modifier = Modifier.testTag("bookmark_fest_${fest.date}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = "Save festival reminder",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        item { VratVidhiSection() }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

private data class WeeklyVratGuide(
    val title: String,
    val deity: String,
    val observance: String
)

private fun weeklyVratFor(dayOfWeek: DayOfWeek, isHi: Boolean): WeeklyVratGuide = when (dayOfWeek) {
    DayOfWeek.MONDAY -> if (isHi) WeeklyVratGuide("सोमवार व्रत", "भगवान शिव", "जल/दूध अभिषेक, बेलपत्र एवं ॐ नमः शिवाय जप")
    else WeeklyVratGuide("Somwar Vrat", "Lord Shiva", "Milk/water abhishek, Bilva leaves & Om Namah Shivaya")
    DayOfWeek.TUESDAY -> if (isHi) WeeklyVratGuide("मंगलवार व्रत", "भगवान हनुमान", "हनुमान चालीसा पाठ, लाल पुष्प व सात्विक आहार")
    else WeeklyVratGuide("Mangalwar Vrat", "Lord Hanuman", "Hanuman Chalisa recitation, red flowers & sattvik meal")
    DayOfWeek.WEDNESDAY -> if (isHi) WeeklyVratGuide("बुधवार व्रत", "श्री गणेश एवं बुध देव", "दूर्वा अर्पण एवं हरी मूंग का दान")
    else WeeklyVratGuide("Budhwar Vrat", "Lord Ganesha & Budh", "Durva grass offering & green moong charity")
    DayOfWeek.THURSDAY -> if (isHi) WeeklyVratGuide("गुरुवार व्रत", "भगवान विष्णु एवं बृहस्पति", "पीले वस्त्र, चना दाल अर्पण व विष्णु सहस्रनाम")
    else WeeklyVratGuide("Guruwar Vrat", "Lord Vishnu & Brihaspati", "Yellow attire, chana dal offering & Vishnu Sahasranama")
    DayOfWeek.FRIDAY -> if (isHi) WeeklyVratGuide("शुक्रवार व्रत", "माँ लक्ष्मी एवं संतोषी माता", "संध्या घी दीपक, खीर भोग एवं कृतज्ञता")
    else WeeklyVratGuide("Shukrawar Vrat", "Maa Lakshmi & Santoshi Mata", "Evening ghee diya, kheer offering & gratitude")
    DayOfWeek.SATURDAY -> if (isHi) WeeklyVratGuide("शनिवार व्रत", "भगवान शनि एवं हनुमान", "तिल तेल दीपक, सुंदरकांड एवं सेवा कार्य")
    else WeeklyVratGuide("Shaniwar Vrat", "Lord Shani & Hanuman", "Sesame oil lamp, Sundarkand & service to the needy")
    DayOfWeek.SUNDAY -> if (isHi) WeeklyVratGuide("रविवार व्रत", "भगवान सूर्य देव", "प्रातः अर्घ्य एवं आदित्य हृदय स्तोत्र पाठ")
    else WeeklyVratGuide("Raviwar Vrat", "Lord Surya Dev", "Morning Arghya to the rising Sun & Aditya Hridaya Stotram")
}

@Composable
private fun TodayVratCard(
    today: LocalDate,
    todayPanchang: DailyPanchang,
    weeklyVrat: WeeklyVratGuide,
    loggedVrats: List<VratEntry>,
    isViewingToday: Boolean,
    onJumpToday: () -> Unit,
    onBookmarkTodayVrat: (VedicFestival) -> Unit
) {
    val s = LocalAppStrings.current
    val isHi = s.language == AppLanguage.HINDI || s.language == AppLanguage.SANSKRIT || s.language == AppLanguage.MARATHI
    val primaryLunarVrat = todayPanchang.festivals.firstOrNull()
    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", if (isHi) Locale("hi", "IN") else Locale.US))

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calendar_today_vrat_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = SacredSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.todaysVratTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (!isViewingToday) {
                    TextButton(
                        onClick = onJumpToday,
                        modifier = Modifier.testTag("calendar_jump_today_button")
                    ) {
                        Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(s.todayJump)
                    }
                } else {
                    StatusPill(
                        text = PanchangTermLocalizer.paksha(todayPanchang.paksha, s.language),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Text(
                text = "$dateLabel  •  ${PanchangTermLocalizer.tithi(todayPanchang.tithiName, s.language)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (primaryLunarVrat != null) {
                todayPanchang.festivals.forEach { fest ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, SacredSaffron.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fest.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = fest.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onBookmarkTodayVrat(fest) },
                                modifier = Modifier.testTag("calendar_bookmark_today_vrat")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Save today's vrat reminder",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${weeklyVrat.title} • ${weeklyVrat.deity}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = weeklyVrat.observance,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                onBookmarkTodayVrat(
                                    VedicFestival(
                                        date = today,
                                        name = weeklyVrat.title,
                                        subtitle = "${weeklyVrat.deity} • ${weeklyVrat.observance}",
                                        major = false
                                    )
                                )
                            },
                            modifier = Modifier.testTag("calendar_bookmark_weekly_vrat")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = "Save weekly vrat reminder",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (loggedVrats.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Your Logged Sankalpa Today",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    loggedVrats.forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (entry.completed) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (entry.sankalpa.isNotBlank()) "${entry.vratTitle} — ${entry.sankalpa}"
                                else entry.vratTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
