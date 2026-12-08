package com.thomaskuenneth.tkweek.procesal

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.thomaskuenneth.tkweek.OpenSourceLicensesActivity
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

class ProcesalCalculatorActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val spanish = Locale.forLanguageTag("es-PE")
        Locale.setDefault(spanish)
        val configuration = Configuration(newBase.resources.configuration)
        configuration.setLocale(spanish)
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, 0xFF203137.toInt())
        )
        val brand = JSONObject(assets.open("brand.json").bufferedReader().use { it.readText() })
        setContent {
            MaterialTheme(colorScheme = BrandIdentity.scheme) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CalculatorScreen(brand.optString("brandName"), brand.optString("publicPageUrl"))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(brandName: String, publicPageUrl: String) {
    val context = LocalContext.current
    var date by rememberSaveable { mutableStateOf(DeadlineCalculator.format(DeadlineCalculator.today())) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var granted by rememberSaveable { mutableStateOf(false) }
    var extension by rememberSaveable { mutableStateOf("") }
    var calculated by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val type = InvestigationType.entries[selected]
    val result = if (calculated) DeadlineCalculator.calculate(date, type, granted, extension) else null
    val scroll = rememberScrollState()

    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(scroll)
        .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        CompanyLogo(brandName, Modifier.fillMaxWidth(.9f).widthIn(max = 340.dp)
            .padding(vertical = 8.dp).testTag("company_logo"))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("HERRAMIENTA JURÍDICA · PERÚ", color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium, letterSpacing = 1.6.sp)
        Text("Calculadora de plazos procesales", fontFamily = FontFamily.Serif,
            fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Medium)
        Text("Investigación preparatoria penal", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Fecha de referencia", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = date, onValueChange = {
                    date = it; calculated = false; error = null
                }, label = { Text("Fecha (dd/mm/aaaa)") }, singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reference"),
                    isError = error != null && error!!.contains("fecha", ignoreCase = true),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text))
                OutlinedButton(onClick = {
                    val current = runCatching { DeadlineCalculator.parse(date) }.getOrElse { DeadlineCalculator.today() }
                    DatePickerDialog(context, { _, year, month, day ->
                        date = String.format(Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year)
                        calculated = false; error = null
                    }, current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH))
                        .apply {
                            datePicker.minDate = DeadlineCalculator.parse("01/01/1900").timeInMillis
                            datePicker.maxDate = DeadlineCalculator.parse("31/12/2099").timeInMillis
                        }.show()
                }, modifier = Modifier.testTag("calendar"), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Outlined.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Elegir en calendario")
                }
                Text("Usa la fecha que corresponda según la disposición y su notificación. No es la fecha del delito.",
                    style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text("Tipo de investigación", style = MaterialTheme.typography.titleMedium)
                InvestigationType.entries.forEachIndexed { index, item ->
                    Surface(shape = RoundedCornerShape(12.dp),
                        color = if (selected == index) BrandIdentity.PaleTurquoise else Color.White,
                        border = BorderStroke(1.dp, if (selected == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant)) {
                    Row(Modifier.fillMaxWidth().testTag("type_$index").selectable(
                        selected = selected == index, role = Role.RadioButton,
                        onClick = { selected = index; granted = false; calculated = false; error = null }
                    ).padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected == index, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(when (item) {
                                InvestigationType.ORDINARY -> "Ordinaria"
                                InvestigationType.COMPLEX -> "Compleja"
                                InvestigationType.EXTENSION -> "Prórroga ordinaria"
                            }, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(when (item) {
                                InvestigationType.ORDINARY -> "120 días naturales"
                                InvestigationType.COMPLEX -> "8 meses calendario"
                                InvestigationType.EXTENSION -> "De 1 a 60 días · requiere concesión"
                            }, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    }
                }
                if (type == InvestigationType.EXTENSION) {
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth().testTag("granted").toggleable(
                        value = granted, role = Role.Checkbox, onValueChange = {
                            granted = it; calculated = false; error = null
                        }), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = granted, onCheckedChange = null)
                        Text("Confirmo que la prórroga fue concedida")
                    }
                    OutlinedTextField(value = extension, onValueChange = {
                        extension = it; calculated = false; error = null
                    }, enabled = granted, label = { Text("Días concedidos (1 a 60)") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("extension"),
                        isError = error?.contains("prórroga") == true)
                    Text(LegalNotes.EXTENSION, style = MaterialTheme.typography.bodyMedium)
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("error")) }
                Button(onClick = {
                    try {
                        DeadlineCalculator.calculate(date, type, granted, extension)
                        error = null; calculated = true
                    } catch (invalid: IllegalArgumentException) {
                        calculated = false; error = invalid.message
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("calculate"),
                    shape = RoundedCornerShape(12.dp)) {
                    Text("Calcular vencimiento", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (result != null) {
            Text("Cuadro de plazos procesales", fontFamily = FontFamily.Serif,
                fontSize = 24.sp, fontWeight = FontWeight.Medium, modifier = Modifier.testTag("result"))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ResultRow("Tipo de investigación", result.type.title)
                    ResultRow("Fecha de referencia", DeadlineCalculator.format(result.reference))
                    ResultRow("Plazo aplicado", result.appliedTerm)
                    ResultRow(if (type == InvestigationType.COMPLEX) "Primer día tras la referencia" else "Primer día del conteo",
                        DeadlineCalculator.format(result.firstDay))
                    if (type == InvestigationType.COMPLEX) {
                        Text("Los 8 meses se cumplen de fecha a fecha; no se convierten en días. Si falta el día equivalente, se usa el último día del mes.",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                    ResultRow("Vencimiento original · calendario", DeadlineCalculator.format(result.originalDue), "original_due")
                    result.extendedDue?.let {
                        ResultRow("Primer día de la prórroga", DeadlineCalculator.format(
                            DeadlineCalculator.add(result.originalDue, Calendar.DAY_OF_MONTH, 1)))
                        ResultRow("Nuevo vencimiento · calendario", DeadlineCalculator.format(it), "extended_due")
                    }
                    HorizontalDivider()
                    ResultRow("Base legal", result.legalBasis)
                    Text(LegalNotes.ADJUSTMENTS, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text("Criterio de cálculo y alcance", style = MaterialTheme.typography.titleMedium)
        Text(LegalNotes.START, style = MaterialTheme.typography.bodyMedium)
        Text(LegalNotes.SCOPE, style = MaterialTheme.typography.bodyMedium)
        Text(LegalNotes.VERIFIED, style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, LegalNotes.CPP_URL.toUri())) }) {
            Text("Consultar Código Procesal Penal oficial")
        }
        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, LegalNotes.CIVIL_URL.toUri())) }) {
            Text("Consultar Código Civil oficial")
        }
        HorizontalDivider()
        Text("Una herramienta gratuita de $brandName. Sin registro. Tus fechas se calculan en el dispositivo.",
            style = MaterialTheme.typography.bodyMedium)
        if (publicPageUrl.startsWith("https://")) {
            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, publicPageUrl.toUri())) },
                modifier = Modifier.fillMaxWidth()) { Text("Visitar $brandName") }
        }
        TextButton(onClick = { context.startActivity(Intent(context, OpenSourceLicensesActivity::class.java)) }) {
            Text("Licencias · TKWeek (MIT)")
        }
    }
    }
}

@Composable
private fun ResultRow(label: String, value: String, tag: String = "") {
    Column(Modifier.fillMaxWidth().then(if (tag.isNotEmpty()) Modifier
        .background(BrandIdentity.PaleTurquoise, RoundedCornerShape(12.dp)).padding(14.dp) else Modifier),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(value, style = if (tag.isNotEmpty()) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.bodyLarge,
            fontWeight = if (tag.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.testTag(tag))
    }
}
