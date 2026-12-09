package com.thomaskuenneth.tkweek.procesal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ProcessResultScreen(result: ProcessResult, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Cuadro de plazos procesales",
                modifier = Modifier.fillMaxWidth().testTag("result").semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )

            DeadlineSummary(result)
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("edit_calculation"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Editar cálculo", modifier = Modifier.padding(start = 8.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailHeading("Detalle del cómputo")
                    ResultFact("Supuesto procesal", result.rule.title)
                    ResultFact("Plazo aplicado", result.appliedTerm)
                    result.cumulativeTerm?.let { ResultFact("Plazo acumulado", it) }
                    HorizontalDivider(color = colors.outlineVariant)
                    ResultFact(result.rule.referenceLabel, DeadlineCalculator.format(result.reference))
                    ResultFact("Primer día del conteo", DeadlineCalculator.format(result.firstDay))
                    result.extensionFirstDay?.let {
                        ResultFact("Primer día de la prórroga", DeadlineCalculator.format(it))
                    }
                    if (result.rule.isBusinessDays) {
                        ResultFact("Inhábiles adicionales declarados", result.nonWorkingDateCount.toString())
                    }
                    Text(result.countingDescription, style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant)
                }
            }

            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailHeading("Sustento del cálculo")
                ResultFact("Base legal", result.legalBasis)
                ResultFact("Autoridad competente", result.authority)
                HorizontalDivider(color = colors.outlineVariant)
                result.notes.forEach { note ->
                    Text(note, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun DeadlineSummary(result: ProcessResult) {
    val colors = MaterialTheme.colorScheme
    val extended = result.extendedDue
    val label = when {
        extended != null -> "Vencimiento con prórroga · calendario"
        result.rule.isBusinessDays -> "Vencimiento por días hábiles"
        result.rule.supportsExtension -> "Vencimiento original · calendario"
        else -> "Vencimiento calendario"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.onPrimaryContainer,
        contentColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.DateRange, contentDescription = null, modifier = Modifier.size(22.dp),
                    tint = colors.secondaryContainer)
                Text(label, style = MaterialTheme.typography.titleSmall)
            }
            Text(
                DeadlineCalculator.format(extended ?: result.originalDue),
                modifier = Modifier.testTag(if (extended == null) "original_due" else "extended_due"),
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold
            )
            if (extended != null) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.28f))
                Text("Vencimiento original · calendario", style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryContainer)
                Text(DeadlineCalculator.format(result.originalDue), Modifier.testTag("original_due"),
                    style = MaterialTheme.typography.titleLarge)
            }
            if (result.rule.isBusinessDays) {
                Text(
                    if (result.calendarConfirmed) "Calendario confirmado por el usuario"
                    else "PROVISIONAL · calendario sin confirmar",
                    modifier = Modifier.testTag("calendar_status"),
                    color = colors.secondaryContainer, style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DetailHeading(text: String) {
    Text(text, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold)
}

@Composable
private fun ResultFact(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Text(value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
    }
}
