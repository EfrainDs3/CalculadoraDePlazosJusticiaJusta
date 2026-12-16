/* Derived from TKWeek's Calendar-based date calculator. MIT; see LICENSE. */
package com.thomaskuenneth.tkweek.procesal

import com.thomaskuenneth.tkweek.util.DateUtilities
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class InvestigationType(val title: String) {
    ORDINARY("Investigación preparatoria ordinaria"),
    COMPLEX("Investigación preparatoria compleja"),
    EXTENSION("Prórroga de la investigación ordinaria")
}

data class DeadlineResult(
    val type: InvestigationType,
    val reference: Calendar,
    val firstDay: Calendar,
    val originalDue: Calendar,
    val extendedDue: Calendar?,
    val extensionDays: Int?
) {
    val appliedTerm: String get() = when {
        type == InvestigationType.COMPLEX -> "8 meses calendario, de fecha a fecha"
        extensionDays != null -> "120 días naturales + $extensionDays días naturales"
        else -> "120 días naturales"
    }
    val legalBasis: String get() = if (type == InvestigationType.COMPLEX) {
        "Art. 342.2 del CPP; arts. 183.2 y 184 del Código Civil (cómputo mensual)."
    } else {
        "Art. 342.1 del Código Procesal Penal."
    }
}

/** Calendar arithmetic only. Does not infer the legal start date or apply court calendars. */
object DeadlineCalculator {
    private val peru = TimeZone.getTimeZone("America/Lima")
    private val spanish = Locale.forLanguageTag("es-PE")

    fun today(): Calendar = Calendar.getInstance(peru).also(DateUtilities::clearTimeRelatedFields)

    internal fun daysUntil(due: Calendar, today: Calendar = today()): Long {
        // Compare civil dates at UTC midnight so an offset change cannot shorten a day.
        val utc = GregorianCalendar(TimeZone.getTimeZone("UTC"))
        fun dayNumber(date: Calendar): Long {
            utc.clear()
            utc.set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH))
            return TimeUnit.MILLISECONDS.toDays(utc.timeInMillis)
        }
        return dayNumber(due) - dayNumber(today)
    }

    fun format(date: Calendar): String = formatter().format(date.time)

    fun parse(text: String): Calendar {
        require(Regex("\\d{2}/\\d{2}/\\d{4}").matches(text)) {
            "Ingresa una fecha válida en formato dd/mm/aaaa."
        }
        val position = ParsePosition(0)
        val date = formatter().parse(text, position)
        require(date != null && position.index == text.length) {
            "Ingresa una fecha válida en formato dd/mm/aaaa."
        }
        return GregorianCalendar(peru, spanish).apply {
            time = date
            DateUtilities.clearTimeRelatedFields(this)
            require(get(Calendar.YEAR) in 1900..2099) { "Elige un año entre 1900 y 2099." }
        }
    }

    // Reuses TKWeek's cloning/normalization and Calendar.add, including end-of-month clipping.
    fun add(date: Calendar, field: Int, amount: Int): Calendar =
        DateUtilities.getCalendar(date).apply {
            DateUtilities.clearTimeRelatedFields(this)
            add(field, amount)
        }

    fun calculate(
        referenceText: String,
        type: InvestigationType,
        extensionGranted: Boolean = false,
        extensionText: String = ""
    ): DeadlineResult {
        val rule = when (type) {
            InvestigationType.ORDINARY -> ProcessRule.ORDINARY
            InvestigationType.COMPLEX -> ProcessRule.COMPLEX
            InvestigationType.EXTENSION -> ProcessRule.ORDINARY_EXTENSION
        }
        val result = ProcessCalculator.calculate(ProcessRequest(referenceText, rule,
            extensionGranted = extensionGranted, extensionText = extensionText))
        val days = if (result.extendedDue != null) extensionText.trim().toInt() else null
        return DeadlineResult(
            type = if (type == InvestigationType.EXTENSION && days == null) InvestigationType.ORDINARY else type,
            reference = result.reference,
            firstDay = result.firstDay,
            originalDue = result.originalDue,
            extendedDue = result.extendedDue,
            extensionDays = days
        )
    }

    private fun formatter() = SimpleDateFormat("dd/MM/yyyy", spanish).apply {
        timeZone = peru
        isLenient = false
    }
}
