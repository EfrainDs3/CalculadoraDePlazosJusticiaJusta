package com.thomaskuenneth.tkweek.procesal

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.thomaskuenneth.tkweek.R
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProcessCalculatorScreen(brandName: String, publicPageUrl: String, darkMode: Boolean, onToggleTheme: () -> Unit) {
    val focus = LocalFocusManager.current
    var date by rememberSaveable { mutableStateOf(DeadlineCalculator.format(DeadlineCalculator.today())) }
    var ruleName by rememberSaveable { mutableStateOf(ProcessRule.ORDINARY.name) }
    var granted by rememberSaveable { mutableStateOf(false) }
    var extension by rememberSaveable { mutableStateOf("") }
    var custom by rememberSaveable { mutableStateOf(false) }
    var customTerm by rememberSaveable { mutableStateOf("") }
    var unitName by rememberSaveable { mutableStateOf(FiscalTermUnit.DAYS.name) }
    var excludedDates by rememberSaveable { mutableStateOf("") }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var revealResult by remember { mutableStateOf(false) }
    var showSources by rememberSaveable { mutableStateOf(false) }
    var showCriteria by rememberSaveable { mutableStateOf(false) }
    val formScroll = rememberScrollState()
    val rule = ProcessRule.valueOf(ruleName)
    val request = ProcessRequest(date, rule, granted, extension, custom, customTerm,
        FiscalTermUnit.valueOf(unitName), if (rule.isBusinessDays) excludedDates else "", confirmed)
    val calculation = remember(submitted, request) {
        if (submitted) {
            try { Result.success(ProcessCalculator.calculate(request)) }
            catch (invalid: IllegalArgumentException) { Result.failure(invalid) }
        } else null
    }
    val result = calculation?.getOrNull()
    val error = calculation?.exceptionOrNull()?.message

    fun selectRule(value: ProcessRule) {
        if (value == rule) return
        focus.clearFocus()
        ruleName = value.name
        submitted = false
        granted = false
        extension = ""
        custom = false
        customTerm = ""
        unitName = FiscalTermUnit.DAYS.name
        confirmed = false
        showCriteria = false
    }

    fun returnToForm() {
        focus.clearFocus()
        showSources = false
        submitted = false
        revealResult = false
    }

    BackHandler(enabled = result != null || showSources) { returnToForm() }
    if (result != null && revealResult) {
        LogoTransition(brandName, status = "Preparando resultado…") { revealResult = false }
        return
    }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (!imeVisible || result != null || showSources) {
            CalculatorBar(brandName, secondary = result != null || showSources,
                darkMode = darkMode, onToggleTheme = onToggleTheme, onBack = ::returnToForm,
                onSources = { focus.clearFocus(); showSources = true })
        }
        when {
            showSources -> CalculatorSources(brandName, publicPageUrl)
            result != null -> ProcessResultScreen(result, ::returnToForm)
            else -> {
                Column(Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth().verticalScroll(formScroll)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CalculatorHeading()
                    StageSection(rule.stage) { stage ->
                        if (stage != rule.stage) selectRule(ProcessRule.entries.first { it.stage == stage })
                    }
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            RulePicker(rule, ::selectRule)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ReferenceField(rule, date, darkMode) {
                                submitted = false
                                confirmed = false
                                date = it
                            }
                            if (rule == ProcessRule.COMPLEX || rule == ProcessRule.COMPLEX_EXTENSION) {
                                TextButton(onClick = { showCriteria = !showCriteria }) {
                                    Text(if (showCriteria) "Ocultar criterios de complejidad" else "Ver criterios de complejidad")
                                }
                                if (showCriteria) {
                                    FieldNote("La declaración corresponde al fiscal mediante disposición motivada (art. 342.3).")
                                    LegalNotes.COMPLEXITY.forEach { FieldNote("• $it") }
                                }
                            }
                            if (rule.stage == ProcessStage.PRELIMINARY) {
                                FieldNote("Aplica a diligencias sin persona detenida. Usa el plazo distinto que conste en la disposición fiscal.")
                            }
                            if (rule.supportsCustomTerm) {
                                if (!rule.requiresCustomTerm) {
                                    LabeledCheck(custom, "El fiscal fijó un plazo total distinto", "custom_enabled") {
                                        submitted = false
                                        custom = it
                                    }
                                }
                                if (rule.requiresCustomTerm || custom) {
                                    OutlinedTextField(value = customTerm, onValueChange = { submitted = false; customTerm = it },
                                        label = { Text("Plazo total fijado por el fiscal") }, singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                        modifier = Modifier.fillMaxWidth().testTag("custom_term"))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FiscalTermUnit.entries.forEach { unit ->
                                            FilterChip(selected = unitName == unit.name,
                                                onClick = { submitted = false; unitName = unit.name },
                                                label = { Text(unit.title) }, modifier = Modifier.testTag("unit_${unit.name}"))
                                        }
                                    }
                                    FieldNote("Es el plazo total desde la referencia elegida; no se suma a otros 60 días. La app no califica su razonabilidad.")
                                }
                            }
                            if (rule.supportsExtension) {
                                val complex = rule == ProcessRule.COMPLEX_EXTENSION
                                LabeledCheck(granted, if (complex) "El juez concedió la prórroga" else "El fiscal concedió la prórroga", "granted") {
                                    submitted = false
                                    granted = it
                                }
                                OutlinedTextField(value = extension, onValueChange = { submitted = false; extension = it },
                                    enabled = granted, singleLine = true, label = {
                                        Text(if (complex) "Meses concedidos (1 a 8)" else "Días concedidos (1 a 60)")
                                    }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    modifier = Modifier.fillMaxWidth().testTag("extension"))
                                FieldNote(if (complex) "La prórroga se cuenta desde el vencimiento original de los 8 meses. Revisa las fechas de la resolución judicial."
                                    else LegalNotes.EXTENSION)
                            }
                            if (rule.isBusinessDays) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text("Calendario de días hábiles", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                                FieldNote("Se excluyen sábados y domingos. Añade los feriados y cada día de suspensión aplicable en tu sede.")
                                OutlinedTextField(value = excludedDates, onValueChange = { submitted = false; excludedDates = it; confirmed = false },
                                    label = { Text("Días inhábiles adicionales") }, placeholder = { Text("02/04/2026, 03/04/2026") },
                                    minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth().testTag("non_working_dates"))
                                FieldNote("Usa dd/mm/aaaa y separa las fechas por comas o saltos de línea.")
                                LabeledCheck(confirmed, "Revisé los feriados y suspensiones del período", "calendar_confirmed") {
                                    submitted = false
                                    confirmed = it
                                }
                                if (!confirmed) FieldNote("El vencimiento será provisional hasta que confirmes el calendario.")
                            }
                        }
                    }
                }
                Surface(shadowElevation = 3.dp, color = MaterialTheme.colorScheme.surface) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (error != null) Text(error, color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("error").semantics { liveRegion = LiveRegionMode.Polite },
                                style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = {
                                focus.clearFocus()
                                revealResult = true
                                submitted = true
                            },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("calculate"),
                                shape = RoundedCornerShape(14.dp)) {
                                Text("Calcular vencimiento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(10.dp))
                                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceField(rule: ProcessRule, date: String, darkMode: Boolean, onChange: (String) -> Unit) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    Text(rule.referenceLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(value = date, onValueChange = onChange, singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("reference").semantics { contentDescription = rule.referenceLabel },
        placeholder = { Text("dd/mm/aaaa") }, shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
        trailingIcon = {
            IconButton(onClick = {
                focus.clearFocus()
                val current = runCatching { DeadlineCalculator.parse(date) }.getOrElse { DeadlineCalculator.today() }
                val theme = if (darkMode) R.style.CalculatorCalendarDark else R.style.CalculatorCalendarLight
                DatePickerDialog(context, theme, { _, year, month, day ->
                    onChange(String.format(Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year))
                }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)).apply {
                    datePicker.minDate = DeadlineCalculator.parse("01/01/1900").timeInMillis
                    datePicker.maxDate = DeadlineCalculator.parse("31/12/2099").timeInMillis
                }.show()
            }, modifier = Modifier.testTag("calendar")) {
                Icon(Icons.Outlined.DateRange, "Elegir en calendario", tint = MaterialTheme.colorScheme.primary)
            }
        })
    FieldNote(rule.referenceHelp)
}

@Composable
private fun FieldNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun LabeledCheck(value: Boolean, label: String, tag: String, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(tag)
        .toggleable(value, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Checkbox(checked = value, onCheckedChange = null)
        Text(label, modifier = Modifier.weight(1f))
    }
}
