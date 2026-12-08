package com.thomaskuenneth.tkweek.procesal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Compatible rules in "Cuadro de Plazos Procesales.docx", table 2.
 * The document contains no sample dates: 10/03/2026 is the explicit test reference.
 * Additional preliminary, extension and control rules are exercised by ProcessRulesTest.
 */
class DocumentDeadlineCasesTest {
    @Test fun table2OrdinaryInitial120NaturalDays() {
        val result = DeadlineCalculator.calculate("10/03/2026", InvestigationType.ORDINARY)

        assertEquals("11/03/2026", DeadlineCalculator.format(result.firstDay))
        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        assertNull(result.extendedDue)
    }

    @Test fun table2Maximum180DaysRequiresGrantedSixtyDayExtension() {
        val result = DeadlineCalculator.calculate("10/03/2026", InvestigationType.EXTENSION, true, "60")

        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        // Sunday remains a calendar expiry; the app must not silently move it to Monday.
        assertEquals("06/09/2026", DeadlineCalculator.format(result.extendedDue!!))
        assertEquals(60, result.extensionDays)
        assertEquals("120 días naturales + 60 días naturales", result.appliedTerm)
    }

    @Test fun table2MaximumIsNotAutomaticallyGranted() {
        val result = DeadlineCalculator.calculate("10/03/2026", InvestigationType.EXTENSION, false, "60")

        assertEquals("08/07/2026", DeadlineCalculator.format(result.originalDue))
        assertNull(result.extendedDue)
        assertNull(result.extensionDays)
    }

    @Test fun table2ComplexInitialEightCalendarMonths() {
        val result = DeadlineCalculator.calculate("10/03/2026", InvestigationType.COMPLEX)

        assertEquals("10/11/2026", DeadlineCalculator.format(result.originalDue))
        assertNull(result.extendedDue)
    }
}
