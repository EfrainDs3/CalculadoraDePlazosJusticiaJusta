package com.thomaskuenneth.tkweek.procesal

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.thomaskuenneth.tkweek.R

@Composable
internal fun CompanyLogo(brandName: String, darkMode: Boolean, modifier: Modifier = Modifier) {
    val logo = painterResource(if (darkMode) R.drawable.algoritmia_logo_dark else R.drawable.algoritmia_logo_light)
    Image(logo, contentDescription = brandName,
        modifier = modifier.aspectRatio(logo.intrinsicSize.width / logo.intrinsicSize.height))
}

internal object BrandIdentity {
    val Plum = Color(0xFF1E0B1A)
    val Gold = Color(0xFFFFD136)
    val Amber = Color(0xFFFFE550)
    val Coral = Color(0xFFFE7A65)
    private val Ivory = Color(0xFFFBF7F2)
    private val Purple = Color(0xFFA400A6)
    private val Plum700 = Color(0xFF2E1429)
    private val Mauve = Color(0xFF6B5566)
    private val PaleMauve = Color(0xFFC9B5C4)
    private val Line = Color(0xFFE9DFE6)
    private val DarkLine = Color(0xFF5E4257)

    val light = lightColorScheme(
        primary = Purple, onPrimary = Color.White,
        primaryContainer = Line, onPrimaryContainer = Plum,
        secondary = Plum, onSecondary = Ivory,
        secondaryContainer = Line, onSecondaryContainer = Plum,
        tertiary = Purple, onTertiary = Color.White,
        tertiaryContainer = Plum, onTertiaryContainer = Ivory,
        background = Ivory, onBackground = Plum,
        surface = Color.White, onSurface = Plum,
        surfaceVariant = Line, onSurfaceVariant = Mauve,
        surfaceContainerLowest = Color.White, surfaceContainerLow = Ivory,
        surfaceContainer = Ivory, surfaceContainerHigh = Line, surfaceContainerHighest = Ivory,
        outline = Mauve, outlineVariant = Line,
        error = Color(0xFFA22F29), onError = Color.White,
        errorContainer = Color(0xFFFFDAD3), onErrorContainer = Color(0xFF5C1913)
    )
    val dark = darkColorScheme(
        primary = Gold, onPrimary = Plum,
        primaryContainer = Color(0xFF493711), onPrimaryContainer = Gold,
        secondary = PaleMauve, onSecondary = Plum,
        secondaryContainer = DarkLine, onSecondaryContainer = Ivory,
        tertiary = Coral, onTertiary = Plum,
        tertiaryContainer = Plum700, onTertiaryContainer = Ivory,
        background = Plum, onBackground = Ivory,
        surface = Plum700, onSurface = Ivory,
        surfaceVariant = Color(0xFF402337), onSurfaceVariant = PaleMauve,
        surfaceContainerLowest = Plum, surfaceContainerLow = Plum700,
        surfaceContainer = Plum700, surfaceContainerHigh = Color(0xFF392032),
        surfaceContainerHighest = Color(0xFF44283D),
        outline = PaleMauve, outlineVariant = DarkLine,
        error = Coral, onError = Plum,
        errorContainer = Color(0xFF702D2A), onErrorContainer = Color(0xFFFFE3DD)
    )

    private val headings = FontFamily(Font(R.font.fraunces_600, FontWeight.SemiBold))
    private val body = FontFamily(
        Font(R.font.manrope_400), Font(R.font.manrope_600, FontWeight.SemiBold),
        Font(R.font.manrope_700, FontWeight.Bold)
    )
    val data = FontFamily(Font(R.font.jetbrains_mono_500, FontWeight.Medium))
    val typography = Typography().let { base ->
        base.copy(
            headlineMedium = base.headlineMedium.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
            headlineSmall = base.headlineSmall.copy(fontFamily = headings, fontWeight = FontWeight.SemiBold),
            headlineLarge = base.headlineLarge.copy(fontFamily = data, fontWeight = FontWeight.Medium),
            titleLarge = base.titleLarge.copy(fontFamily = body),
            titleMedium = base.titleMedium.copy(fontFamily = body),
            titleSmall = base.titleSmall.copy(fontFamily = body),
            bodyLarge = base.bodyLarge.copy(fontFamily = body),
            bodyMedium = base.bodyMedium.copy(fontFamily = body),
            bodySmall = base.bodySmall.copy(fontFamily = body),
            labelLarge = base.labelLarge.copy(fontFamily = body),
            labelMedium = base.labelMedium.copy(fontFamily = body),
            labelSmall = base.labelSmall.copy(fontFamily = data)
        )
    }
}
