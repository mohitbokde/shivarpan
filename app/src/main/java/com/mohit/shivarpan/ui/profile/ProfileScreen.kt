package com.mohit.shivarpan.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.BuildConfig
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Cities
import com.mohit.shivarpan.core.Creator
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.notif.Topics
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.SymbolAvatar
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv

private enum class Dialog { NONE, PRIVACY, ABOUT, LOGOUT }

@Composable
fun ProfileScreen(nav: NavHostController) {
    val session by Graph.session.collectAsState()
    val aaradhya = AaradhyaList.byId(session.deityId)
    var dialog by remember { mutableStateOf(Dialog.NONE) }
    var daily by remember { mutableStateOf(Graph.prefs.notifDaily) }
    var festival by remember { mutableStateOf(Graph.prefs.notifFestival) }
    var general by remember { mutableStateOf(Graph.prefs.notifGeneral) }
    var city by remember { mutableStateOf(Graph.prefs.cityId) }

    ScreenFrame(stringResource(R.string.profile_title), bottomInset = false) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
            verticalArrangement = Arrangement.spacedBy(Dv.Gap)
        ) {
            // ---- मौजूदा आराध्य ----
            GlassCard(Modifier.fillMaxWidth(), highlight = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    SymbolAvatar("", aaradhya.symbol, 60.dp)
                    Column {
                        SoftText(stringResource(R.string.current_aaradhya))
                        val name = if (aaradhya.id == "other" && session.customDeity.isNotBlank()) session.customDeity else stringResource(aaradhya.name)
                        Text(name, style = MaterialTheme.typography.titleLarge, color = Dv.TextHi)
                    }
                }
                Spacer(Modifier.height(12.dp))
                GhostButton(stringResource(R.string.change_aaradhya), { nav.navigate(Routes.CHANGE_DEITY) })
            }

            if (session.isAdmin) {
                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.ADMIN) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = Dv.Gold)
                        Column {
                            Text(stringResource(R.string.admin_panel), style = MaterialTheme.typography.titleMedium, color = Dv.Gold)
                            SoftText(stringResource(R.string.admin_panel_sub))
                        }
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.history()) }) {
                Text(stringResource(R.string.history_title), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                SoftText(stringResource(R.string.history_sub))
            }

            // ---- Notification सेटिंग ----
            SectionTitle(stringResource(R.string.notif_settings))
            GlassCard(Modifier.fillMaxWidth()) {
                SwitchRow(stringResource(R.string.notif_daily), daily) {
                    daily = it; Graph.prefs.notifDaily = it; Topics.sync()
                }
                SwitchRow(stringResource(R.string.notif_festival), festival) {
                    festival = it; Graph.prefs.notifFestival = it; Topics.sync()
                }
                SwitchRow(stringResource(R.string.notif_general), general) {
                    general = it; Graph.prefs.notifGeneral = it; Topics.sync()
                }
            }

            // ---- ऐप सेटिंग ----
            SectionTitle(stringResource(R.string.app_settings))
            GlassCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.city_label), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                SoftText(stringResource(R.string.city_sub))
                Spacer(Modifier.height(8.dp))
            }
            ChipRow(
                items = Cities.all.map { it.id to it.name },
                selected = city,
                onSelect = { city = it; Graph.prefs.cityId = it }
            )
            GlassCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.theme_label), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                SoftText(stringResource(R.string.theme_value))
            }

            // ---- जानकारी ----
            GlassCard(Modifier.fillMaxWidth(), onClick = { dialog = Dialog.PRIVACY }) {
                Text(stringResource(R.string.privacy), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
            }
            GlassCard(Modifier.fillMaxWidth(), onClick = { dialog = Dialog.ABOUT }) {
                Text(stringResource(R.string.about), style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                SoftText(stringResource(R.string.app_info, BuildConfig.VERSION_NAME))
            }
            GhostButton(stringResource(R.string.logout), { dialog = Dialog.LOGOUT }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(
                Creator.CREDIT,
                style = MaterialTheme.typography.bodySmall,
                color = Dv.TextLo,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    when (dialog) {
        Dialog.PRIVACY -> InfoDialog(stringResource(R.string.privacy), stringResource(R.string.privacy_body)) { dialog = Dialog.NONE }
        Dialog.ABOUT -> InfoDialog(
            stringResource(R.string.about),
            stringResource(R.string.about_body, BuildConfig.VERSION_NAME) + "\n\n" + Creator.CREDIT
        ) { dialog = Dialog.NONE }
        Dialog.LOGOUT -> AlertDialog(
            onDismissRequest = { dialog = Dialog.NONE },
            containerColor = Dv.Surface,
            title = { Text(stringResource(R.string.logout), color = Dv.TextHi) },
            text = { Text(stringResource(R.string.logout_confirm), color = Dv.TextLo) },
            confirmButton = {
                TextButton(onClick = {
                    dialog = Dialog.NONE
                    Graph.auth.signOut()
                    Topics.sync()
                    nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }) { Text(stringResource(R.string.logout), color = Dv.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { dialog = Dialog.NONE }) { Text(stringResource(R.string.cancel), color = Dv.Cyan) }
            }
        )
        Dialog.NONE -> Unit
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Dv.Royal, checkedThumbColor = Dv.Cyan)
        )
    }
}

@Composable
private fun InfoDialog(title: String, body: String, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Dv.Surface,
        title = { Text(title, color = Dv.TextHi) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(body, color = Dv.TextLo, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.ok), color = Dv.Cyan) } }
    )
}
