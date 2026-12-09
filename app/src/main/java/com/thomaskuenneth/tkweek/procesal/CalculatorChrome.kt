package com.thomaskuenneth.tkweek.procesal

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.thomaskuenneth.tkweek.OpenSourceLicensesActivity

@Composable
internal fun CalculatorBar(brand: String, secondary: Boolean, onBack: () -> Unit, onSources: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.widthIn(max = 640.dp).fillMaxWidth().height(56.dp).padding(horizontal = 8.dp)) {
                CompanyLogo(brand, Modifier.align(Alignment.Center).width(142.dp).testTag("company_logo"))
                if (secondary) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver a la calculadora")
                    }
                } else {
                    IconButton(onClick = onSources, modifier = Modifier.align(Alignment.CenterEnd).testTag("sources")) {
                        Icon(Icons.Outlined.MenuBook, "Fuentes y alcance", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
internal fun CalculatorHeading() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer, contentColor = Color.White) {
        Column(Modifier.fillMaxWidth().drawBehind {
            // Fine rules echo the horizontal steps in the firm's mark.
            val step = 8.dp.toPx()
            repeat(5) { index ->
                val y = size.height - (index + 1) * step
                drawLine(BrandIdentity.Turquoise.copy(alpha = 0.23f),
                    Offset(0f, y), Offset((5 - index) * step, y), 1.dp.toPx())
                drawLine(BrandIdentity.Turquoise.copy(alpha = 0.23f),
                    Offset(size.width - (5 - index) * step, size.height - y),
                    Offset(size.width, size.height - y), 1.dp.toPx())
            }
        }.padding(horizontal = 23.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Calculadora de plazos procesales", modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif,
                    fontSize = 28.sp, lineHeight = 32.sp, lineBreak = LineBreak.Heading),
                textAlign = TextAlign.Center)
            Text("Código Procesal Penal del Perú", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondaryContainer, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun CalculatorSources(brand: String, publicPageUrl: String) {
    val context = LocalContext.current
    fun open(url: String) { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Fuentes y alcance", modifier = Modifier.fillMaxWidth().semantics { heading() },
            textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif)
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Criterio de cálculo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(LegalNotes.START, style = MaterialTheme.typography.bodyMedium)
                Text("Alcance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(LegalNotes.SCOPE, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text("Fuentes oficiales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(LegalNotes.VERIFIED, style = MaterialTheme.typography.bodySmall)
        SourceLink("Código Procesal Penal") { open(LegalNotes.CPP_URL) }
        SourceLink("Criterio judicial de preliminares") { open(LegalNotes.PRELIMINARY_URL) }
        SourceLink("Código Civil") { open(LegalNotes.CIVIL_URL) }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Una herramienta gratuita de $brand. Tus fechas se calculan en el dispositivo.", style = MaterialTheme.typography.bodyMedium)
        if (publicPageUrl.startsWith("https://")) SourceLink("Visitar $brand") { open(publicPageUrl) }
        TextButton(onClick = { context.startActivity(Intent(context, OpenSourceLicensesActivity::class.java)) }) {
            Text("Licencias · TKWeek (MIT)")
        }
    }
}

@Composable
private fun SourceLink(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp)) {
        Text(label, Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, Modifier.size(18.dp))
    }
}
