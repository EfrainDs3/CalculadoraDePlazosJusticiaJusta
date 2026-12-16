package com.thomaskuenneth.tkweek.procesal

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONArray

private data class LogoStroke(
    val measure: PathMeasure,
    val style: Stroke,
    val start: Float,
    val end: Float
)

@Composable
internal fun LogoTransition(brand: String, darkMode: Boolean, status: String? = null, onFinished: () -> Unit) {
    val context = LocalContext.current
    val progress = remember { Animatable(0f) }
    val finish = rememberUpdatedState(onFinished)
    val strokes = remember(context) {
        // The stroke guides use the original PNG coordinates, just like the web animation.
        val data = JSONArray(context.assets.open("justicia-logo-strokes.json").bufferedReader().use { it.readText() })
        List(data.length()) { index ->
            val guide = data.getJSONObject(index)
            val path = PathParser().parsePathString(guide.getString("d")).toPath()
            LogoStroke(
                measure = PathMeasure().apply { setPath(path, forceClosed = false) },
                style = Stroke(guide.getDouble("width").toFloat(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                start = guide.getDouble("start").toFloat(),
                end = guide.getDouble("end").toFloat()
            )
        }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, keyframes {
            durationMillis = 1180
            1f at 1000
        })
        finish.value()
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp).testTag("logo_transition"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        CompanyLogo(brand, darkMode, Modifier.widthIn(max = 320.dp).fillMaxWidth()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithCache {
                val maskPaint = Paint().apply { blendMode = BlendMode.DstIn }
                val segment = Path()
                val bounds = Rect(Offset.Zero, size)
                val scaleX = size.width / companyLogoSize.width
                val scaleY = size.height / companyLogoSize.height
                onDrawWithContent {
                    val fraction = progress.value
                    drawContent()
                    if (fraction < 1f) {
                        drawIntoCanvas { canvas ->
                            // A single alpha mask reveals the union of all active strokes.
                            canvas.saveLayer(bounds, maskPaint)
                            withTransform({
                                scale(scaleX, scaleY, pivot = Offset.Zero)
                                translate(-companyLogoOffset.x.toFloat(), -companyLogoOffset.y.toFloat())
                            }) {
                                for (stroke in strokes) {
                                    val amount = ((fraction - stroke.start) / (stroke.end - stroke.start))
                                        .coerceIn(0f, 1f)
                                    if (amount <= 0f) continue
                                    segment.rewind()
                                    stroke.measure.getSegment(0f, stroke.measure.length * amount, segment)
                                    drawPath(segment, Color.Black, style = stroke.style)
                                }
                            }
                            canvas.restore()
                        }
                    }
                }
            })
        if (status != null) {
            Text(status, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
