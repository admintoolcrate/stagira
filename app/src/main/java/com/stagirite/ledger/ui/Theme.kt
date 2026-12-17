package com.stagirite.ledger.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.stagirite.ledger.R
import androidx.compose.ui.unit.sp

/** The handful of colours the app is drawn with, in one mode (docs/family-look.md, "Colour"). */
data class Tokens(
    val page: Long, val card: Long, val tint: Long, val ink: Long, val muted: Long,
    val line: Long, val hairline: Long, val raised: Long, val high: Long, val lowest: Long,
    /** The accent: the main button, the chosen tab, switches that are on, filled ticks, a milestone. */
    val brand: Long = ink,
    /** Text and icons on [brand]: always the page colour. */
    val onBrand: Long = page,
    /** The empty ticks of a tick bar, an empty progress bar. */
    val off: Long = hairline,
    /** The edge of a button, field, chip or choice: 3:1 against the page (docs/family-look.md). */
    val outline: Long = line,
)

/**
 * The accent themes, the same five in every ToolCrate app (docs/family-look.md, "Accent themes"):
 * black and white, with one quiet accent the person chooses. Mono, the ink itself, until they do.
 */
enum class Tone(val label: String, val blurb: String, val light: Tokens, val dark: Tokens) {
    Mono("Mono", "Black and white.", white(0xFF111111, 0xFFE7E7E7), black(0xFFEDEDED, 0xFF262626)),
    Slate("Slate", "A quiet blue-grey.", white(0xFF3D5A73, 0xFFECEEF1), black(0xFF9FB3C6, 0xFF191D20)),
    Sage("Sage", "A quiet green.", white(0xFF4C6A55, 0xFFEDF0EE), black(0xFFA5BFAB, 0xFF1A1F1B)),
    Dusk("Dusk", "A quiet violet.", white(0xFF5A5675, 0xFFEEEEF1), black(0xFFB4B0CC, 0xFF1D1C21)),
    Tide("Tide", "A quiet sea green.", white(0xFF2E6A6C, 0xFFEAF0F0), black(0xFF8EC3C2, 0xFF171F1F)),
    ;

    /** Black mode is the dark one; pages are always true black. */
    val black: Tokens get() = dark

    companion object {
        val Default = Mono

        /** The saved name, or Mono: older names (Stagira's wine and gold, the old accents) give Mono. */
        fun of(name: String?): Tone = entries.firstOrNull { it.name == name } ?: Default
    }
}

internal fun colorsFor(tone: Tone, dark: Boolean, black: Boolean = false) = (if (black) tone.black else if (dark) tone.dark else tone.light).let { t ->
    val c = { v: Long -> Color(v) }
    val base = if (dark || black) darkColorScheme() else lightColorScheme()
    base.copy(
        primary = c(t.brand), onPrimary = c(t.onBrand),
        primaryContainer = c(t.tint), onPrimaryContainer = c(t.ink),
        // Material roles as the family sets them: secondary is the ink.
        secondary = c(t.ink), onSecondary = c(t.page),
        // The soft tint for selected and kept.
        secondaryContainer = c(t.tint), onSecondaryContainer = c(t.ink),
        // A milestone is the accent too: there is no third colour.
        tertiary = c(t.brand), onTertiary = c(t.onBrand),
        background = c(t.page), onBackground = c(t.ink),
        surface = c(t.page), onSurface = c(t.ink),
        surfaceVariant = c(t.raised), onSurfaceVariant = c(t.muted),
        surfaceContainerLowest = c(t.lowest), surfaceContainerLow = c(t.card),
        surfaceContainer = c(t.page), surfaceContainerHigh = c(t.high), surfaceContainerHighest = c(t.raised),
        surfaceTint = c(t.page),
        outline = c(t.outline), outlineVariant = c(t.hairline),
        // No alarm red (docs/family-look.md): errors are said in words, in ink.
        error = c(t.ink), onError = c(t.page), errorContainer = c(t.tint), onErrorContainer = c(t.ink),
    )
}

/** The `off` colour of the theme being drawn: the empty ticks of a tick bar. */
val LocalOff = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFFEBEBEB) }

/** Geist or Geist Mono at one weight, picked from the font's variable weight axis. */
@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, weight: FontWeight) = Font(
    res,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Geist (SIL Open Font License) for everything but figures and the emoji icons. */
val Geist = FontFamily(
    variable(R.font.geist, FontWeight.Light),
    variable(R.font.geist, FontWeight.Normal),
    variable(R.font.geist, FontWeight.Medium),
    variable(R.font.geist, FontWeight.SemiBold),
)

/** Geist Mono (SIL Open Font License) for counts, figures and short lower-case metadata. */
val GeistMono = FontFamily(
    variable(R.font.geist_mono, FontWeight.Normal),
    variable(R.font.geist_mono, FontWeight.Medium),
)

/**
 * The type scale. Interface text uses Material's roles below; the serif sizes
 * live here so every screen draws from the same few.
 */
object LedgerType {
    /** Counts line up in columns and don't jiggle as they roll. */
    private const val FIGURES = "tnum"

    private fun mono(size: Int, line: Int = size) = TextStyle(
        fontFamily = GeistMono, fontWeight = FontWeight.Medium, fontSize = size.sp, lineHeight = line.sp,
        letterSpacing = (-0.04).em, fontFeatureSettings = FIGURES,
    )

    /** The goal page's count. */
    val hero = mono(64)
    /** A count in a list row. */
    val count = mono(30, 34)
    /** The wordmark. */
    val name = TextStyle(fontFamily = Geist, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 36.sp, letterSpacing = (-0.035).em)
    /** A passage from Aristotle. */
    val passage = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Light, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = (-0.01).em)
    /** A screen's title. */
    val title = TextStyle(fontFamily = Geist, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-0.025).em)
    /** A headline figure in a summary: days kept, a week's tally. */
    val figure = mono(30, 34)
    /** Short lower-case metadata: "sat 14 nov", "11 of 75 days", a version. */
    val meta = TextStyle(fontFamily = GeistMono, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = FIGURES)
    /** The name in the header row. */
    val headerName = TextStyle(fontFamily = Geist, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em)
}

/**
 * Scales big display type with the system text size only up to [max]×, so a
 * 96sp count doesn't swamp the screen at the largest settings. Body text is
 * left to scale fully.
 */
@Composable
fun TextStyle.capped(max: Float = 1.25f): TextStyle {
    val scale = LocalDensity.current.fontScale
    if (scale <= max) return this
    val k = max / scale
    return copy(
        fontSize = fontSize * k,
        lineHeight = if (lineHeight.isSp) lineHeight * k else lineHeight,
    )
}

/**
 * On tablets, foldables and phones turned sideways, screens keep a readable
 * width in the middle instead of stretching edge to edge.
 */
val MAX_CONTENT_WIDTH = 640.dp

/** Centres a screen and caps its width at [MAX_CONTENT_WIDTH], over the page colour. */
@Composable
fun Modifier.readableWidth(): Modifier = this
    .fillMaxSize()
    .background(MaterialTheme.colorScheme.background)
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = MAX_CONTENT_WIDTH)

/** Spacing in steps of 4dp; layouts use these rather than one-off values. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

private fun geist(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = Geist, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
    letterSpacing = tracking.em, fontFeatureSettings = "tnum",
)

/** The family's type scale (docs/family-look.md, "Type"). */
private val LedgerTypography = Typography(
    displayLarge = geist(36, 36, FontWeight.SemiBold, -0.035),
    displayMedium = geist(36, 36, FontWeight.SemiBold, -0.035),
    displaySmall = geist(36, 36, FontWeight.SemiBold, -0.035),
    headlineLarge = geist(28, 32, FontWeight.SemiBold, -0.025),
    headlineMedium = geist(28, 32, FontWeight.SemiBold, -0.025),
    headlineSmall = geist(24, 28, FontWeight.SemiBold, -0.025),
    titleLarge = geist(16, 22, FontWeight.Medium, -0.01),
    titleMedium = geist(16, 22, FontWeight.Medium, -0.01),
    titleSmall = geist(16, 22, FontWeight.Medium, -0.01),
    bodyLarge = geist(16, 24, FontWeight.Normal),
    bodyMedium = geist(14, 20, FontWeight.Normal),
    bodySmall = geist(14, 20, FontWeight.Normal),
    labelLarge = geist(13, 18, FontWeight.Medium),
    labelMedium = geist(13, 18, FontWeight.Medium),
    labelSmall = geist(13, 18, FontWeight.Medium),
)

/** Family shapes: 4 dp chips and ticks, 10 dp buttons and fields, 14 dp cards, 20 dp sheets. */
val LedgerShapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
)

@Composable
fun LedgerTheme(dark: Boolean, tone: Tone = Tone.Default, black: Boolean = false, content: @Composable () -> Unit) {
    val t = if (black) tone.black else if (dark) tone.dark else tone.light
    androidx.compose.runtime.CompositionLocalProvider(LocalOff provides Color(t.off)) {
        MaterialTheme(
            colorScheme = animated(colorsFor(tone, dark, black)),
            typography = LedgerTypography,
            shapes = LedgerShapes,
            content = content,
        )
    }
}

/** Changing palette (or day to night) fades the colours across rather than snapping. */
@Composable
private fun animated(target: androidx.compose.material3.ColorScheme): androidx.compose.material3.ColorScheme {
    @Composable
    fun Color.eased(): Color = androidx.compose.animation.animateColorAsState(
        this, androidx.compose.animation.core.tween(150), label = "theme",
    ).value
    return target.copy(
        primary = target.primary.eased(), onPrimary = target.onPrimary.eased(),
        secondary = target.secondary.eased(),
        secondaryContainer = target.secondaryContainer.eased(), onSecondaryContainer = target.onSecondaryContainer.eased(),
        tertiary = target.tertiary.eased(),
        background = target.background.eased(), onBackground = target.onBackground.eased(),
        surface = target.surface.eased(), onSurface = target.onSurface.eased(),
        surfaceVariant = target.surfaceVariant.eased(), onSurfaceVariant = target.onSurfaceVariant.eased(),
        surfaceContainerLow = target.surfaceContainerLow.eased(), surfaceContainer = target.surfaceContainer.eased(),
        surfaceContainerHigh = target.surfaceContainerHigh.eased(), surfaceContainerHighest = target.surfaceContainerHighest.eased(),
        outline = target.outline.eased(), outlineVariant = target.outlineVariant.eased(),
    )
}
