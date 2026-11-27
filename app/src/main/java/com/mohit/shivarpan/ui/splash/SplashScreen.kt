package com.mohit.shivarpan.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Creator
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Session
import com.mohit.shivarpan.ui.components.OmGlow
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(1000)) }
        val start = System.currentTimeMillis()
        if (Graph.firebaseReady) {
            runCatching { Graph.auth.refreshSession() }
                .onFailure { Graph.session.value = Session(loaded = true) }
        } else {
            Graph.session.value = Session(loaded = true)
        }
        val left = 2200L - (System.currentTimeMillis() - start)
        if (left > 0) delay(left)
        onDone()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Dv.Navy, Dv.NavyMid, Dv.Navy)))
    ) {
        Column(
            Modifier.fillMaxSize().alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OmGlow()
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, color = Dv.TextHi)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium, color = Dv.Cyan)
        }
        Text(
            Creator.CREDIT,
            style = MaterialTheme.typography.bodySmall,
            color = Dv.TextLo,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
                .alpha(alpha.value)
        )
    }
}
