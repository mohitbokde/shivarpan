package com.mohit.shivarpan.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.HindiDate
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.data.HistoryEntry
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.pressClick
import com.mohit.shivarpan.ui.theme.Dv
import java.time.LocalDate
import java.time.YearMonth

/**
 * कैलेंडर / इतिहास: तारीख चुनकर देखें कि उस दिन क्या पढ़ा, कौन-सी कथा या वीडियो देखा, कौन-सा Quiz किया।
 * uid खाली हो तो अपना इतिहास; Admin किसी और का uid देकर उसका इतिहास देख सकता है
 * (दूसरे यूज़र का इतिहास कोई सामान्य यूज़र नहीं पढ़ सकता, यह Firestore Rules तय करते हैं)।
 */
@Composable
fun HistoryScreen(uid: String, label: String, nav: NavHostController) {
    val session by Graph.session.collectAsState()
    val target = uid.ifBlank { session.uid.orEmpty() }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }

    val active = rememberLoader(Pair(target, month)) {
        if (target.isBlank()) emptySet() else Graph.user.activeDates(target, month)
    }
    val day = rememberLoader(Pair(target, selected)) {
        if (target.isBlank()) emptyList() else Graph.user.historyForDate(target, selected.toString())
    }
    val activeDates = (active.state as? Load.Success)?.data.orEmpty()

    val title = if (label.isNotBlank()) stringResource(R.string.history_of, label) else stringResource(R.string.history_title)

    ScreenFrame(title, onBack = { nav.popBackStack() }) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
            verticalArrangement = Arrangement.spacedBy(Dv.Gap)
        ) {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null, tint = Dv.Cyan)
                    }
                    Text(
                        HindiDate.month(month),
                        style = MaterialTheme.typography.titleMedium,
                        color = Dv.TextHi,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { month = month.plusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Dv.Cyan)
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    HindiDate.weekdayShort.forEach {
                        Text(
                            it, style = MaterialTheme.typography.labelMedium, color = Dv.TextLo,
                            textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                        )
                    }
                }
                CalendarGrid(month, selected, activeDates) { selected = it }
            }

            SectionTitle(HindiDate.full(selected))
            LoadView(day, rows = 2) { entries ->
                if (entries.isEmpty()) {
                    EmptyState(stringResource(R.string.history_empty_day), symbol = "🗓️")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        entries.forEach { EntryRow(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarGrid(month: YearMonth, selected: LocalDate, active: Set<String>, onPick: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    val offset = month.atDay(1).dayOfWeek.value % 7 // रविवार = 0
    val cells = offset + month.lengthOfMonth()
    val rows = (cells + 6) / 7

    Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dayNumber = r * 7 + c - offset + 1
                    if (dayNumber < 1 || dayNumber > month.lengthOfMonth()) {
                        Box(Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        val date = month.atDay(dayNumber)
                        val isSelected = date == selected
                        val isToday = date == today
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Dv.Royal else androidx.compose.ui.graphics.Color.Transparent)
                                .then(if (isToday && !isSelected) Modifier.border(1.dp, Dv.Gold, CircleShape) else Modifier)
                                .pressClick { onPick(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                dayNumber.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) androidx.compose.ui.graphics.Color.White else Dv.TextHi
                            )
                            if (active.contains(date.toString())) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 3.dp)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Dv.Gold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryRow(e: HistoryEntry) {
    val (emoji, labelRes) = when (e.type) {
        HType.READ -> "📖" to R.string.h_read
        HType.KATHA -> "🪔" to R.string.h_katha
        HType.DARSHAN -> "🛕" to R.string.h_darshan
        HType.VIDEO -> "▶️" to R.string.h_video
        HType.QUIZ -> "🧠" to R.string.h_quiz
        else -> "•" to R.string.h_other
    }
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Column {
                Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium, color = Dv.Cyan)
                Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi)
            }
        }
    }
}
