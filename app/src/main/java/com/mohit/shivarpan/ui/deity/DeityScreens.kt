package com.mohit.shivarpan.ui.deity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.DeityGroups
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.Deity
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.ShlokCard
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.SymbolAvatar
import com.mohit.shivarpan.ui.components.WideImage
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv

/** सभी देवता, समूह के हिसाब से (मुख्य देवता, रुद्रावतार, विष्णु अवतार, भैरव, महाविद्या, दुर्गा रूप, अन्य)। */
@Composable
fun DeitiesScreen(nav: NavHostController) {
    val loader = rememberLoader(Unit) { Graph.content.deities() }

    ScreenFrame(stringResource(R.string.deities_title), onBack = { nav.popBackStack() }) {
        LoadView(loader) { all ->
            if (all.isEmpty()) {
                EmptyState(stringResource(R.string.deities_empty))
            } else {
                val byGroup = all.groupBy { it.group }
                // जाने-पहचाने समूह पहले (तय क्रम में), फिर बाकी
                val orderedKeys = DeityGroups.all.map { it.id }.filter { byGroup.containsKey(it) } +
                    byGroup.keys.filter { k -> DeityGroups.all.none { it.id == k } }
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    orderedKeys.forEach { key ->
                        val title = DeityGroups.all.firstOrNull { it.id == key }?.title
                        item(key = "h_$key") {
                            SectionTitle(if (title != null) stringResource(title) else key)
                        }
                        items(byGroup[key].orEmpty(), key = { it.id }) { d ->
                            GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.deity(d.id)) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    SymbolAvatar(d.imageUrl, symbolFor(d.id), 54.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text(d.name, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                                        if (d.intro.isNotBlank()) {
                                            Text(
                                                d.intro, style = MaterialTheme.typography.bodySmall, color = Dv.TextLo,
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
    }
}

private fun symbolFor(id: String): String =
    AaradhyaList.all.firstOrNull { it.id == id }?.symbol ?: "ॐ"

@Composable
fun DeityDetailScreen(id: String, nav: NavHostController) {
    val loader = rememberLoader(id) { Graph.content.deity(id) }
    val state = loader.state

    LaunchedEffect(state) {
        if (state is Load.Success && state.data != null) {
            Graph.user.logHistory(HType.READ, "deity_$id", state.data.name)
        }
    }

    ScreenFrame(if (state is Load.Success && state.data != null) state.data.name else stringResource(R.string.deities_title), onBack = { nav.popBackStack() }) {
        LoadView(loader) { d: Deity? ->
            if (d == null) {
                EmptyState(stringResource(R.string.deity_missing))
            } else {
                DeityBody(d, nav)
            }
        }
    }
}

@Composable
private fun DeityBody(d: Deity, nav: NavHostController) {
    val temples = rememberLoader("temples_${d.id}") { Graph.content.temples(d.id) }
    val videos = rememberLoader("videos_${d.id}") { Graph.content.videosForDeity(d.id) }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
    ) {
        WideImage(d.imageUrl)
        Text(d.name, style = MaterialTheme.typography.headlineMedium, color = Dv.TextHi)

        if (d.intro.isNotBlank()) {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.intro))
                BodyText(d.intro)
            }
        }
        if (d.story.isNotBlank()) {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.katha))
                BodyText(d.story)
            }
        }
        if (d.shlok.isNotBlank()) {
            SectionTitle(stringResource(R.string.shlok))
            ShlokCard(d.shlok, d.shlokMeaning)
        }
        if (d.devotionalContext.isNotBlank()) {
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle(stringResource(R.string.usage))
                BodyText(d.devotionalContext)
            }
        }

        // संबंधित मंदिर (जो मिलें, वही दिखें; न मिलें तो पूरा हिस्सा छिपा रहे)
        val t = temples.state
        if (t is Load.Success && t.data.isNotEmpty()) {
            SectionTitle(stringResource(R.string.related_temples))
            t.data.forEach { temple ->
                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.temple(temple.id)) }) {
                    Text(temple.name, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                    if (temple.place.isNotBlank()) SoftText(temple.place)
                }
            }
        }
        val v = videos.state
        if (v is Load.Success && v.data.isNotEmpty()) {
            SectionTitle(stringResource(R.string.related_videos))
            v.data.forEach { video ->
                GlassCard(
                    Modifier.fillMaxWidth(),
                    onClick = { nav.navigate(Routes.video(video.videoId, video.title, HType.VIDEO)) }
                ) {
                    Text("▶  ${video.title}", style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
