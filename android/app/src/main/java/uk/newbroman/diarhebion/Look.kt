package uk.newbroman.diarhebion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The colours. Every text on its background is at least 4.5 to 1 (WCAG AA). */
@Immutable
class Inks(
    val paper: Color, val card: Color, val card2: Color, val ink: Color, val soft: Color, val line: Color,
    val brand: Color, val brandText: Color, val red: Color, val blue: Color
) {
    val gold = Color(0xFFD49A2B)
    val onGold = Color(0xFF2E1E04)
}

private val Light = Inks(
    Color(0xFFF3ECDA), Color(0xFFFFFAF0), Color(0xFFE9DCBE), Color(0xFF221A12), Color(0xFF5F4E39), Color(0xFF221A12),
    Color(0xFF1F6F5C), Color(0xFF15493D), Color(0xFFA31F28), Color(0xFF35618F)
)
private val Dark = Inks(
    Color(0xFF16201C), Color(0xFF1F2C27), Color(0xFF26362F), Color(0xFFF3ECDA), Color(0xFFC3B99F), Color(0xFF6F7F74),
    Color(0xFF247764), Color(0xFF8FD6C2), Color(0xFFB8323B), Color(0xFF3F6F9F)
)

val LocalInks = staticCompositionLocalOf { Light }
val LocalTexts = staticCompositionLocalOf<Texts> { error("no texts") }
val inks @Composable get() = LocalInks.current
val texts @Composable get() = LocalTexts.current

/** For headings and buttons. What it lacks (Cyrillic, Chinese, Japanese) comes from the phone. */
val Fraunces = FontFamily(
    Font(R.font.fraunces_600, FontWeight.SemiBold), Font(R.font.fraunces_700, FontWeight.Bold), Font(R.font.fraunces_900, FontWeight.Black)
)
val Newsreader = FontFamily(
    Font(R.font.newsreader_400), Font(R.font.newsreader_500, FontWeight.Medium), Font(R.font.newsreader_600, FontWeight.SemiBold),
    Font(R.font.newsreader_italic_400, FontWeight.Normal, FontStyle.Italic)
)

object Type {
    val body = TextStyle(fontFamily = Newsreader, fontSize = 17.sp, lineHeight = 24.sp)
    val meaning = body.copy(fontSize = 18.5.sp, fontWeight = FontWeight.Medium)
    val small = body.copy(fontSize = 15.5.sp, lineHeight = 21.sp)
    val welsh = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 25.sp, lineHeight = 30.sp)
    val button = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp)
    val heading = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp)
    val note = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 17.5.sp, lineHeight = 23.sp)
    val big = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.Black, fontSize = 48.sp, lineHeight = 54.sp)
}

@Composable
fun Look(texts: Texts, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val inks = if (dark) Dark else Light
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        scheme.copy(
            primary = inks.brand, onPrimary = Color.White, surface = inks.paper, onSurface = inks.ink,
            onSurfaceVariant = inks.soft, outline = inks.line, background = inks.paper, onBackground = inks.ink
        )
    ) {
        CompositionLocalProvider(LocalInks provides inks, LocalTexts provides texts, LocalContentColor provides inks.ink, content = content)
    }
}

/** Welsh words, which a screen reader then says in Welsh. */
fun welsh(s: String): AnnotatedString = tongue(s, "cy")
/** How to say a proverb, spelled for readers of the app's language, or else for English readers. */
fun guide(p: Proverb, texts: Texts, i: Int): AnnotatedString =
    texts.meanings[i].say?.let { tongue(it, texts.code) } ?: tongue(p.say, "en")
private fun tongue(s: String, code: String) = buildAnnotatedString { withStyle(SpanStyle(localeList = LocaleList(code))) { append(s) } }

@Composable
fun Say(
    text: String, modifier: Modifier = Modifier, style: TextStyle = Type.body, color: Color = Color.Unspecified, align: TextAlign? = null
) = Say(AnnotatedString(text), modifier, style, color, align)

@Composable
fun Say(
    text: AnnotatedString, modifier: Modifier = Modifier, style: TextStyle = Type.body, color: Color = Color.Unspecified, align: TextAlign? = null
) = Text(
    text, modifier, style = style.copy(localeList = LocaleList(texts.code)), color = color, textAlign = align
)

/** Words that lean, except in Japanese and Chinese, which have no such letters. */
@Composable
fun Aside(text: String, modifier: Modifier = Modifier, style: TextStyle = Type.body, align: TextAlign? = null) {
    val upright = texts.code == "ja" || texts.code == "zh-Hans"
    Say(text, modifier, style.copy(fontStyle = if (upright) FontStyle.Normal else FontStyle.Italic), inks.soft, align)
}

enum class Kind { PLAIN, GO, SOUND, RIGHT, WRONG, WORD }

/** Every button: at least 48 dp high, with the border of the app. */
@Composable
fun Press(
    onClick: () -> Unit, modifier: Modifier = Modifier, kind: Kind = Kind.PLAIN, enabled: Boolean = true, dim: Boolean = true,
    shape: Shape = RoundedCornerShape(12.dp), padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    minWidth: Dp = 48.dp, align: Alignment = Alignment.Center, content: @Composable BoxScope.() -> Unit
) {
    val c = inks
    val (fill, ink) = when (kind) {
        Kind.PLAIN -> c.card to c.ink
        Kind.GO, Kind.RIGHT -> c.brand to Color.White
        Kind.SOUND -> c.gold to c.onGold
        Kind.WRONG -> c.red to Color.White
        Kind.WORD -> c.blue to Color.White
    }
    Surface(
        onClick = onClick, enabled = enabled, shape = shape, color = fill, contentColor = ink, border = BorderStroke(2.dp, c.line),
        modifier = modifier.alpha(if (enabled || !dim) 1f else .5f).semantics { role = Role.Button }
    ) {
        Box(Modifier.defaultMinSize(minWidth, 48.dp).padding(padding), contentAlignment = align, propagateMinConstraints = false, content = content)
    }
}

@Composable
fun Press(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: Kind = Kind.PLAIN, enabled: Boolean = true) =
    Press(onClick, modifier, kind, enabled) { Say(text, style = Type.button, align = TextAlign.Center) }

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.fillMaxWidth().background(inks.card, shape).border(2.dp, inks.line, shape).padding(18.dp, 20.dp), content = content
    )
}

/** A line whose changes a screen reader tells. */
@Composable
fun Note(text: String, modifier: Modifier = Modifier) = Say(
    text, modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, Type.note, align = TextAlign.Center
)
