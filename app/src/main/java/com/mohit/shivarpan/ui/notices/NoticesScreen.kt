package com.mohit.shivarpan.ui.notices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import java.time.Instant
import java.time.ZoneId

/** ऐप के अंदर की सूचनाओं की सूची। किसी पर टैप करने पर उससे जुड़ी स्क्रीन खुलती है। */
@Composable
fun NoticesScreen(nav: NavHostController) {
    val loader = rememberLoader(Unit) { Graph.content.notices() }

    ScreenFrame(stringResource(R.string.notices_title), bottomInset = false) {
        LoadView(loader) { notices ->
            if (notices.isEmpty()) {
                EmptyState(stringResource(R.string.notices_empty), symbol = "🔔")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    items(notices, key = { it.id }) { n ->
                        val target = Routes.fromNotice(n.route)
                        GlassCard(
                            Modifier.fillMaxWidth(),
                            onClick = if (target != null) fun() { nav.navigate(target) } else null
                        ) {
                            Text(n.title, style = MaterialTheme.typography.titleMedium, color = Dv.Gold)
                            if (n.body.isNotBlank()) BodyText(n.body)
                            if (n.tsMillis > 0) {
                                val d = Instant.ofEpochMilli(n.tsMillis).atZone(ZoneId.of("Asia/Kolkata")).toLocalDate()
                                SoftText(com.mohit.shivarpan.core.HindiDate.short(d))
                            }
                        }
                    }
                }
            }
        }
    }
}
