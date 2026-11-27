package com.mohit.shivarpan.ui.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.HindiDate
import com.mohit.shivarpan.core.friendlyError
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.AdminSchema
import com.mohit.shivarpan.data.CollectionDef
import com.mohit.shivarpan.data.FieldDef
import com.mohit.shivarpan.data.FieldType
import com.mohit.shivarpan.data.QuizText
import com.mohit.shivarpan.ui.components.BodyText
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.GhostButton
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.PrimaryButton
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SectionTitle
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

// ============================ Admin का मुख्य पन्ना ============================

@Composable
fun AdminHomeScreen(nav: NavHostController) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    var seeding by remember { mutableStateOf(false) }
    val collections = AdminSchema.collections()

    ScreenFrame(stringResource(R.string.admin_panel), onBack = { nav.popBackStack() }) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
            verticalArrangement = Arrangement.spacedBy(Dv.Gap)
        ) {
            GlassCard(Modifier.fillMaxWidth(), highlight = true, onClick = { nav.navigate(Routes.ADMIN_USERS) }) {
                Text(stringResource(R.string.admin_users), style = MaterialTheme.typography.titleMedium, color = Dv.Gold)
                SoftText(stringResource(R.string.admin_users_sub))
            }

            SectionTitle(stringResource(R.string.admin_content))
            collections.forEach { c ->
                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.adminList(c.path)) }) {
                    Text(c.title, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                }
            }

            SectionTitle(stringResource(R.string.admin_sample))
            GlassCard(Modifier.fillMaxWidth()) {
                BodyText(stringResource(R.string.admin_sample_body))
                Spacer(Modifier.height(12.dp))
                PrimaryButton(stringResource(R.string.admin_sample_button), loading = seeding, onClick = {
                    seeding = true
                    scope.launch {
                        val msg = runCatching { Graph.admin.seedSamples() }
                            .fold(
                                onSuccess = { Graph.str(R.string.admin_sample_done, it) },
                                onFailure = { friendlyError(it) }
                            )
                        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                        seeding = false
                    }
                })
            }

            SectionTitle(stringResource(R.string.admin_notify))
            GlassCard(Modifier.fillMaxWidth()) {
                BodyText(stringResource(R.string.admin_notify_body))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ============================ यूज़र और उनकी गतिविधि ============================

@Composable
fun AdminUsersScreen(nav: NavHostController) {
    val loader = rememberLoader(Unit) { Graph.admin.users() }
    ScreenFrame(stringResource(R.string.admin_users), onBack = { nav.popBackStack() }) {
        LoadView(loader) { users ->
            if (users.isEmpty()) {
                EmptyState(stringResource(R.string.admin_users_empty), symbol = "👤")
            } else {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(Dv.Gutter),
                    verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                ) {
                    users.sortedBy { it.label }.forEach { u ->
                        val name = u.label.ifBlank { u.uid.take(6) }
                        GlassCard(
                            Modifier.fillMaxWidth(),
                            onClick = { nav.navigate(Routes.history(u.uid, name)) }
                        ) {
                            Text(name, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi)
                            val deity = AaradhyaList.all.firstOrNull { it.id == u.deityId }
                            if (deity != null) SoftText(stringResource(R.string.admin_user_deity, stringResource(deity.name)))
                            if (u.lastLoginMillis > 0) {
                                val d = Instant.ofEpochMilli(u.lastLoginMillis).atZone(ZoneId.of("Asia/Kolkata")).toLocalDate()
                                SoftText(stringResource(R.string.admin_user_last, HindiDate.short(d)))
                            }
                            Text(stringResource(R.string.admin_user_open), style = MaterialTheme.typography.labelMedium, color = Dv.Cyan)
                        }
                    }
                }
            }
        }
    }
}

// ============================ किसी collection की सूची ============================

@Composable
fun AdminListScreen(path: String, nav: NavHostController) {
    val schema = AdminSchema.byPath(path)
    if (schema == null) {
        ScreenFrame(stringResource(R.string.admin_panel), onBack = { nav.popBackStack() }) {
            EmptyState(stringResource(R.string.admin_unknown))
        }
        return
    }
    val loader = rememberLoader(path) { Graph.admin.list(path) }
    val scope = rememberCoroutineScope()
    var toDelete by remember { mutableStateOf<String?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    ScreenFrame(schema.title, onBack = { nav.popBackStack() }) {
        Column(Modifier.fillMaxWidth().padding(Dv.Gutter), verticalArrangement = Arrangement.spacedBy(Dv.Gap)) {
            PrimaryButton(stringResource(R.string.admin_add), onClick = { nav.navigate(Routes.adminEdit(path)) })
            if (deleteError != null) Text(deleteError.orEmpty(), color = Dv.Danger, style = MaterialTheme.typography.bodyMedium)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                LoadView(loader) { rows ->
                    if (rows.isEmpty()) {
                        EmptyState(stringResource(R.string.admin_list_empty))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.sortedBy { it.first }.forEach { (docId, data) ->
                                val title = data[schema.titleKey]?.toString().orEmpty().ifBlank { docId }
                                val sub = schema.subtitleKey?.let { data[it]?.toString() }.orEmpty()
                                GlassCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.adminEdit(path, docId)) }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                title, style = MaterialTheme.typography.titleMedium, color = Dv.TextHi,
                                                maxLines = 2, overflow = TextOverflow.Ellipsis
                                            )
                                            if (sub.isNotBlank()) SoftText(sub)
                                        }
                                        IconButton(onClick = { toDelete = docId }) {
                                            Icon(Icons.Rounded.Delete, stringResource(R.string.delete), tint = Dv.Danger)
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

    val pending = toDelete
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            containerColor = Dv.Surface,
            title = { Text(stringResource(R.string.delete), color = Dv.TextHi) },
            text = { Text(stringResource(R.string.admin_delete_confirm), color = Dv.TextLo) },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    scope.launch {
                        runCatching { Graph.admin.delete(path, pending) }
                            .onSuccess { deleteError = null; loader.retry() }
                            .onFailure { deleteError = friendlyError(it) }
                    }
                }) { Text(stringResource(R.string.delete), color = Dv.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel), color = Dv.Cyan) }
            }
        )
    }
}

// ============================ जोड़ने / बदलने का फ़ॉर्म ============================

@Composable
fun AdminEditScreen(path: String, id: String?, nav: NavHostController) {
    val schema = AdminSchema.byPath(path)
    val title = schema?.title ?: stringResource(R.string.admin_panel)
    ScreenFrame(title, onBack = { nav.popBackStack() }) {
        if (schema == null) {
            EmptyState(stringResource(R.string.admin_unknown))
        } else {
            val loader = rememberLoader<Map<String, Any?>>(Pair(path, id)) {
                if (id == null) emptyMap() else Graph.admin.get(path, id) ?: emptyMap()
            }
            LoadView(loader) { initial -> EditForm(schema, id, initial, nav) }
        }
    }
}

private val DATE_KEY = Regex("^\\d{4}-\\d{2}-\\d{2}$")
private val SLUG = Regex("^[a-z0-9_-]+$")
private val VIDEO_ID_IN_URL = Regex("(?:v=|youtu\\.be/|embed/|shorts/)([A-Za-z0-9_-]{11})")
private val VIDEO_ID_RAW = Regex("^[A-Za-z0-9_-]{11}$")

private fun extractVideoId(raw: String): String? {
    val t = raw.trim()
    if (t.isEmpty()) return ""
    VIDEO_ID_IN_URL.find(t)?.let { return it.groupValues[1] }
    return if (VIDEO_ID_RAW.matches(t)) t else null
}

private fun initialValue(f: FieldDef, initial: Map<String, Any?>, id: String?): String = when {
    f.key == "slug" -> id.orEmpty()
    f.type == FieldType.QUESTIONS -> QuizText.format(initial["questions"])
    f.type == FieldType.BOOL -> ((initial[f.key] as? Boolean) ?: false).toString()
    f.type == FieldType.NUMBER -> (initial[f.key] as? Number)?.toLong()?.toString().orEmpty()
    f.type == FieldType.SELECT && initial[f.key] == null && f.required -> f.options.firstOrNull()?.value.orEmpty()
    else -> initial[f.key]?.toString().orEmpty()
}

@Composable
private fun EditForm(schema: CollectionDef, id: String?, initial: Map<String, Any?>, nav: NavHostController) {
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            schema.fields.forEach { put(it.key, initialValue(it, initial, id)) }
        }
    }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val isEditing = id != null

    val msgRequired = stringResource(R.string.admin_err_required)
    val msgDate = stringResource(R.string.admin_err_date)
    val msgSlug = stringResource(R.string.admin_err_slug)
    val msgVideo = stringResource(R.string.admin_err_video)
    val msgNumber = stringResource(R.string.admin_err_number)

    fun save() {
        // ---- जाँच ----
        for (f in schema.fields) {
            val v = values[f.key].orEmpty().trim()
            if (f.required && v.isEmpty()) { error = msgRequired.format(f.label); return }
            if (f.key == "dateKey" && !DATE_KEY.matches(v)) { error = msgDate; return }
            if (f.key == "slug" && !SLUG.matches(v)) { error = msgSlug; return }
            if (f.type == FieldType.VIDEO_ID && extractVideoId(v) == null) { error = msgVideo; return }
            if (f.type == FieldType.NUMBER && v.isNotEmpty() && v.toLongOrNull() == null) { error = msgNumber.format(f.label); return }
        }
        // ---- डेटा बनाना ----
        val data = mutableMapOf<String, Any?>()
        for (f in schema.fields) {
            if (f.key == "slug") continue
            val v = values[f.key].orEmpty().trim()
            when (f.type) {
                FieldType.BOOL -> data[f.key] = v.toBoolean()
                FieldType.NUMBER -> if (v.isNotEmpty()) data[f.key] = v.toLong()
                FieldType.VIDEO_ID -> data[f.key] = extractVideoId(v).orEmpty()
                FieldType.QUESTIONS -> {
                    val (list, problem) = QuizText.parse(values[f.key].orEmpty())
                    if (list == null) { error = problem; return }
                    data[f.key] = list
                }
                else -> data[f.key] = v
            }
        }
        val docId: String? = when {
            isEditing -> id
            schema.idKeys.isEmpty() -> null
            else -> schema.idKeys.joinToString("_") { values[it].orEmpty().trim() }
        }
        error = null
        saving = true
        scope.launch {
            runCatching { Graph.admin.save(schema.path, docId, data) }
                .onSuccess { nav.popBackStack() }
                .onFailure { error = friendlyError(it) }
            saving = false
        }
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).imePadding().padding(Dv.Gutter),
        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
    ) {
        schema.fields.forEach { f ->
            val locked = isEditing && f.key in (schema.idKeys.ifEmpty { emptyList() })
            val value = values[f.key].orEmpty()
            when (f.type) {
                FieldType.SELECT -> {
                    Text(f.label, style = MaterialTheme.typography.labelLarge, color = Dv.Cyan)
                    if (locked) {
                        Text(f.options.firstOrNull { it.value == value }?.label ?: value, color = Dv.TextHi)
                    } else {
                        ChipRow(
                            items = f.options.map { it.value to it.label },
                            selected = value,
                            onSelect = { values[f.key] = it },
                            modifier = Modifier.padding(horizontal = 0.dp)
                        )
                    }
                }
                FieldType.BOOL -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(f.label, color = Dv.TextHi, modifier = Modifier.weight(1f))
                    Switch(
                        checked = value.toBoolean(),
                        onCheckedChange = { values[f.key] = it.toString() },
                        colors = SwitchDefaults.colors(checkedTrackColor = Dv.Royal, checkedThumbColor = Dv.Cyan)
                    )
                }
                FieldType.IMAGE, FieldType.FILE -> UploadField(
                    field = f,
                    value = value,
                    onValue = { values[f.key] = it }
                )
                else -> {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { values[f.key] = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !locked,
                        label = { Text(f.label + if (f.required) " *" else "") },
                        singleLine = f.type == FieldType.TEXT || f.type == FieldType.NUMBER || f.type == FieldType.VIDEO_ID,
                        minLines = if (f.type == FieldType.MULTILINE) 3 else if (f.type == FieldType.QUESTIONS) 6 else 1,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (f.type == FieldType.NUMBER) KeyboardType.Number else KeyboardType.Text
                        ),
                        supportingText = {
                            val hint = if (f.type == FieldType.VIDEO_ID) stringResource(R.string.admin_video_hint) else f.hint
                            if (hint.isNotBlank()) Text(hint)
                        }
                    )
                }
            }
        }

        if (error != null) Text(error.orEmpty(), color = Dv.Danger, style = MaterialTheme.typography.bodyMedium)
        PrimaryButton(stringResource(R.string.save), loading = saving, onClick = { save() })
        Spacer(Modifier.height(24.dp))
    }
}

/** चित्र/PDF: लिंक हाथ से डालें, या फ़ोन से फ़ाइल चुनें; फ़ाइल Firebase Storage में चढ़कर लिंक अपने-आप भर जाता है। */
@Composable
private fun UploadField(field: FieldDef, value: String, onValue: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var progress by remember { mutableFloatStateOf(0f) }
    var uploading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val isImage = field.type == FieldType.IMAGE

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            uploading = true
            err = null
            progress = 0f
            scope.launch {
                runCatching { Graph.admin.upload(uri, if (isImage) "images" else "books") { progress = it } }
                    .onSuccess { onValue(it) }
                    .onFailure { err = friendlyError(it) }
                uploading = false
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(field.label + if (field.required) " *" else "") },
            supportingText = { Text(stringResource(R.string.admin_upload_hint)) }
        )
        GhostButton(
            stringResource(if (isImage) R.string.admin_pick_image else R.string.admin_pick_pdf),
            onClick = { if (!uploading) picker.launch(if (isImage) "image/*" else "application/pdf") }
        )
        if (uploading) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Dv.Cyan)
        }
        if (err != null) Text(err.orEmpty(), color = Dv.Danger, style = MaterialTheme.typography.bodyMedium)
    }
}
