/* Calendar arithmetic reused from TKWeek. MIT; see LICENSE. */
package com.thomaskuenneth.tkweek.procesal

import java.util.Calendar

private const val PRELIMINARY_REFERENCE_LABEL = "Fecha de emisión de la disposición fiscal"
private const val PREPARATORY_REFERENCE_LABEL = "Fecha de emisión de la formalización"

enum class ProcessStage { PRELIMINARY, PREPARATORY, CONTROL }

enum class FiscalTermUnit(val title: String) {
    DAYS("Días naturales"),
    MONTHS("Meses calendario")
}

enum class ProcessRule(
    val stage: ProcessStage,
    val title: String,
    val shortTitle: String,
    val termHint: String,
    val legalBasis: String,
    val authority: String,
    val referenceLabel: String,
    val referenceHelp: String,
    val isBusinessDays: Boolean = false,
    val supportsExtension: Boolean = false,
    val supportsCustomTerm: Boolean = false,
    val requiresCustomTerm: Boolean = false
) {
    ORDINARY(
        ProcessStage.PREPARATORY,
        "Investigación preparatoria ordinaria", "Ordinaria", "120 días naturales",
        "Art. 342.1 del Código Procesal Penal.",
        "Fiscal de la investigación",
        PREPARATORY_REFERENCE_LABEL,
        "Usa la fecha que corresponda a la formalización según el expediente; la app no determina cuándo surte efecto una notificación."
    ),
    COMPLEX(
        ProcessStage.PREPARATORY,
        "Investigación preparatoria compleja", "Compleja", "8 meses calendario",
        "Art. 342.2 del CPP; arts. 183.2 y 184 del Código Civil (cómputo mensual).",
        "Fiscal de la investigación",
        PREPARATORY_REFERENCE_LABEL,
        "El proceso debe haber sido declarado complejo. Usa la fecha de referencia que corresponda al expediente."
    ),
    ORDINARY_EXTENSION(
        ProcessStage.PREPARATORY,
        "Prórroga de la investigación ordinaria", "Prórroga ordinaria", "De 1 a 60 días naturales concedidos",
        "Art. 342.1 del Código Procesal Penal.",
        "Fiscal, por disposición motivada y por única vez",
        PREPARATORY_REFERENCE_LABEL,
        "Conserva la referencia del plazo original. La prórroga se suma al vencimiento de los 120 días, solo si fue concedida.",
        supportsExtension = true
    ),
    COMPLEX_EXTENSION(
        ProcessStage.PREPARATORY,
        "Prórroga de la investigación compleja", "Prórroga compleja", "Hasta 8 meses concedidos judicialmente",
        "Art. 342.2 del CPP; arts. 183.2 y 184 del Código Civil (cómputo mensual).",
        "Juez de la Investigación Preparatoria, a requerimiento fiscal",
        PREPARATORY_REFERENCE_LABEL,
        "Conserva la referencia del plazo original. Ingresa los meses de la resolución judicial, solo si la prórroga fue concedida.",
        supportsExtension = true
    ),
    PRELIMINARY_ORDINARY(
        ProcessStage.PRELIMINARY,
        "Diligencias preliminares simples u ordinarias", "Preliminares simples", "60 días naturales",
        "Art. 334.2 del CPP; Casación 66-2010, Puno (cómputo natural).",
        "Fiscal de la investigación",
        PRELIMINARY_REFERENCE_LABEL,
        "Consulta la disposición fiscal en el expediente. El cálculo de 60 días aplica a diligencias sin persona detenida.",
        supportsCustomTerm = true
    ),
    PRELIMINARY_COMPLEX(
        ProcessStage.PRELIMINARY,
        "Diligencias preliminares complejas", "Preliminares complejas", "Plazo total fijado en la disposición fiscal",
        "Art. 334.2 del CPP; Casación 66-2010, Puno (cómputo natural).",
        "Fiscal, según disposición motivada y características del caso",
        PRELIMINARY_REFERENCE_LABEL,
        "No se presume un número fijo por ser complejo. Ingresa el plazo total y la unidad fijados por Fiscalía; no se determina aquí su razonabilidad.",
        supportsCustomTerm = true, requiresCustomTerm = true
    ),
    PRELIMINARY_REVIEW(
        ProcessStage.CONTROL,
        "Acudir al juez por duración de las diligencias preliminares", "Control de preliminares", "5 días hábiles",
        "Arts. 334.2 y 143.2–4 del Código Procesal Penal.",
        "Persona afectada; resuelve el Juez de la Investigación Preparatoria",
        "Fecha eficaz del rechazo fiscal o del plazo cuestionado",
        "Requiere solicitud previa al fiscal y rechazo o plazo irrazonable. No es la impugnación del archivo del art. 334.5. La app no calcula la eficacia de la notificación.",
        isBusinessDays = true
    ),
    JUDICIAL_CONCLUSION(
        ProcessStage.CONTROL,
        "Pronunciamiento fiscal tras orden judicial de conclusión", "Conclusión ordenada por el juez", "10 días hábiles",
        "Arts. 343.3 y 143.2–4 del Código Procesal Penal.",
        "Fiscal, después de la orden del Juez de la Investigación Preparatoria",
        "Fecha eficaz de la orden judicial de conclusión",
        "Usa la fecha jurídicamente eficaz de conocimiento o notificación de la orden. No comienza automáticamente al vencer los 120 días u 8 meses.",
        isBusinessDays = true
    ),
    PROSECUTOR_ORDINARY(
        ProcessStage.CONTROL,
        "Decisión fiscal tras conclusión de investigación ordinaria", "Decisión fiscal ordinaria", "15 días hábiles",
        "Arts. 344.1, 343.1 y 143.2–4 del Código Procesal Penal.",
        "Fiscal: acusación o requerimiento de sobreseimiento",
        "Fecha eficaz de la disposición fiscal de conclusión",
        "Corresponde a la conclusión dispuesta por Fiscalía conforme al art. 343.1; es un supuesto distinto de la orden judicial del art. 343.3.",
        isBusinessDays = true
    ),
    PROSECUTOR_COMPLEX(
        ProcessStage.CONTROL,
        "Decisión fiscal tras conclusión de investigación compleja", "Decisión fiscal compleja", "30 días hábiles",
        "Arts. 344.1, 343.1 y 143.2–4 del Código Procesal Penal.",
        "Fiscal: acusación o requerimiento de sobreseimiento",
        "Fecha eficaz de la disposición fiscal de conclusión",
        "Corresponde a una investigación compleja concluida por Fiscalía conforme al art. 343.1; no sustituye los 10 días del art. 343.3.",
        isBusinessDays = true
    )
}

data class ProcessRequest(
    val referenceText: String,
    val rule: ProcessRule,
    val extensionGranted: Boolean = false,
    val extensionText: String = "",
    val customTermEnabled: Boolean = false,
    val customTermText: String = "",
    val customTermUnit: FiscalTermUnit = FiscalTermUnit.DAYS,
    val nonWorkingDatesText: String = "",
    val calendarConfirmed: Boolean = false
)

data class ProcessResult(
    val rule: ProcessRule,
    val reference: Calendar,
    val firstDay: Calendar,
    val originalDue: Calendar,
    val extendedDue: Calendar?,
    val extensionFirstDay: Calendar?,
    val appliedTerm: String,
    val legalBasis: String,
    val authority: String,
    val countingDescription: String,
    val calendarConfirmed: Boolean,
    val nonWorkingDateCount: Int,
    val notes: List<String>,
    val cumulativeTerm: String? = null
)

/** Does not infer effective notification dates or supply an official judicial calendar. */
object ProcessCalculator {
    fun calculate(request: ProcessRequest): ProcessResult {
        val rule = request.rule
        val reference = DeadlineCalculator.parse(request.referenceText)
        val nonWorkingDates = parseNonWorkingDates(request.nonWorkingDatesText)
        val notes = mutableListOf<String>()
        val custom = rule.supportsCustomTerm && (rule.requiresCustomTerm || request.customTermEnabled)
        val amount: Int
        val unit: FiscalTermUnit

        when (rule) {
            ProcessRule.ORDINARY, ProcessRule.ORDINARY_EXTENSION -> {
                amount = 120; unit = FiscalTermUnit.DAYS
            }
            ProcessRule.COMPLEX, ProcessRule.COMPLEX_EXTENSION -> {
                amount = 8; unit = FiscalTermUnit.MONTHS
            }
            ProcessRule.PRELIMINARY_ORDINARY, ProcessRule.PRELIMINARY_COMPLEX -> {
                amount = if (custom) positiveFiscalTerm(request.customTermText) else 60
                unit = if (custom) request.customTermUnit else FiscalTermUnit.DAYS
                notes += "No se aplica este cálculo a supuestos de detención personal ni se determina la razonabilidad del plazo fiscal."
                if (custom) notes += "Se usa el plazo total de la disposición desde la referencia; no se añade al plazo inicial de 60 días."
            }
            ProcessRule.PRELIMINARY_REVIEW -> { amount = 5; unit = FiscalTermUnit.DAYS }
            ProcessRule.JUDICIAL_CONCLUSION -> { amount = 10; unit = FiscalTermUnit.DAYS }
            ProcessRule.PROSECUTOR_ORDINARY -> { amount = 15; unit = FiscalTermUnit.DAYS }
            ProcessRule.PROSECUTOR_COMPLEX -> { amount = 30; unit = FiscalTermUnit.DAYS }
        }

        val firstDay = if (rule.isBusinessDays) nextBusinessDay(reference, nonWorkingDates)
            else advance(reference, Calendar.DAY_OF_MONTH, 1)
        val originalDue = if (rule.isBusinessDays) addBusinessDays(reference, amount, nonWorkingDates)
            else advance(reference, unit.calendarField, amount)
        if (unit == FiscalTermUnit.MONTHS && originalDue.get(Calendar.DAY_OF_MONTH) != reference.get(Calendar.DAY_OF_MONTH)) {
            notes += "El mes de destino no tiene el día equivalente; se usa su último día."
        }

        var extendedDue: Calendar? = null
        var extensionFirstDay: Calendar? = null
        var cumulativeTerm: String? = null
        var appliedTerm = if (rule.isBusinessDays) "$amount días hábiles" else termText(amount, unit)
        if (rule.supportsExtension) {
            if (request.extensionGranted) {
                val ordinary = rule == ProcessRule.ORDINARY_EXTENSION
                val maximum = if (ordinary) 60 else 8
                val extension = request.extensionText.trim().toIntOrNull()
                require(extension != null && extension in 1..maximum) {
                    if (ordinary) "La prórroga debe ser de 1 a 60 días naturales."
                    else "La prórroga judicial debe ser de 1 a 8 meses calendario."
                }
                val extensionUnit = if (ordinary) FiscalTermUnit.DAYS else FiscalTermUnit.MONTHS
                extendedDue = advance(originalDue, extensionUnit.calendarField, extension)
                extensionFirstDay = advance(originalDue, Calendar.DAY_OF_MONTH, 1)
                appliedTerm += " + ${termText(extension, extensionUnit)}"
                cumulativeTerm = if (ordinary) termText(amount + extension, unit)
                    else "$amount + $extension meses, en dos intervalos sucesivos"
                if (!ordinary) {
                    notes += "La prórroga exige concesión judicial. Se cuenta desde el vencimiento original en un segundo intervalo mensual; no se reemplaza por una suma directa de 16 meses desde la referencia."
                    if (extendedDue.get(Calendar.DAY_OF_MONTH) != originalDue.get(Calendar.DAY_OF_MONTH)) {
                        notes += "El mes de destino de la prórroga no tiene el día equivalente; se usa su último día."
                    }
                } else notes += "Prórroga fiscal por única vez: verifica la disposición motivada y los días concedidos."
            } else {
                notes += "Sin confirmación de prórroga concedida se muestra únicamente el vencimiento original."
            }
        }

        val countingDescription = if (rule.isBusinessDays) {
            notes += if (request.calendarConfirmed) {
                "Calendario declarado y confirmado por el usuario; la app no verifica automáticamente su integridad."
            } else {
                "Estimación pendiente de verificar: confirma los feriados, suspensiones y calendario del órgano competente."
            }
            "Desde el siguiente día hábil: se excluyen sábados, domingos y las fechas adicionales declaradas."
        } else {
            notes += "Vencimiento calendario: no se traslada por día inhábil ni se aplican suspensiones automáticamente. Verifica si corresponde algún ajuste al expediente."
            if (nonWorkingDates.isNotEmpty()) {
                notes += "Las fechas inhábiles adicionales no alteran este cómputo natural o mensual."
            }
            if (unit == FiscalTermUnit.MONTHS) {
                "Meses de fecha a fecha, usando el último día del mes cuando falte el equivalente. El primer día posterior a la referencia se muestra como información."
            } else "Días naturales: se excluye la referencia y se cuenta desde el día calendario siguiente."
        }

        return ProcessResult(rule, reference, firstDay, originalDue, extendedDue, extensionFirstDay,
            appliedTerm, rule.legalBasis, rule.authority, countingDescription,
            rule.isBusinessDays && request.calendarConfirmed, nonWorkingDates.size, notes.toList(), cumulativeTerm)
    }

    private val FiscalTermUnit.calendarField: Int
        get() = if (this == FiscalTermUnit.DAYS) Calendar.DAY_OF_MONTH else Calendar.MONTH

    private fun termText(amount: Int, unit: FiscalTermUnit): String = when (unit) {
        FiscalTermUnit.DAYS -> if (amount == 1) "1 día natural" else "$amount días naturales"
        FiscalTermUnit.MONTHS -> if (amount == 1) "1 mes calendario" else "$amount meses calendario"
    }

    private fun positiveFiscalTerm(text: String): Int {
        val amount = text.trim().toIntOrNull()
        require(amount != null && amount > 0) {
            "Ingresa el plazo total positivo fijado en la disposición fiscal, en días o meses enteros."
        }
        return amount
    }

    private fun advance(date: Calendar, field: Int, amount: Int): Calendar =
        DeadlineCalculator.add(date, field, amount).also {
            require(it.get(Calendar.ERA) == GREGORIAN_AD && it.get(Calendar.YEAR) in 1900..9999 &&
                it.timeInMillis > date.timeInMillis) {
                "El plazo produce una fecha fuera del rango de cálculo admitido (hasta el año 9999)."
            }
        }

    private const val GREGORIAN_AD = 1

    private fun dateKey(date: Calendar): Int = date.get(Calendar.YEAR) * 10_000 +
        (date.get(Calendar.MONTH) + 1) * 100 + date.get(Calendar.DAY_OF_MONTH)

    private fun parseNonWorkingDates(text: String): Set<Int> = text.split(Regex("[,;\\r\\n]+"))
        .map(String::trim).filter(String::isNotEmpty).map { token ->
            try {
                dateKey(DeadlineCalculator.parse(token))
            } catch (invalid: IllegalArgumentException) {
                throw IllegalArgumentException("Fecha inhábil inválida: $token. Usa dd/mm/aaaa con una fecha real entre 1900 y 2099.")
            }
        }.toSet()

    private fun isBusinessDay(date: Calendar, nonWorkingDates: Set<Int>): Boolean =
        date.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
            date.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY && dateKey(date) !in nonWorkingDates

    private fun nextBusinessDay(reference: Calendar, nonWorkingDates: Set<Int>): Calendar {
        var next = advance(reference, Calendar.DAY_OF_MONTH, 1)
        while (!isBusinessDay(next, nonWorkingDates)) next = advance(next, Calendar.DAY_OF_MONTH, 1)
        return next
    }

    private fun addBusinessDays(reference: Calendar, amount: Int, nonWorkingDates: Set<Int>): Calendar {
        var due = reference
        repeat(amount) { due = nextBusinessDay(due, nonWorkingDates) }
        return due
    }
}
