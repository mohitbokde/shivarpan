package com.mohit.shivarpan.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.mohit.shivarpan.R
import com.mohit.shivarpan.core.Load
import com.mohit.shivarpan.core.Loader
import com.mohit.shivarpan.ui.theme.Dv

/** दबाने पर हल्का सिकुड़ने वाला click। */
@Composable
fun Modifier.pressClick(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

/** पूरी स्क्रीन का ढाँचा: गहरा नीला background, ऊपर शीर्षक-पट्टी, वैकल्पिक वापस-बटन। */
@Composable
fun ScreenFrame(
    title: String,
    onBack: (() -> Unit)? = null,
    bottomInset: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Dv.Navy, Dv.NavyMid, Dv.Navy)))
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), tint = Dv.TextHi)
                    }
                } else {
                    Spacer(Modifier.size(12.dp))
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Dv.TextHi,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                actions()
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(if (bottomInset) Modifier.navigationBarsPadding() else Modifier),
                content = content
            )
        }
    }
}

/** काँच जैसा कार्ड: हल्की चमक वाली सीमा के साथ। */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(Dv.Radius)
    val borderBrush = if (highlight) {
        Brush.linearGradient(listOf(Dv.Gold, Dv.Gold.copy(alpha = 0.4f)))
    } else {
        Brush.linearGradient(listOf(Dv.Cyan.copy(alpha = 0.35f), Dv.Royal.copy(alpha = 0.12f)))
    }
    var m = modifier
        .clip(shape)
        .background(Brush.verticalGradient(listOf(Color(0x26FFFFFF), Color(0x0DFFFFFF))), shape)
        .border(BorderStroke(1.dp, borderBrush), shape)
    if (onClick != null) m = m.pressClick(onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val shape = RoundedCornerShape(Dv.RadiusSmall)
    Box(
        modifier
            .fillMaxWidth()
            .height(54.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Dv.Royal, Color(0xFF1E8BFF), Dv.Cyan)), shape)
            .pressClick(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.5.dp)
        } else {
            Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Dv.RadiusSmall)
    Box(
        modifier
            .height(46.dp)
            .clip(shape)
            .border(1.dp, Dv.Cyan.copy(alpha = 0.5f), shape)
            .pressClick(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = Dv.Cyan)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = Dv.Gold,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun BodyText(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = Dv.TextHi, modifier = modifier)
}

@Composable
fun SoftText(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = Dv.TextLo, modifier = modifier)
}

/** सुनहरा श्लोक-कार्ड */
@Composable
fun ShlokCard(shlok: String, meaning: String, modifier: Modifier = Modifier) {
    GlassCard(modifier.fillMaxWidth(), highlight = true) {
        Text(
            shlok,
            style = MaterialTheme.typography.titleLarge.copy(lineHeight = 34.sp),
            color = Dv.Gold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (meaning.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                meaning,
                style = MaterialTheme.typography.bodyMedium,
                color = Dv.TextLo,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** धीरे-धीरे चमकने वाला खाली डिब्बा (डेटा लोड होते समय)। */
@Composable
fun Shimmer(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val a by transition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "shimmerAlpha"
    )
    Box(
        modifier
            .clip(RoundedCornerShape(Dv.Radius))
            .background(Dv.Cyan.copy(alpha = a))
    )
}

@Composable
fun LoadingSkeleton(rows: Int = 4) {
    Column(Modifier.fillMaxWidth().padding(Dv.Gutter), verticalArrangement = Arrangement.spacedBy(Dv.Gap)) {
        repeat(rows) { Shimmer(Modifier.fillMaxWidth().height(84.dp)) }
    }
}

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier, symbol: String = "🪔") {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(symbol, fontSize = 44.sp)
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = Dv.TextLo,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorState(message: String, onRetry: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(Icons.Rounded.CloudOff, null, tint = Dv.Cyan, modifier = Modifier.size(44.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, color = Dv.TextLo, textAlign = TextAlign.Center)
        if (onRetry != null) {
            GhostButton(stringResource(R.string.retry), onRetry)
        }
    }
}

/** Loader की तीनों अवस्थाओं (लोड / गड़बड़ / सफल) को एक जगह सँभालता है। */
@Composable
fun <T> LoadView(loader: Loader<T>, rows: Int = 4, content: @Composable (T) -> Unit) {
    when (val s = loader.state) {
        is Load.Loading -> LoadingSkeleton(rows)
        is Load.Failure -> ErrorState(s.message, loader.retry)
        is Load.Success -> content(s.data)
    }
}

/** चित्र न मिले या ख़ाली हो तो प्रतीक-चिह्न (जैसे 🔱) वाला गोला दिखता है। */
@Composable
fun SymbolAvatar(imageUrl: String, symbol: String, size: Dp, modifier: Modifier = Modifier, round: Boolean = true) {
    val shape = if (round) CircleShape else RoundedCornerShape(Dv.RadiusSmall)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(Brush.radialGradient(listOf(Dv.Royal.copy(alpha = 0.55f), Dv.Surface)))
            .border(1.dp, Dv.Gold.copy(alpha = 0.6f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isBlank()) {
            Text(symbol, fontSize = (size.value * 0.46f).sp)
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** लंबे चित्र (मंदिर/कवर) के लिए चौड़ा चित्र; ख़ाली हो तो कुछ नहीं दिखता। */
@Composable
fun WideImage(url: String, modifier: Modifier = Modifier, height: Dp = 190.dp) {
    if (url.isBlank()) return
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(Dv.Radius))
    )
}

/** आराम से सरकने वाली चुनने योग्य पट्टी (श्रेणी/राशि/आराध्य चुनने के लिए)। */
@Composable
fun ChipRow(
    items: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier,
        contentPadding = PaddingValues(horizontal = Dv.Gutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.first }) { (id, label) ->
            val isOn = id == selected
            val shape = RoundedCornerShape(50)
            Box(
                Modifier
                    .clip(shape)
                    .background(if (isOn) Dv.Royal else Color(0x1AFFFFFF), shape)
                    .border(1.dp, if (isOn) Dv.Cyan else Color(0x2635D6FF), shape)
                    .pressClick { onSelect(id) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (isOn) Color.White else Dv.TextLo)
            }
        }
    }
}

/** ॐ के पीछे नीली-cyan चमक */
@Composable
fun OmGlow(modifier: Modifier = Modifier, size: Dp = 180.dp, fontSize: Int = 84) {
    val pulse = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) {
        pulse.animateTo(1f, tween(1400))
    }
    Box(
        modifier
            .size(size)
            .graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Dv.Cyan.copy(alpha = 0.35f), Dv.Royal.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(this.size.width / 2, this.size.height / 2),
                        radius = this.size.minDimension / 2
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text("ॐ", fontSize = fontSize.sp, color = Dv.Gold, fontWeight = FontWeight.Bold)
    }
}
