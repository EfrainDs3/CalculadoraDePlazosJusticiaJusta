package com.thomaskuenneth.tkweek.procesal

import android.app.DatePickerDialog
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.thomaskuenneth.tkweek.OpenSourceLicensesActivity
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProcessCalculatorScreen(brandName: String, publicPageUrl: String) {
    val context = LocalContext.current
    var date by rememberSaveable { mutableStateOf(DeadlineCalculator.format(DeadlineCalculator.today())) }
    var stageName by rememberSaveable { mutableStateOf(ProcessStage.PREPARATORY.name) }
    var ruleName by rememberSaveable { mutableStateOf(ProcessRule.ORDINARY.name) }
    var granted by rememberSaveable { mutableStateOf(false) }
    var extension by rememberSaveable { mutableStateOf("") }
    var custom by rememberSaveable { mutableStateOf(false) }
    var customTerm by rememberSaveable { mutableStateOf("") }
    var unitName by rememberSaveable { mutableStateOf(FiscalTermUnit.DAYS.name) }
    var excludedDates by rememberSaveable { mutableStateOf("") }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    var calculated by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var showCriteria by rememberSaveable { mutableStateOf(false) }
    val stage = ProcessStage.valueOf(stageName)
    val rule = ProcessRule.valueOf(ruleName)
    val request = ProcessRequest(date, rule, granted, extension, custom, customTerm,
        FiscalTermUnit.valueOf(unitName), if (rule.isBusinessDays) excludedDates else "", confirmed)
    val result = remember(request, calculated) { if (calculated) ProcessCalculator.calculate(request) else null }
    val scroll = rememberScrollState()
    fun invalidate() { calculated = false; error = null }
    fun selectRule(value: ProcessRule) {
        invalidate(); ruleName = value.name; granted = false; extension = ""
        custom = false; customTerm = ""; unitName = FiscalTermUnit.DAYS.name; confirmed = false
    }

    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            CompanyLogo(brandName, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 340.dp).fillMaxWidth(.9f)
                .padding(vertical = 8.dp).testTag("company_logo"))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("HERRAMIENTA JURÍDICA · PERÚ", color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium, letterSpacing = 1.6.sp)
            Text("Calculadora de plazos procesales", fontFamily = FontFamily.Serif,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Medium)
            Text("Elige la etapa y el supuesto de tu expediente.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            FlowRow(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                ProcessStage.entries.forEach { value ->
                    FilterChip(selected = stage == value, onClick = {
                        stageName = value.name
                        selectRule(ProcessRule.entries.first { it.stage == value })
                    }, label = { Text(when (value) {
                        ProcessStage.PRELIMINARY -> "Preliminares"
                        ProcessStage.PREPARATORY -> "Preparatoria"
                        ProcessStage.CONTROL -> "Control y decisión"
                    }) }, modifier = Modifier.testTag("stage_${value.name}"))
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Supuesto procesal", style = MaterialTheme.typography.titleMedium)
                    ProcessRule.entries.filter { it.stage == stage }.forEachIndexed { index, item ->
                        Surface(shape = RoundedCornerShape(12.dp),
                            color = if (item == rule) BrandIdentity.PaleTurquoise else Color.White,
                            border = BorderStroke(1.dp, if (item == rule) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant)) {
                            Row(Modifier.fillMaxWidth().testTag("type_$index").selectable(
                                selected = item == rule, role = Role.RadioButton, onClick = { selectRule(item) }
                            ).padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = item == rule, onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.shortTitle, fontWeight = FontWeight.SemiBold)
                                    Text(item.termHint, style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    Text(rule.referenceLabel, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = date, onValueChange = {
                        invalidate(); date = it; confirmed = false
                    }, label = { Text("Fecha (dd/mm/aaaa)") }, singleLine = true, shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reference"), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                    OutlinedButton(onClick = {
                        val current = runCatching { DeadlineCalculator.parse(date) }.getOrElse { DeadlineCalculator.today() }
                        DatePickerDialog(context, { _, year, month, day ->
                            invalidate(); date = String.format(Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year); confirmed = false
                        }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)).apply {
                            datePicker.minDate = DeadlineCalculator.parse("01/01/1900").timeInMillis
                            datePicker.maxDate = DeadlineCalculator.parse("31/12/2099").timeInMillis
                        }.show()
                    }, modifier = Modifier.testTag("calendar"), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.DateRange, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp)); Text("Elegir en calendario")
                    }
                    Text(rule.referenceHelp, style = MaterialTheme.typography.bodyMedium)
                    if (rule == ProcessRule.COMPLEX || rule == ProcessRule.COMPLEX_EXTENSION) {
                        TextButton(onClick = { showCriteria = !showCriteria }) {
                            Text(if (showCriteria) "Ocultar criterios de complejidad" else "Ver criterios de complejidad")
                        }
                        if (showCriteria) {
                            Text("La declaración corresponde al fiscal mediante disposición motivada (art. 342.3).",
                                style = MaterialTheme.typography.bodyMedium)
                            LegalNotes.COMPLEXITY.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                    if (stage == ProcessStage.PRELIMINARY) {
                        Text("No corresponde a casos con persona detenida. El plazo distinto debe constar en la disposición fiscal.",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    if (rule.supportsCustomTerm) {
                        if (!rule.requiresCustomTerm) {
                            LabeledCheck(custom, "El fiscal fijó un plazo total distinto", "custom_enabled") {
                                invalidate(); custom = it
                            }
                        }
                        if (rule.requiresCustomTerm || custom) {
                            OutlinedTextField(value = customTerm, onValueChange = { invalidate(); customTerm = it },
                                label = { Text("Plazo total fijado por el fiscal") }, singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("custom_term"))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FiscalTermUnit.entries.forEach { unit ->
                                    FilterChip(selected = unitName == unit.name, onClick = { invalidate(); unitName = unit.name },
                                        label = { Text(if (unit == FiscalTermUnit.DAYS) "Días naturales" else "Meses calendario") },
                                        modifier = Modifier.testTag("unit_${unit.name}"))
                                }
                            }
                            Text("Es el plazo total desde la referencia elegida; no se suma automáticamente a otros 60 días. La app no califica su razonabilidad.",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (rule.supportsExtension) {
                        val complex = rule == ProcessRule.COMPLEX_EXTENSION
                        LabeledCheck(granted, if (complex) "Confirmo que el juez concedió la prórroga" else "Confirmo que la prórroga fue concedida", "granted") {
                            invalidate(); granted = it
                        }
                        OutlinedTextField(value = extension, onValueChange = { invalidate(); extension = it }, enabled = granted,
                            label = { Text(if (complex) "Meses concedidos (1 a 8)" else "Días concedidos (1 a 60)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("extension"))
                        Text(if (complex) "Se calcula desde el vencimiento original de los 8 meses. Revisa las fechas concretas de la resolución judicial."
                            else LegalNotes.EXTENSION, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (rule.isBusinessDays) {
                        HorizontalDivider()
                        Text("Calendario de días hábiles", style = MaterialTheme.typography.titleMedium)
                        Text("Se excluyen sábados y domingos. Añade los feriados y fechas de suspensión que alcancen este plazo en tu sede.",
                            style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(value = excludedDates, onValueChange = { invalidate(); excludedDates = it; confirmed = false },
                            label = { Text("Días inhábiles adicionales") }, placeholder = { Text("02/04/2026, 03/04/2026") },
                            minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth().testTag("non_working_dates"))
                        Text("Usa dd/mm/aaaa, separando las fechas por comas o saltos de línea. Para una suspensión, indica cada fecha aplicable.",
                            style = MaterialTheme.typography.bodyMedium)
                        LabeledCheck(confirmed, "Revisé los feriados y suspensiones del período", "calendar_confirmed") {
                            invalidate(); confirmed = it
                        }
                        if (!confirmed) Text("El resultado será provisional hasta confirmar el calendario.",
                            color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("error")) }
                    Button(onClick = {
                        try { ProcessCalculator.calculate(request); error = null; calculated = true }
                        catch (invalid: IllegalArgumentException) { calculated = false; error = invalid.message }
                    }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("calculate"), shape = RoundedCornerShape(12.dp)) {
                        Text("Calcular vencimiento", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (result != null) {
                Text("Cuadro de plazos procesales", fontFamily = FontFamily.Serif, fontSize = 24.sp,
                    fontWeight = FontWeight.Medium, modifier = Modifier.testTag("result"))
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (rule.isBusinessDays) Text(if (result.calendarConfirmed) "Según calendario confirmado por el usuario"
                            else "PROVISIONAL · calendario sin confirmar", color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.testTag("calendar_status"))
                        ProcessResultRow("Supuesto procesal", result.rule.title)
                        ProcessResultRow(rule.referenceLabel, DeadlineCalculator.format(result.reference))
                        ProcessResultRow("Plazo aplicado", result.appliedTerm)
                        if (result.extendedDue != null) ProcessResultRow("Plazo acumulado",
                            if (rule == ProcessRule.ORDINARY_EXTENSION) "${120 + extension.trim().toInt()} días naturales"
                            else "8 + ${extension.trim().toInt()} meses, en dos intervalos sucesivos")
                        ProcessResultRow("Primer día del conteo", DeadlineCalculator.format(result.firstDay))
                        Text(result.countingDescription, style = MaterialTheme.typography.bodyMedium)
                        ProcessResultRow(if (rule.isBusinessDays) "Vencimiento por días hábiles${if (!confirmed) " · provisional" else ""}"
                            else "Vencimiento original · calendario", DeadlineCalculator.format(result.originalDue), "original_due")
                        result.extendedDue?.let { due ->
                            result.extensionFirstDay?.let { ProcessResultRow("Primer día de la prórroga", DeadlineCalculator.format(it)) }
                            ProcessResultRow("Nuevo vencimiento · calendario", DeadlineCalculator.format(due), "extended_due")
                        }
                        ProcessResultRow("Base legal", result.legalBasis)
                        ProcessResultRow("Autoridad competente", result.authority)
                        if (rule.isBusinessDays) ProcessResultRow("Inhábiles adicionales declarados", result.nonWorkingDateCount.toString())
                        result.notes.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }
            Text("Criterio de cálculo y alcance", style = MaterialTheme.typography.titleMedium)
            Text(LegalNotes.START, style = MaterialTheme.typography.bodyMedium)
            Text(LegalNotes.SCOPE, style = MaterialTheme.typography.bodyMedium)
            Text(LegalNotes.VERIFIED, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, LegalNotes.CPP_URL.toUri())) }) { Text("Consultar Código Procesal Penal oficial") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, LegalNotes.PRELIMINARY_URL.toUri())) }) { Text("Consultar criterio judicial de preliminares") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, LegalNotes.CIVIL_URL.toUri())) }) { Text("Consultar Código Civil oficial") }
            HorizontalDivider()
            Text("Una herramienta gratuita de $brandName. Sin registro. Tus fechas se calculan en el dispositivo.", style = MaterialTheme.typography.bodyMedium)
            if (publicPageUrl.startsWith("https://")) OutlinedButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, publicPageUrl.toUri()))
            }, modifier = Modifier.fillMaxWidth()) { Text("Visitar $brandName") }
            TextButton(onClick = { context.startActivity(Intent(context, OpenSourceLicensesActivity::class.java)) }) { Text("Licencias · TKWeek (MIT)") }
        }
    }
}

@Composable
private fun LabeledCheck(value: Boolean, label: String, tag: String, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().testTag(tag).toggleable(value, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = value, onCheckedChange = null)
        Text(label, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ProcessResultRow(label: String, value: String, tag: String = "") {
    Column(Modifier.fillMaxWidth().then(if (tag.isNotEmpty()) Modifier.background(BrandIdentity.PaleTurquoise,
        RoundedCornerShape(12.dp)).padding(14.dp) else Modifier), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(value, style = if (tag.isNotEmpty()) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.bodyLarge,
            fontWeight = if (tag.isNotEmpty()) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.testTag(tag))
    }
}
