package com.mohit.shivarpan.ui.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.HindiDate
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.core.todayKey
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.ShlokCard
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.theme.Dv
import java.time.LocalDate

private data class DailyView(
    val title: String,
    val story: String,
    val shlok: String,
    val meaning: String,
    val usage: String,
    val fromDeityPage: Boolean
)

/** चुने हुए आराध्य की आज की कथा + श्लोक। सूचना टैप करने पर यही स्क्रीन खुलती है। */
@Composable
fun DailyScreen(onBack: () -> Unit) {
    val session by Graph.session.collectAsState()
    val aaradhya = AaradhyaList.byId(session.deityId)
    val today = todayKey()

    val loader = rememberLoader(Pair(today, session.deityId)) {
        if (session.deityId.isBlank()) {
            null
        } else {
            val daily = Graph.content.dailyContent(today, session.deityId)
            if (daily != null) {
                DailyView(daily.title, daily.story, daily.shlok, daily.meaning, daily.usage, false)
            } else {
                // आज की कथा अभी नहीं जोड़ी गई हो तो देवता के अपने पन्ने की कथा दिखाते हैं (साफ़ लिखकर)
                Graph.content.deity(session.deityId)?.let {
                    DailyView(it.name, it.story.ifBlank { it.intro }, it.shlok, it.shlokMeaning, it.devotionalContext, true)
                }
            }
        }
    }

    val state = loader.state
    LaunchedEffect(state) {
        if (state is Load.Success && state.data != null) {
            Graph.user.logHistory(HType.KATHA, "${today}_${session.deityId}", state.data.title)
        }
    }

    ScreenFrame(stringResource(R.string.daily_title), onBack) {
        LoadView(loader) { view ->
            if (view == null) {
                EmptyState(stringResource(R.string.daily_empty))
            } else {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    val name = if (aaradhya.id == "other" && session.customDeity.isNotBlank()) session.customDeity else stringResource(aaradhya.name)
                    Text("${aaradhya.symbol}  $name", style = MaterialTheme.typography.titleMedium, color = Dv.Cyan)
                    SoftText(HindiDate.full(LocalDate.now()))
                    Text(view.title, style = MaterialTheme.typography.headlineMedium, color = Dv.TextHi)
                    if (view.fromDeityPage) SoftText(stringResource(R.string.daily_fallback_note))

                    if (view.story.isNotBlank()) {
                        GlassCard(Modifier.fillMaxWidth()) {
                            SectionTitle(stringResource(R.string.katha))
                            BodyText(view.story)
                        }
                    }
                    if (view.shlok.isNotBlank()) {
                        SectionTitle(stringResource(R.string.shlok))
                        ShlokCard(view.shlok, view.meaning)
                    }
                    if (view.usage.isNotBlank()) {
                        GlassCard(Modifier.fillMaxWidth()) {
                            SectionTitle(stringResource(R.string.usage))
                            BodyText(view.usage)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
