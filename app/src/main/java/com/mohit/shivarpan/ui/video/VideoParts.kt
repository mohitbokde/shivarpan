package com.mohit.shivarpan.ui.video

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/**
 * YouTube का official IFrame player, ऐप के अंदर।
 * कुछ वीडियो के मालिक उन्हें दूसरे ऐप में चलाने की अनुमति नहीं देते; तब नीचे "YouTube में खोलें" का विकल्प आता है।
 */
@Composable
fun YouTubePlayerBox(videoId: String, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var failed by remember(videoId) { mutableStateOf(false) }

    val view = remember(videoId) {
        YouTubePlayerView(ctx).apply {
            addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    youTubePlayer.loadVideo(videoId, 0f)
                }

                override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                    failed = true
                }
            })
        }
    }

    DisposableEffect(view, lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(view)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(view)
            runCatching { view.release() }
        }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            factory = { view },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(Dv.Radius))
        )
        if (failed) {
            SoftText(stringResource(R.string.video_embed_blocked))
            GhostButton(stringResource(R.string.open_in_youtube), {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { ctx.startActivity(intent) }
            })
        }
    }
}

/** YouTube Data API से खोज के नतीजे; किसी पर टैप करने पर वीडियो ऐप के अंदर खुलता है। */
@Composable
fun YouTubeResults(query: String, nav: NavHostController, historyType: String) {
    val loader = rememberLoader(query) { Graph.youtube.search(query) }
    LoadView(loader, rows = 3) { items ->
        if (items.isEmpty()) {
            EmptyState(stringResource(R.string.search_empty))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Dv.Gap)) {
                items.forEach { item ->
                    GlassCard(
                        Modifier.fillMaxWidth(),
                        onClick = { nav.navigate(Routes.video(item.videoId, item.title, historyType)) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (item.thumb.isNotBlank()) {
                                AsyncImage(
                                    model = item.thumb,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(112.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp))
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.title, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                                SoftText(item.channel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoScreen(videoId: String, title: String, historyType: String, onBack: () -> Unit) {
    LaunchedEffect(videoId) {
        if (videoId.isNotBlank()) Graph.user.logHistory(historyType.ifBlank { "video" }, videoId, title.ifBlank { videoId })
    }
    ScreenFrame(stringResource(R.string.video_title), onBack) {
        if (videoId.isBlank()) {
            EmptyState(stringResource(R.string.video_missing))
        } else {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
                verticalArrangement = Arrangement.spacedBy(Dv.Gap)
            ) {
                YouTubePlayerBox(videoId)
                if (title.isNotBlank()) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = Dv.TextHi)
                }
            }
        }
    }
}
