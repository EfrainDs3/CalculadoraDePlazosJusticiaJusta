package com.thomaskuenneth.tkweek.procesal

import org.junit.Assert.*
import org.junit.Test

class ProcessRulesTest {
    private val reference = "10/03/2026"

    private fun calculate(rule: ProcessRule, date: String = reference) =
        ProcessCalculator.calculate(ProcessRequest(date, rule))

    private fun formatted(date: java.util.Calendar) = DeadlineCalculator.format(date)

    @Test fun preparatoryOrdinaryIs120NaturalDays() {
        val result = calculate(ProcessRule.ORDINARY)
        assertEquals("11/03/2026", formatted(result.firstDay))
        assertEquals("08/07/2026", formatted(result.originalDue))
        assertNull(result.extendedDue)
    }

    @Test fun ordinaryExtensionRetainsOriginalAndAddsGrantedThirtyDays() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.ORDINARY_EXTENSION, extensionGranted = true, extensionText = "30"))
        assertEquals("08/07/2026", formatted(result.originalDue))
        assertEquals("09/07/2026", formatted(result.extensionFirstDay!!))
        assertEquals("07/08/2026", formatted(result.extendedDue!!))
        assertTrue(result.authority.contains("Fiscal"))
    }

    @Test fun maximumOrdinaryExtensionDoesNotMoveSundayToMonday() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.ORDINARY_EXTENSION, extensionGranted = true, extensionText = "60"))
        assertEquals("06/09/2026", formatted(result.extendedDue!!))
    }

    @Test fun ordinaryExtensionRequiresGrantEvenIfDaysArePresent() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.ORDINARY_EXTENSION, extensionGranted = false, extensionText = "999"))
        assertEquals("08/07/2026", formatted(result.originalDue))
        assertNull(result.extendedDue)
        assertNull(result.extensionFirstDay)
    }

    @Test fun ordinaryExtensionRejectsValuesOutsideOneToSixty() {
        for (invalid in listOf("", "0", "-1", "61", "1.5", "diez")) {
            assertThrows(IllegalArgumentException::class.java) {
                ProcessCalculator.calculate(ProcessRequest(reference,
                    ProcessRule.ORDINARY_EXTENSION, extensionGranted = true, extensionText = invalid))
            }
        }
        val first = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.ORDINARY_EXTENSION, extensionGranted = true, extensionText = "1"))
        assertEquals("09/07/2026", formatted(first.extendedDue!!))
    }

    @Test fun complexInitialTermIsEightCalendarMonths() {
        val result = calculate(ProcessRule.COMPLEX)
        assertEquals("10/11/2026", formatted(result.originalDue))
        assertTrue(result.appliedTerm.contains("8 meses"))
    }

    @Test fun complexExtensionAddsEightGrantedMonthsToTheOriginalDue() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.COMPLEX_EXTENSION, extensionGranted = true, extensionText = "8"))
        assertEquals("10/11/2026", formatted(result.originalDue))
        assertEquals("11/11/2026", formatted(result.extensionFirstDay!!))
        assertEquals("10/07/2027", formatted(result.extendedDue!!))
        assertTrue(result.authority.contains("Juez"))
    }

    @Test fun complexExtensionUsesTheGrantedMonthsAndDoesNotAssumeTheMaximum() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.COMPLEX_EXTENSION, extensionGranted = true, extensionText = "1"))
        assertEquals("10/12/2026", formatted(result.extendedDue!!))
    }

    @Test fun complexExtensionWithoutGrantShowsOnlyEightMonths() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.COMPLEX_EXTENSION, extensionGranted = false, extensionText = "9"))
        assertEquals("10/11/2026", formatted(result.originalDue))
        assertNull(result.extendedDue)
    }

    @Test fun complexExtensionRejectsNineMonthsAndInvalidNumbers() {
        for (invalid in listOf("", "0", "-1", "9", "2.5", "ocho")) {
            assertThrows(IllegalArgumentException::class.java) {
                ProcessCalculator.calculate(ProcessRequest(reference,
                    ProcessRule.COMPLEX_EXTENSION, extensionGranted = true, extensionText = invalid))
            }
        }
    }

    @Test fun eightMonthsClipToMonthEndAndRespectLeapYears() {
        assertEquals("28/02/2027", formatted(calculate(ProcessRule.COMPLEX, "30/06/2026").originalDue))
        assertEquals("29/02/2028", formatted(calculate(ProcessRule.COMPLEX, "30/06/2027").originalDue))
    }

    @Test fun monthlyExtensionIsASecondIntervalNotAnUnconditionalSixteenMonthShortcut() {
        val result = ProcessCalculator.calculate(ProcessRequest("30/06/2026",
            ProcessRule.COMPLEX_EXTENSION, extensionGranted = true, extensionText = "8"))
        assertEquals("28/02/2027", formatted(result.originalDue))
        assertEquals("28/10/2027", formatted(result.extendedDue!!))
        assertTrue(result.notes.any { it.contains("segundo intervalo") })
    }

    @Test fun simplePreliminariesDefaultToSixtyNaturalDays() {
        val result = calculate(ProcessRule.PRELIMINARY_ORDINARY)
        assertEquals("09/05/2026", formatted(result.originalDue))
        assertEquals("11/03/2026", formatted(result.firstDay))
        assertTrue(result.notes.any { it.contains("detención") })
    }

    @Test fun differentFiscalTermIsTotalDaysRatherThanSixtyPlusTheInput() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_ORDINARY, customTermEnabled = true, customTermText = "90"))
        assertEquals("08/06/2026", formatted(result.originalDue))
        assertEquals("90 días naturales", result.appliedTerm)
    }

    @Test fun differentFiscalTermCanUseCalendarMonths() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_ORDINARY, customTermEnabled = true,
            customTermText = "2", customTermUnit = FiscalTermUnit.MONTHS))
        assertEquals("10/05/2026", formatted(result.originalDue))
        assertEquals("2 meses calendario", result.appliedTerm)
    }

    @Test fun unusedFiscalFieldDoesNotOverrideSimplePreliminaries() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_ORDINARY, customTermEnabled = false, customTermText = "999"))
        assertEquals("09/05/2026", formatted(result.originalDue))
    }

    @Test fun complexPreliminariesUseTheirFiscalTermInDays() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_COMPLEX, customTermText = "150"))
        assertEquals("07/08/2026", formatted(result.originalDue))
        assertEquals("150 días naturales", result.appliedTerm)
    }

    @Test fun complexPreliminariesUseTheirFiscalTermInMonths() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_COMPLEX, customTermText = "8", customTermUnit = FiscalTermUnit.MONTHS))
        assertEquals("10/11/2026", formatted(result.originalDue))
    }

    @Test fun complexPreliminariesDoNotInventADefaultTerm() {
        for (invalid in listOf("", "0", "-5", "1.5", "treinta")) {
            assertThrows(IllegalArgumentException::class.java) {
                ProcessCalculator.calculate(ProcessRequest(reference,
                    ProcessRule.PRELIMINARY_COMPLEX, customTermText = invalid))
            }
        }
    }

    @Test fun chosenFiscalTermCannotBeEmptyOrNonPositive() {
        assertThrows(IllegalArgumentException::class.java) {
            ProcessCalculator.calculate(ProcessRequest(reference,
                ProcessRule.PRELIMINARY_ORDINARY, customTermEnabled = true))
        }
    }

    @Test fun fiscalMonthlyTermClipsAtFebruaryMonthEnd() {
        val common = ProcessCalculator.calculate(ProcessRequest("31/01/2027",
            ProcessRule.PRELIMINARY_COMPLEX, customTermText = "1", customTermUnit = FiscalTermUnit.MONTHS))
        val leap = ProcessCalculator.calculate(ProcessRequest("31/01/2028",
            ProcessRule.PRELIMINARY_COMPLEX, customTermText = "1", customTermUnit = FiscalTermUnit.MONTHS))
        assertEquals("28/02/2027", formatted(common.originalDue))
        assertEquals("29/02/2028", formatted(leap.originalDue))
    }

    @Test fun preliminaryReviewIsFiveBusinessDaysWithAConfiguredMondayToFridayCalendar() {
        assertEquals("17/03/2026", formatted(calculate(ProcessRule.PRELIMINARY_REVIEW).originalDue))
    }

    @Test fun judicialConclusionIsTenBusinessDays() {
        assertEquals("24/03/2026", formatted(calculate(ProcessRule.JUDICIAL_CONCLUSION).originalDue))
    }

    @Test fun ordinaryFiscalDecisionIsFifteenBusinessDays() {
        assertEquals("31/03/2026", formatted(calculate(ProcessRule.PROSECUTOR_ORDINARY).originalDue))
    }

    @Test fun complexFiscalDecisionIsThirtyBusinessDaysUnderTheDeclaredCalendar() {
        assertEquals("21/04/2026", formatted(calculate(ProcessRule.PROSECUTOR_COMPLEX).originalDue))
    }

    @Test fun declaredHolidaysAndSuspensionsAreExcludedFromBusinessDays() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PROSECUTOR_COMPLEX, nonWorkingDatesText = "02/04/2026,03/04/2026", calendarConfirmed = true))
        assertEquals("23/04/2026", formatted(result.originalDue))
        assertEquals(2, result.nonWorkingDateCount)
        assertTrue(result.calendarConfirmed)
    }

    @Test fun referenceOnWeekendStartsOnFollowingBusinessDay() {
        val result = calculate(ProcessRule.PRELIMINARY_REVIEW, "14/03/2026")
        assertEquals("16/03/2026", formatted(result.firstDay))
        assertEquals("20/03/2026", formatted(result.originalDue))
    }

    @Test fun declaredNonWorkingFirstDayIsSkippedAsWellAsTheWeekend() {
        val result = ProcessCalculator.calculate(ProcessRequest("13/03/2026",
            ProcessRule.PRELIMINARY_REVIEW, nonWorkingDatesText = "16/03/2026"))
        assertEquals("17/03/2026", formatted(result.firstDay))
        assertEquals("23/03/2026", formatted(result.originalDue))
    }

    @Test fun nonWorkingDateListAcceptsSupportedSeparatorsAndDeduplicates() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_REVIEW,
            nonWorkingDatesText = "12/03/2026; 12/03/2026\n12/03/2026,12/03/2026"))
        assertEquals("18/03/2026", formatted(result.originalDue))
        assertEquals(1, result.nonWorkingDateCount)
    }

    @Test fun everyNonWorkingDateMustBeValid() {
        for (invalid in listOf("31/02/2026", "11/03/2026,incorrecto", "1/3/2026", "2026-03-12")) {
            assertThrows(IllegalArgumentException::class.java) {
                ProcessCalculator.calculate(ProcessRequest(reference,
                    ProcessRule.PRELIMINARY_REVIEW, nonWorkingDatesText = invalid))
            }
        }
    }

    @Test fun nonWorkingDatesDoNotSilentlyModifyNaturalOrMonthlyDeadlines() {
        val preliminary = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_ORDINARY, nonWorkingDatesText = "11/03/2026;12/03/2026"))
        val complex = ProcessCalculator.calculate(ProcessRequest("30/06/2026",
            ProcessRule.COMPLEX, nonWorkingDatesText = "28/02/2027"))
        assertEquals("09/05/2026", formatted(preliminary.originalDue))
        assertEquals("28/02/2027", formatted(complex.originalDue))
    }

    @Test fun unconfirmedBusinessCalendarIsExplicitlyProvisional() {
        val result = calculate(ProcessRule.PRELIMINARY_REVIEW)
        assertFalse(result.calendarConfirmed)
        assertTrue(result.notes.any { it.contains("pendiente de verificar") })
    }

    @Test fun confirmedCalendarIsStillAttributedToTheUser() {
        val result = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_REVIEW, calendarConfirmed = true))
        assertTrue(result.notes.any { it.contains("confirmado por el usuario") })
        assertFalse(result.notes.any { it.contains("pendiente de verificar") })
    }

    @Test fun positiveFiscalAmountsHaveNoInventedLegalCapButCannotOverflowDateRange() {
        for (unit in FiscalTermUnit.entries) {
            val error = assertThrows(IllegalArgumentException::class.java) {
                ProcessCalculator.calculate(ProcessRequest(reference,
                    ProcessRule.PRELIMINARY_COMPLEX, customTermText = Int.MAX_VALUE.toString(), customTermUnit = unit))
            }
            assertTrue(error.message!!.contains("rango de cálculo"))
        }
        val longTerm = ProcessCalculator.calculate(ProcessRequest(reference,
            ProcessRule.PRELIMINARY_COMPLEX, customTermText = "400"))
        assertEquals("14/04/2027", formatted(longTerm.originalDue))
    }
}
