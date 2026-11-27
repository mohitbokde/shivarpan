package com.mohit.shivarpan.ui.bhajan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.BhajanCategories
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import com.mohit.shivarpan.ui.video.YouTubeResults

/**
 * भजन: Admin द्वारा चुने गए भजन (Firestore) पहले; उसके नीचे YouTube से खोज।
 * किसी श्रेणी में Admin का कोई भजन न हो तो उस श्रेणी की खोज अपने-आप दिखती है।
 */
@Composable
fun BhajanScreen(nav: NavHostController, showBack: Boolean) {
    var category by rememberSaveable { mutableStateOf(BhajanCategories.all.first().id) }
    var typed by rememberSaveable { mutableStateOf("") }
    var activeQuery by rememberSaveable { mutableStateOf("") }
    val curated = rememberLoader(category) { Graph.content.videos(kind = "bhajan", category = category) }
    val back: (() -> Unit)? = if (showBack) fun() { nav.popBackStack() } else null
    val categoryName = stringResource(BhajanCategories.all.first { it.id == category }.name)

    fun search() {
        activeQuery = typed.trim()
    }

    ScreenFrame(stringResource(R.string.bhajan_title), onBack = back, bottomInset = showBack) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            ChipRow(
                items = BhajanCategories.all.map { it.id to stringResource(it.name) },
                selected = category,
                onSelect = { category = it; activeQuery = ""; typed = "" },
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Column(Modifier.padding(horizontal = Dv.Gutter), verticalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.bhajan_search_hint)) },
                    trailingIcon = {
                        IconButton(onClick = { search() }) { Icon(Icons.Rounded.Search, null, tint = Dv.Cyan) }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { search() })
                )

                val state = curated.state
                if (state is Load.Success && state.data.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.bhajan_curated))
                    state.data.forEach { v ->
                        GlassCard(
                            Modifier.fillMaxWidth(),
                            onClick = { nav.navigate(Routes.video(v.videoId, v.title, HType.VIDEO)) }
                        ) {
                            Text("▶  ${v.title}", style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                        }
                    }
                }

                val noCurated = state is Load.Success && state.data.isEmpty()
                if (activeQuery.isNotBlank()) {
                    SectionTitle(stringResource(R.string.bhajan_results, activeQuery))
                    YouTubeResults(query = activeQuery, nav = nav, historyType = HType.VIDEO)
                } else if (noCurated || state is Load.Failure) {
                    SectionTitle(stringResource(R.string.bhajan_suggested, categoryName))
                    YouTubeResults(query = "$categoryName भजन", nav = nav, historyType = HType.VIDEO)
                }
            }
        }
    }
}
