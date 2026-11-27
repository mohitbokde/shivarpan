package com.mohit.shivarpan.ui.darshan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.data.Temple
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.WideImage
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import com.mohit.shivarpan.ui.video.YouTubePlayerBox
import com.mohit.shivarpan.ui.video.YouTubeResults

/** पहले आराध्य चुनें, फिर उनके प्रसिद्ध मंदिर/स्थान देखें। */
@Composable
fun DarshanScreen(nav: NavHostController, initialDeity: String, showBack: Boolean) {
    var deity by rememberSaveable { mutableStateOf(initialDeity.ifBlank { "mahadev" }) }
    val loader = rememberLoader(deity) { Graph.content.temples(deity) }
    val back: (() -> Unit)? = if (showBack) fun() { nav.popBackStack() } else null

    ScreenFrame(stringResource(R.string.darshan_title), onBack = back, bottomInset = showBack) {
        Column(Modifier.fillMaxWidth()) {
            ChipRow(
                items = AaradhyaList.all.map { it.id to stringResource(it.name) },
                selected = deity,
                onSelect = { deity = it },
                modifier = Modifier.padding(vertical = 8.dp)
            )
            LoadView(loader) { temples ->
                if (temples.isEmpty()) {
                    EmptyState(stringResource(R.string.darshan_empty))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(Dv.Gutter),
                        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                    ) {
                        items(temples, key = { it.id }) { t ->
                            GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.temple(t.id)) }) {
                                WideImage(t.imageUrl, height = 150.dp)
                                if (t.imageUrl.isNotBlank()) Spacer(Modifier.height(10.dp))
                                Text(t.name, style = MaterialTheme.typography.titleLarge, color = Dv.TextHi)
                                if (t.place.isNotBlank()) Text("📍 ${t.place}", style = MaterialTheme.typography.bodyMedium, color = Dv.Cyan)
                                if (t.intro.isNotBlank()) {
                                    Text(
                                        t.intro, style = MaterialTheme.typography.bodyMedium, color = Dv.TextLo,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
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

@Composable
fun TempleScreen(id: String, nav: NavHostController) {
    val loader = rememberLoader(id) { Graph.content.temple(id) }
    val state = loader.state
    ScreenFrame(
        if (state is Load.Success && state.data != null) state.data.name else stringResource(R.string.darshan_title),
        onBack = { nav.popBackStack() }
    ) {
        LoadView(loader) { t: Temple? ->
            if (t == null) EmptyState(stringResource(R.string.temple_missing)) else TempleBody(t, nav)
        }
    }
}

@Composable
private fun TempleBody(t: Temple, nav: NavHostController) {
    var showSearch by remember { mutableStateOf(t.videoId.isBlank()) }

    LaunchedEffect(t.id) {
        Graph.user.logHistory(HType.DARSHAN, "temple_${t.id}", t.name)
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
    ) {
        WideImage(t.imageUrl)
        Text(t.name, style = MaterialTheme.typography.headlineMedium, color = Dv.TextHi)
        if (t.place.isNotBlank()) Text("📍 ${t.place}", style = MaterialTheme.typography.bodyLarge, color = Dv.Cyan)
        if (t.intro.isNotBlank()) {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.intro))
                BodyText(t.intro)
            }
        }
        if (t.history.isNotBlank()) {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.temple_history))
                BodyText(t.history)
            }
        }
        SectionTitle(stringResource(R.string.darshan_video))
        if (t.videoId.isNotBlank()) {
            YouTubePlayerBox(t.videoId)
            if (!showSearch) GhostButton(stringResource(R.string.more_videos), { showSearch = true })
        } else {
            SoftText(stringResource(R.string.temple_no_video))
        }
        if (showSearch) {
            YouTubeResults(query = "${t.name} दर्शन", nav = nav, historyType = HType.DARSHAN)
        }
        Spacer(Modifier.height(12.dp))
    }
}
