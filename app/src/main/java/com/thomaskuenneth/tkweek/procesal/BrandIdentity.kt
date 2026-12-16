package com.thomaskuenneth.tkweek.procesal

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

internal val companyLogoOffset = IntOffset(119, 441)
internal val companyLogoSize = IntSize(836, 208)

/** Original client artwork is rendered without its transparent outer padding. */
@Composable
fun CompanyLogo(brandName: String, darkMode: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val logo = remember(context) {
        context.assets.open("justicia-justa-logo.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }
    Canvas(modifier.aspectRatio(companyLogoSize.width.toFloat() / companyLogoSize.height).semantics {
        contentDescription = "$brandName · Abogados Penalistas"
    }) {
        val outputSize = IntSize(size.width.toInt(), size.height.toInt())
        fun drawArtwork(tint: ColorFilter? = null) {
            drawImage(logo, srcOffset = companyLogoOffset, srcSize = companyLogoSize,
                dstSize = outputSize, filterQuality = FilterQuality.High, colorFilter = tint)
        }

        if (darkMode) {
            // The subtitle is isolated below the wordmark in the original PNG.
            val left = outputSize.width * (410 - companyLogoOffset.x) / companyLogoSize.width.toFloat()
            val top = outputSize.height * (555 - companyLogoOffset.y) / companyLogoSize.height.toFloat()
            val bottom = outputSize.height * (580 - companyLogoOffset.y) / companyLogoSize.height.toFloat()
            clipRect(left = left, top = top, bottom = bottom, clipOp = ClipOp.Difference) { drawArtwork() }
            clipRect(left = left, top = top, bottom = bottom) { drawArtwork(ColorFilter.tint(Color.White)) }
        } else {
            drawArtwork()
        }
    }
}

object BrandIdentity {
    val Turquoise = Color(0xFF00B4B1)
    val Ink = Color(0xFF203137)
    val PaleTurquoise = Color(0xFFEAF7F7)
    val light = lightColorScheme(
        primary = Color(0xFF007D80), onPrimary = Color.White,
        primaryContainer = PaleTurquoise, onPrimaryContainer = Color(0xFF004F53),
        secondary = Color(0xFF006C70), onSecondary = Color.White,
        secondaryContainer = Color(0xFFD9F1F1), onSecondaryContainer = Color(0xFF004F53),
        tertiaryContainer = Color(0xFF004F53), onTertiaryContainer = Color.White,
        background = Color(0xFFF4F8F9), onBackground = Ink,
        surface = Color.White, onSurface = Ink,
        surfaceVariant = Color(0xFFEDF3F4), onSurfaceVariant = Color(0xFF52646B),
        outline = Color(0xFF71858B), outlineVariant = Color(0xFFD7E3E6),
        surfaceContainer = Color(0xFFEDF3F4), surfaceContainerLow = Color.White,
        surfaceContainerHighest = Color(0xFFE6EFF0)
    )
    val dark = darkColorScheme(
        primary = Color(0xFF65DBD4), onPrimary = Color(0xFF003735),
        primaryContainer = Color(0xFF13524F), onPrimaryContainer = Color(0xFFB1F1EA),
        secondary = Color(0xFF9FD1CD), onSecondary = Color(0xFF103734),
        secondaryContainer = Color(0xFF284B49), onSecondaryContainer = Color(0xFFC0E8E3),
        tertiaryContainer = Color(0xFF124441), onTertiaryContainer = Color(0xFFDCF8F3),
        background = Color(0xFF101819), onBackground = Color(0xFFE1EBEB),
        surface = Color(0xFF192425), onSurface = Color(0xFFE1EBEB),
        surfaceVariant = Color(0xFF273435), onSurfaceVariant = Color(0xFFB6C7C7),
        surfaceContainerLow = Color(0xFF172122), surfaceContainer = Color(0xFF202D2E),
        surfaceContainerHigh = Color(0xFF263435), surfaceContainerHighest = Color(0xFF304041),
        outline = Color(0xFF809595), outlineVariant = Color(0xFF435758)
    )
}
