package com.mohit.shivarpan.ui.rashifal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Cities
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.HindiDate
import com.mohit.shivarpan.core.Panchang
import com.mohit.shivarpan.core.Zodiacs
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.core.todayKey
import com.mohit.shivarpan.data.DailyInfo
import com.mohit.shivarpan.data.Festival
import com.mohit.shivarpan.data.Rashifal
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

private data class RashData(val rashifal: Rashifal?, val info: DailyInfo?, val festivals: List<Festival>)

@Composable
fun RashifalScreen(onBack: () -> Unit) {
    var sign by remember { mutableStateOf(Graph.prefs.zodiac.ifBlank { Zodiacs.all.first().id }) }
    val today = todayKey()
    val city = Cities.byId(Graph.prefs.cityId)
    val times = remember(city, today) { Panchang.times(LocalDate.now(), city) }

    val loader = rememberLoader(Pair(today, sign)) {
        coroutineScope {
            val r = async { Graph.content.rashifal(today, sign) }
            val i = async { Graph.content.dailyInfo(today) }
            val f = async { Graph.content.festivals(today) }
            RashData(r.await(), i.await(), f.await())
        }
    }

    ScreenFrame(stringResource(R.string.rashifal_title), onBack) {
        Column(Modifier.fillMaxWidth()) {
            ChipRow(
                items = Zodiacs.all.map { it.id to stringResource(it.name) },
                selected = sign,
                onSelect = { sign = it; Graph.prefs.zodiac = it },
                modifier = Modifier.padding(vertical = 8.dp)
            )
            LoadView(loader) { data ->
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    SoftText(HindiDate.full(LocalDate.now()))

                    if (data.rashifal == null) {
                        GlassCard(Modifier.fillMaxWidth()) { SoftText(stringResource(R.string.rashifal_not_added)) }
                    } else {
                        GlassCard(Modifier.fillMaxWidth()) {
                            SectionTitle(stringResource(R.string.today_rashifal))
                            BodyText(data.rashifal.text)
                        }
                        if (data.rashifal.caution.isNotBlank()) {
                            GlassCard(Modifier.fillMaxWidth()) {
                                SectionTitle(stringResource(R.string.caution))
                                BodyText(data.rashifal.caution)
                            }
                        }
                        if (data.rashifal.dos.isNotBlank()) {
                            GlassCard(Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.dos), style = MaterialTheme.typography.titleMedium, color = Dv.Ok)
                                BodyText(data.rashifal.dos)
                            }
                        }
                        if (data.rashifal.donts.isNotBlank()) {
                            GlassCard(Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.donts), style = MaterialTheme.typography.titleMedium, color = Dv.Danger)
                                BodyText(data.rashifal.donts)
                            }
                        }
                    }

                    GlassCard(Modifier.fillMaxWidth()) {
                        SectionTitle(stringResource(R.string.rahu_kaal))
                        val adminRahu = data.info?.rahuKaal.orEmpty()
                        if (adminRahu.isNotBlank()) {
                            BodyText(adminRahu)
                        } else if (times.rahuStart != null) {
                            BodyText("${Panchang.fmt(times.rahuStart)} – ${Panchang.fmt(times.rahuEnd)}")
                            SoftText(stringResource(R.string.rahu_estimated, city.name))
                        } else {
                            SoftText("—")
                        }
                    }

                    GlassCard(Modifier.fillMaxWidth()) {
                        SectionTitle(stringResource(R.string.eclipse))
                        val e = data.info?.eclipse.orEmpty()
                        if (e.isNotBlank()) BodyText(e) else SoftText(stringResource(R.string.eclipse_none))
                    }

                    SectionTitle(stringResource(R.string.today_festival))
                    if (data.festivals.isEmpty()) {
                        GlassCard(Modifier.fillMaxWidth()) { SoftText(stringResource(R.string.no_festival)) }
                    }
                    data.festivals.forEach { f ->
                        GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                            Text(f.name, style = MaterialTheme.typography.titleLarge, color = Dv.Gold)
                            if (f.why.isNotBlank()) {
                                SectionTitle(stringResource(R.string.festival_why))
                                BodyText(f.why)
                            }
                            if (f.history.isNotBlank()) {
                                SectionTitle(stringResource(R.string.festival_history))
                                BodyText(f.history)
                            }
                            if (f.story.isNotBlank()) {
                                SectionTitle(stringResource(R.string.festival_story))
                                BodyText(f.story)
                            }
                        }
                    }
                }
            }
        }
    }
}
