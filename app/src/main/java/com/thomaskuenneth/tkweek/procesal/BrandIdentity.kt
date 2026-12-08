package com.thomaskuenneth.tkweek.procesal

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/** Original client artwork is rendered without its transparent outer padding. */
@Composable
fun CompanyLogo(brandName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val logo = remember(context) {
        context.assets.open("justicia-justa-logo.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }
    Canvas(modifier.aspectRatio(836f / 208f).semantics {
        contentDescription = "$brandName · Abogados Penalistas"
    }) {
        drawImage(logo, srcOffset = IntOffset(119, 441), srcSize = IntSize(836, 208),
            dstSize = IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.High)
    }
}

object BrandIdentity {
    val Turquoise = Color(0xFF00B4B1)
    val Ink = Color(0xFF203137)
    val PaleTurquoise = Color(0xFFEAF7F7)
    val scheme = lightColorScheme(
        primary = Color(0xFF007D80), onPrimary = Color.White,
        primaryContainer = PaleTurquoise, onPrimaryContainer = Color(0xFF004F53),
        secondary = Color(0xFF006C70), onSecondary = Color.White,
        secondaryContainer = Color(0xFFD9F1F1), onSecondaryContainer = Color(0xFF004F53),
        background = Color(0xFFF4F8F9), onBackground = Ink,
        surface = Color.White, onSurface = Ink,
        surfaceVariant = Color(0xFFEDF3F4), onSurfaceVariant = Color(0xFF52646B),
        outline = Color(0xFF71858B), outlineVariant = Color(0xFFD7E3E6),
        surfaceContainer = Color(0xFFEDF3F4), surfaceContainerLow = Color.White,
        surfaceContainerHighest = Color(0xFFE6EFF0)
    )
}
