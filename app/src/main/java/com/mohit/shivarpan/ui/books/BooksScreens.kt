package com.mohit.shivarpan.ui.books

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.BookCategories
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.rememberLoader
import com.mohit.shivarpan.data.Book
import com.mohit.shivarpan.data.HType
import com.mohit.shivarpan.ui.components.ChipRow
import com.mohit.shivarpan.ui.components.EmptyState
import com.mohit.shivarpan.ui.components.ErrorState
import com.mohit.shivarpan.ui.components.GlassCard
import com.mohit.shivarpan.ui.components.LoadView
import com.mohit.shivarpan.ui.components.LoadingSkeleton
import com.mohit.shivarpan.ui.components.ScreenFrame
import com.mohit.shivarpan.ui.components.SoftText
import com.mohit.shivarpan.ui.components.SymbolAvatar
import com.mohit.shivarpan.ui.nav.Routes
import com.mohit.shivarpan.ui.theme.Dv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun BooksScreen(nav: NavHostController, showBack: Boolean) {
    var category by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }
    val loader = rememberLoader(Unit) { Graph.content.books() }
    val back: (() -> Unit)? = if (showBack) fun() { nav.popBackStack() } else null

    ScreenFrame(stringResource(R.string.books_title), onBack = back, bottomInset = showBack) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                label = { Text(stringResource(R.string.books_search_hint)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = Dv.Gutter),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )
            ChipRow(
                items = listOf("all" to stringResource(R.string.all)) +
                    BookCategories.all.map { it.id to stringResource(it.name) },
                selected = category,
                onSelect = { category = it },
                modifier = Modifier.padding(vertical = 10.dp)
            )
            LoadView(loader) { books ->
                val q = query.trim()
                val shown = books.filter { b ->
                    (category == "all" || b.category == category) &&
                        (q.isEmpty() || b.title.contains(q, ignoreCase = true) || b.author.contains(q, ignoreCase = true))
                }
                // विशेष (Featured) किताबें ऊपर
                val sorted = shown.sortedByDescending { it.featured }
                if (sorted.isEmpty()) {
                    EmptyState(stringResource(if (books.isEmpty()) R.string.books_empty else R.string.books_none_match), symbol = "📚")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(Dv.Gutter),
                        verticalArrangement = Arrangement.spacedBy(Dv.Gap)
                    ) {
                        items(sorted, key = { it.id }) { b ->
                            GlassCard(
                                Modifier.fillMaxWidth(),
                                highlight = b.featured,
                                onClick = { nav.navigate(Routes.reader(b.id)) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    SymbolAvatar(b.coverUrl, "📖", 64.dp, round = false)
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            (if (b.featured) "⭐ " else "") + b.title,
                                            style = MaterialTheme.typography.titleMedium, color = Dv.TextHi,
                                            maxLines = 2, overflow = TextOverflow.Ellipsis
                                        )
                                        if (b.author.isNotBlank()) SoftText(b.author)
                                        val cat = BookCategories.all.firstOrNull { it.id == b.category }
                                        if (cat != null) {
                                            Text(stringResource(cat.name), style = MaterialTheme.typography.labelMedium, color = Dv.Cyan)
                                        }
                                        if (b.description.isNotBlank()) {
                                            Text(
                                                b.description, style = MaterialTheme.typography.bodySmall, color = Dv.TextLo,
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

@Composable
fun ReaderScreen(bookId: String, onBack: () -> Unit) {
    val loader = rememberLoader(bookId) { Graph.content.book(bookId) }
    val state = loader.state
    ScreenFrame(
        if (state is Load.Success && state.data != null) state.data.title else stringResource(R.string.books_title),
        onBack
    ) {
        LoadView(loader) { b: Book? ->
            if (b == null) EmptyState(stringResource(R.string.book_missing)) else ReaderBody(b)
        }
    }
}

@Composable
private fun ReaderBody(book: Book) {
    var progress by remember { mutableFloatStateOf(0f) }
    val fileLoader = rememberLoader(book.fileUrl) {
        if (book.fileUrl.isBlank()) error("no file")
        BookFiles.fetch(book.fileUrl) { progress = it }
    }

    LaunchedEffect(book.id) { Graph.user.logHistory(HType.READ, book.id, book.title) }

    when (val s = fileLoader.state) {
        is Load.Loading -> {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (progress > 0f && progress < 1f) {
                    CircularProgressIndicator(progress = { progress }, color = Dv.Cyan)
                } else {
                    CircularProgressIndicator(color = Dv.Cyan)
                }
                Text(
                    stringResource(R.string.book_downloading),
                    style = MaterialTheme.typography.bodyMedium, color = Dv.TextLo,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
        is Load.Failure -> ErrorState(s.message, fileLoader.retry)
        is Load.Success -> PdfPages(s.data)
    }
}

/** PDF के पन्ने: सिर्फ़ स्क्रीन पर दिखने वाले पन्ने बनते हैं, पूरी किताब memory में नहीं रहती। */
@Composable
private fun PdfPages(file: File) {
    val opened = remember(file) {
        runCatching { PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) }
    }
    val renderer = opened.getOrNull()
    if (renderer == null) {
        // टूटी/अधूरी फ़ाइल हटा देते हैं ताकि दोबारा खोलने पर नई डाउनलोड हो
        LaunchedEffect(file) { runCatching { file.delete() } }
        ErrorState(stringResource(R.string.pdf_open_failed), null)
        return
    }
    DisposableEffect(renderer) {
        onDispose { runCatching { renderer.close() } }
    }
    val lock = remember(renderer) { Mutex() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(renderer.pageCount, key = { it }) { index ->
                PdfPage(renderer, lock, index, widthPx)
            }
        }
    }
}

@Composable
private fun PdfPage(renderer: PdfRenderer, lock: Mutex, index: Int, widthPx: Int) {
    var bitmap by remember(index, widthPx) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(index, widthPx) {
        bitmap = try {
            withContext(Dispatchers.Default) {
                lock.withLock {
                    val page = renderer.openPage(index)
                    try {
                        val h = (widthPx.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(widthPx, h, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    } finally {
                        page.close()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.707f).background(Color(0x14FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Dv.Cyan, modifier = Modifier.padding(8.dp))
        }
    }
}
