package com.mohit.shivarpan.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.data.LoginResult
import com.mohit.shivarpan.notif.Topics
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.OmGlow
import com.mohit.shivarpan.ui.components.PrimaryButton
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onSuccess: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val wrong = stringResource(R.string.login_wrong)
    val offline = stringResource(R.string.err_offline)
    val tooMany = stringResource(R.string.login_too_many)
    val generic = stringResource(R.string.err_generic)

    fun submit() {
        if (loading) return
        if (password.isBlank()) {
            error = wrong
            return
        }
        loading = true
        error = null
        scope.launch {
            when (val r = Graph.auth.signIn(password)) {
                LoginResult.Ok -> {
                    Topics.sync()
                    onSuccess()
                }
                LoginResult.WrongPassword -> error = wrong
                LoginResult.Offline -> error = offline
                LoginResult.TooMany -> error = tooMany
                is LoginResult.Error -> error = generic
            }
            loading = false
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Dv.Navy, Dv.NavyMid, Dv.Navy)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OmGlow(size = 140.dp, fontSize = 64)
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Dv.TextHi
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Dv.TextLo,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            GlassCard(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = error != null,
                    label = { Text(stringResource(R.string.login_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = Dv.Cyan) },
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = Dv.TextLo
                            )
                        }
                    },
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { submit() })
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error.orEmpty(), color = Dv.Danger, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.login_button), onClick = { submit() }, loading = loading)
            }
        }
    }
}

/** google-services.json के बिना बने APK में यही स्क्रीन खुलती है; ऐप बंद नहीं होता, बस साफ़ बताता है कि क्या करना है। */
@Composable
fun SetupIncompleteScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Dv.Navy, Dv.NavyMid, Dv.Navy)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("⚙️", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.setup_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Dv.TextHi,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.setup_body), style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi)
            }
        }
    }
}
