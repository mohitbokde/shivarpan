package com.mohit.shivarpan.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Cities
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.HindiDate
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.Panchang
import com.mohit.shivarpan.core.Zodiacs
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.core.todayKey
import com.mohit.shivarpan.data.DailyContent
import com.mohit.shivarpan.data.DailyInfo
import com.mohit.shivarpan.data.Festival
import com.mohit.shivarpan.data.Rashifal
import com.mohit.shivarpan.notif.Topics
import com.mohit.shivarpan.ui.components.ErrorState
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.PrimaryButton
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.Shimmer
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.SymbolAvatar
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

private data class HomeData(
    val info: DailyInfo?,
    val festivals: List<Festival>,
    val rashifal: Rashifal?,
    val daily: DailyContent?,
    val failures: Int
)

@Composable
fun HomeScreen(nav: NavHostController) {
    val session by Graph.session.collectAsState()
    val ctx = LocalContext.current
    val aaradhya = AaradhyaList.byId(session.deityId)
    val today = todayKey()
    val zodiac = Graph.prefs.zodiac
    val city = Cities.byId(Graph.prefs.cityId)
    val times = remember(city, today) { Panchang.times(LocalDate.now(), city) }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        Topics.sync()
    }

    val loader = rememberLoader(listOf(today, session.deityId, zodiac)) {
        coroutineScope {
            val info = async { runCatching { Graph.content.dailyInfo(today) } }
            val fest = async { runCatching { Graph.content.festivals(today) } }
            val rash = async {
                runCatching { if (zodiac.isBlank()) null else Graph.content.rashifal(today, zodiac) }
            }
            val daily = async {
                runCatching { if (session.deityId.isBlank()) null else Graph.content.dailyContent(today, session.deityId) }
            }
            val results = listOf(info.await(), fest.await(), rash.await(), daily.await())
            HomeData(
                info = info.await().getOrNull(),
                festivals = fest.await().getOrNull().orEmpty(),
                rashifal = rash.await().getOrNull(),
                daily = daily.await().getOrNull(),
                failures = results.count { it.isFailure }
            )
        }
    }

    ScreenFrame(stringResource(R.string.app_name), bottomInset = false) {
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(Dv.Gutter),
            verticalArrangement = Arrangement.spacedBy(Dv.Gap)
        ) {
            // ---- अभिवादन और तारीख ----
            item {
                Column {
                    Text(
                        stringResource(aaradhya.greeting) + " 🙏",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Dv.Gold
                    )
                    SoftText(HindiDate.full(LocalDate.now()))
                    SoftText("📍 ${city.name}")
                }
            }

            val state = loader.state
            if (state is Load.Failure) {
                item { ErrorState(state.message, loader.retry) }
            }
            val data = (state as? Load.Success)?.data
            if (data != null && data.failures > 0) {
                item {
                    GlassCard(Modifier.fillMaxWidth(), onClick = loader.retry) {
                        SoftText(stringResource(R.string.home_partial))
                    }
                }
            }

            // ---- आज का दिन ----
            item { SectionTitle(stringResource(R.string.today_day)) }
            item {
                val rashifalText = when {
                    zodiac.isBlank() -> stringResource(R.string.pick_zodiac)
                    state is Load.Loading -> "…"
                    data?.rashifal != null -> data.rashifal.text
                    else -> stringResource(R.string.rashifal_not_added)
                }
                val zodiacName = Zodiacs.all.firstOrNull { it.id == zodiac }?.let { stringResource(it.name) }.orEmpty()
                InfoCard(
                    icon = Icons.Rounded.Star,
                    title = stringResource(R.string.today_rashifal) + if (zodiacName.isNotBlank()) " · $zodiacName" else "",
                    body = rashifalText,
                    maxLines = 3,
                    onClick = { nav.navigate(Routes.RASHIFAL) }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                    val rahu = data?.info?.rahuKaal.orEmpty().ifBlank {
                        if (times.rahuStart != null) "${Panchang.fmt(times.rahuStart)} – ${Panchang.fmt(times.rahuEnd)}" else "—"
                    }
                    InfoCard(
                        Icons.Rounded.Nightlight, stringResource(R.string.rahu_kaal), rahu,
                        modifier = Modifier.weight(1f),
                        onClick = { nav.navigate(Routes.RASHIFAL) }
                    )
                    val festival = data?.festivals?.firstOrNull()?.name ?: stringResource(R.string.no_festival)
                    InfoCard(
                        Icons.Rounded.Event, stringResource(R.string.today_festival), festival,
                        modifier = Modifier.weight(1f),
                        onClick = { nav.navigate(Routes.RASHIFAL) }
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                    InfoCard(Icons.Rounded.WbSunny, stringResource(R.string.sunrise), Panchang.fmt(times.sunrise), Modifier.weight(1f))
                    InfoCard(Icons.Rounded.Nightlight, stringResource(R.string.sunset), Panchang.fmt(times.sunset), Modifier.weight(1f))
                }
            }

            // ---- आज का आराध्य ----
            item { SectionTitle(stringResource(R.string.today_aaradhya)) }
            item {
                GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        SymbolAvatar("", aaradhya.symbol, 64.dp)
                        Column {
                            val name = if (aaradhya.id == "other" && session.customDeity.isNotBlank()) session.customDeity else stringResource(aaradhya.name)
                            Text(name, style = MaterialTheme.typography.titleLarge, color = Dv.TextHi)
                            SoftText(stringResource(R.string.aaradhya_sub))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GhostButton(stringResource(R.string.today_katha), { nav.navigate(Routes.DAILY) })
                        GhostButton(stringResource(R.string.today_shlok), { nav.navigate(Routes.DAILY) })
                        GhostButton(stringResource(R.string.today_darshan), { nav.navigate(Routes.darshan(session.deityId)) })
                    }
                }
            }

            // ---- त्वरित पहुँच ----
            item { SectionTitle(stringResource(R.string.quick_access)) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                    QuickTile(Icons.Rounded.Star, stringResource(R.string.q_rashifal), Modifier.weight(1f)) { nav.navigate(Routes.RASHIFAL) }
                    QuickTile(Icons.Rounded.Place, stringResource(R.string.q_darshan), Modifier.weight(1f)) { nav.navigate(Routes.darshan(session.deityId)) }
                    QuickTile(Icons.Rounded.MenuBook, stringResource(R.string.q_books), Modifier.weight(1f)) { nav.navigate(Routes.BOOKS) }
                    QuickTile(Icons.Rounded.MusicNote, stringResource(R.string.q_bhajan), Modifier.weight(1f)) { nav.navigate(Routes.BHAJAN) }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                    QuickTile(Icons.Rounded.SelfImprovement, stringResource(R.string.q_deities), Modifier.weight(1f)) { nav.navigate(Routes.DEITIES) }
                    QuickTile(Icons.Rounded.Quiz, stringResource(R.string.q_quiz), Modifier.weight(1f)) { nav.navigate(Routes.QUIZZES) }
                    QuickTile(Icons.Rounded.History, stringResource(R.string.q_history), Modifier.weight(1f)) { nav.navigate(Routes.history()) }
                }
            }

            // ---- आज की कथा / ज्ञान ----
            item { SectionTitle(stringResource(R.string.today_katha)) }
            item {
                val daily = data?.daily
                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.DAILY) }) {
                    when {
                        state is Load.Loading -> Shimmer(Modifier.fillMaxWidth().height(60.dp))
                        daily != null -> {
                            Text(daily.title, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                            Text(
                                daily.story, style = MaterialTheme.typography.bodyMedium, color = Dv.TextLo,
                                maxLines = 3, overflow = TextOverflow.Ellipsis
                            )
                        }
                        else -> SoftText(stringResource(R.string.katha_not_added))
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.today_quiz)) }
            item {
                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.QUIZZES) }) {
                    Text(stringResource(R.string.quiz_card_title), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                    SoftText(stringResource(R.string.quiz_card_sub))
                }
            }
            item { SectionTitle(stringResource(R.string.today_gyaan)) }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    val gyaan = data?.info?.gyaan.orEmpty()
                    when {
                        state is Load.Loading -> Shimmer(Modifier.fillMaxWidth().height(48.dp))
                        gyaan.isNotBlank() -> Text(gyaan, style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi)
                        else -> SoftText(stringResource(R.string.gyaan_not_added))
                    }
                }
            }

            // ---- आराध्य अभी तय नहीं हुआ (ऑफ़लाइन होने पर प्रोफ़ाइल न पढ़ी जा सकी हो) ----
            if (session.deityId.isBlank()) {
                item {
                    PrimaryButton(stringResource(R.string.pick_title), onClick = { nav.navigate(Routes.CHANGE_DEITY) })
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
    onClick: (() -> Unit)? = null
) {
    GlassCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = Dv.Cyan, modifier = Modifier.padding(end = 0.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = Dv.Cyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Dv.TextHi, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun QuickTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassCard(modifier, onClick = onClick) {
        Icon(icon, null, tint = Dv.Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(6.dp))
        Text(
            label, style = MaterialTheme.typography.labelMedium, color = Dv.TextHi,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
