package com.thomaskuenneth.tkweek.procesal

import org.junit.Assert.*
import org.junit.Test
import java.util.TimeZone

class DeadlineCalculatorTest {
    private val reference = "10/03/2026"

    @Test fun ordinary120Days() {
        val result = DeadlineCalculator.calculate(reference, InvestigationType.ORDINARY)
        assertEquals("11/03/2026", DeadlineCalculator.format(result.firstDay))
        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        assertNull(result.extendedDue)
    }

    @Test fun daysUntilUsesCalendarDatesAcrossMonthAndYearBoundaries() {
        val today = DeadlineCalculator.parse("01/01/2028")
        for ((date, days) in listOf("29/12/2027" to -3L, "31/12/2027" to -1L,
            "01/01/2028" to 0L, "02/01/2028" to 1L, "06/01/2028" to 5L, "07/01/2028" to 6L)) {
            assertEquals(days, DeadlineCalculator.daysUntil(DeadlineCalculator.parse(date), today))
        }
    }

    @Test fun complexEightCalendarMonths() {
        val result = DeadlineCalculator.calculate(reference, InvestigationType.COMPLEX)
        assertEquals("10/11/2026", DeadlineCalculator.format(result.originalDue))
    }

    @Test fun extensionFromOriginalDue() {
        val result = DeadlineCalculator.calculate(reference, InvestigationType.EXTENSION, true, "30")
        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        assertEquals("07/08/2026", DeadlineCalculator.format(result.extendedDue!!))
    }

    @Test fun ungrantedExtensionIsIgnoredEvenWithInvalidDays() {
        val result = DeadlineCalculator.calculate(reference, InvestigationType.EXTENSION, false, "999")
        assertEquals(InvestigationType.ORDINARY, result.type)
        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        assertNull(result.extendedDue)
        assertNull(result.extensionDays)
    }

    @Test fun endOfMonthClipsToLastDay() {
        val result = DeadlineCalculator.calculate("30/06/2026", InvestigationType.COMPLEX)
        assertEquals("28/02/2027", DeadlineCalculator.format(result.originalDue))
    }

    @Test fun endOfMonthInLeapYear() {
        val result = DeadlineCalculator.calculate("30/06/2027", InvestigationType.COMPLEX)
        assertEquals("29/02/2028", DeadlineCalculator.format(result.originalDue))
    }

    @Test fun rejectsExtensionOverSixty() {
        assertThrows(IllegalArgumentException::class.java) {
            DeadlineCalculator.calculate(reference, InvestigationType.EXTENSION, true, "61")
        }
    }

    @Test fun validatesBothExtensionBoundariesAndNonNumbers() {
        listOf("0", "-1", "", "1.5", "texto").forEach { days ->
            assertThrows(IllegalArgumentException::class.java) {
                DeadlineCalculator.calculate(reference, InvestigationType.EXTENSION, true, days)
            }
        }
        for (days in listOf("1", "60")) {
            assertNotNull(DeadlineCalculator.calculate(reference, InvestigationType.EXTENSION, true, days).extendedDue)
        }
    }

    @Test fun rejectsImpossibleOrAmbiguousDates() {
        listOf("31/02/2026", "29/02/2026", "1/3/2026", "2026-03-10", "10/03/2026x").forEach {
            assertThrows(IllegalArgumentException::class.java) { DeadlineCalculator.parse(it) }
        }
    }

    @Test fun deviceTimezoneDoesNotChangeTheDate() {
        val previous = TimeZone.getDefault()
        try {
            for (zone in listOf("Pacific/Kiritimati", "America/Los_Angeles", "Europe/Berlin")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone))
                assertEquals("08/07/2026", DeadlineCalculator.format(
                    DeadlineCalculator.calculate(reference, InvestigationType.ORDINARY).originalDue))
            }
        } finally { TimeZone.setDefault(previous) }
    }

    @Test fun doesNotSilentlyAdjustSundayToMonday() {
        val result = DeadlineCalculator.calculate("30/06/2026", InvestigationType.COMPLEX)
        assertEquals("28/02/2027", DeadlineCalculator.format(result.originalDue))
    }

    @Test fun complexDoesNotApplyAnOrdinaryExtension() {
        val result = DeadlineCalculator.calculate(reference, InvestigationType.COMPLEX, true, "30")
        assertNull(result.extendedDue)
        assertEquals("10/11/2026", DeadlineCalculator.format(result.originalDue))
    }
}
