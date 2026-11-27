package com.mohit.shivarpan.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.friendlyError
import com.mohit.shivarpan.notif.Topics
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.OmGlow
import com.mohit.shivarpan.ui.components.PrimaryButton
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.launch

/**
 * पहली बार: स्वागत -> "अपना आराध्य चुनें"। isChange = true हो तो Profile से सीधे आराध्य बदलने वाली स्क्रीन।
 */
@Composable
fun OnboardingScreen(isChange: Boolean, onBack: (() -> Unit)?, onDone: () -> Unit) {
    val session by Graph.session.collectAsState()
    var step by rememberSaveable { mutableIntStateOf(if (isChange) 1 else 0) }
    var selected by rememberSaveable { mutableStateOf(session.deityId) }
    var custom by rememberSaveable { mutableStateOf(session.customDeity) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ScreenFrame(title = if (step == 1) stringResource(R.string.pick_title) else "", onBack = if (step == 1) onBack else null) {
        if (step == 0) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OmGlow(size = 150.dp, fontSize = 68)
                Spacer(Modifier.height(20.dp))
                Text(
                    stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Dv.TextHi,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.welcome_sub),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Dv.TextLo,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                PrimaryButton(stringResource(R.string.next), onClick = { step = 1 })
            }
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = Dv.Gutter)) {
                Text(
                    stringResource(R.string.pick_sub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Dv.TextLo,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(Dv.Gap),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    items(AaradhyaList.all, key = { it.id }) { a ->
                        GlassCard(
                            Modifier.fillMaxWidth(),
                            onClick = { selected = a.id; error = null },
                            highlight = selected == a.id
                        ) {
                            Text(a.symbol, fontSize = 34.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                stringResource(a.name),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected == a.id) Dv.Gold else Dv.TextHi,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (selected == "other") {
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { custom = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.pick_other_name)) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
                if (error != null) {
                    Text(error.orEmpty(), color = Dv.Danger, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    stringResource(R.string.confirm),
                    enabled = selected.isNotBlank(),
                    loading = saving,
                    onClick = {
                        val uid = Graph.session.value.uid ?: return@PrimaryButton
                        saving = true
                        scope.launch {
                            runCatching { Graph.user.setDeity(uid, selected, custom.trim()) }
                                .onSuccess { Topics.sync(); onDone() }
                                .onFailure { error = friendlyError(it) }
                            saving = false
                        }
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
