package com.thomaskuenneth.tkweek

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.thomaskuenneth.tkweek.procesal.ProcesalCalculatorActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcesalCalculatorTest {
    @get:Rule val compose = createEmptyComposeRule()
    private lateinit var activeScenario: ActivityScenario<ProcesalCalculatorActivity>

    private fun launch() = ActivityScenario.launch(ProcesalCalculatorActivity::class.java).also {
        activeScenario = it
    }

    private fun date(value: String = "10/03/2026") {
        compose.onNodeWithTag("reference").performScrollTo().performTextReplacement(value)
        settleKeyboard()
    }

    private fun settleKeyboard() {
        // Finish the IME resize before tapping. Insets also work when the IME is already closed
        // after activity recreation, where Espresso's legacy result receiver can time out.
        activeScenario.onActivity {
            it.currentFocus?.clearFocus()
            WindowInsetsControllerCompat(it.window, it.window.decorView).hide(WindowInsetsCompat.Type.ime())
        }
        compose.waitUntil(5_000) {
            var visible = false
            activeScenario.onActivity {
                visible = ViewCompat.getRootWindowInsets(it.window.decorView)
                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
            }
            !visible
        }
        compose.waitForIdle()
    }

    private fun calculate() {
        settleKeyboard()
        compose.onNodeWithTag("calculate").assertIsDisplayed().performClick()
    }

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }

    private fun selectRule(index: Int) {
        tap("rule_picker")
        tap("type_$index")
    }

    private fun editCalculation() {
        tap("edit_calculation")
        compose.onNodeWithTag("reference").assertExists()
        compose.onNodeWithTag("result").assertDoesNotExist()
    }

    @Test fun launcherShowsSpanishCalculatorAndOrdinaryResult() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(ProcesalCalculatorActivity::class.java.name,
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.component?.className)
        launch().use {
            compose.onNodeWithText("Calculadora de plazos procesales").assertExists()
            date()
            calculate()
            compose.onNodeWithTag("reference").assertDoesNotExist()
            compose.onNodeWithTag("result").assertTextEquals("Cuadro de plazos procesales")
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("08/07/2026")
            compose.onNodeWithText("11/03/2026").assertExists()
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
        }
    }

    @Test fun complexCalendarMonthsAndMonthEnd() {
        launch().use {
            date()
            selectRule(1)
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("10/11/2026")
            editCalculation()
            date("30/06/2026")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("28/02/2027")
        }
    }

    @Test fun onlyGrantedExtensionAddsThirtyDaysAndSurvivesRecreation() {
        launch().use { scenario ->
            date()
            selectRule(2)
            compose.onNodeWithTag("extension").assertIsNotEnabled()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("08/07/2026")
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
            editCalculation()
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            compose.onNodeWithTag("extension").performScrollTo().performTextReplacement("30")
            calculate()
            compose.onNodeWithTag("extended_due").performScrollTo().assertTextEquals("07/08/2026")
            scenario.recreate()
            compose.onNodeWithTag("extended_due").performScrollTo().assertTextEquals("07/08/2026")
            editCalculation()
            compose.onNodeWithTag("extension").assertTextContains("30")
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            calculate()
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
        }
    }

    @Test fun rejectsSixtyOneDaysWithoutShowingAResult() {
        launch().use {
            date()
            selectRule(2)
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            compose.onNodeWithTag("extension").performScrollTo().performTextReplacement("61")
            calculate()
            compose.onNodeWithTag("error").assertIsDisplayed()
                .assertTextEquals("La prórroga debe ser de 1 a 60 días naturales.")
            compose.onNodeWithTag("result").assertDoesNotExist()
        }
    }

    @Test fun editingReferenceClearsStaleResultAndRejectsImpossibleDate() {
        launch().use {
            date()
            calculate()
            compose.onNodeWithTag("result").assertExists()
            editCalculation()
            date("31/02/2026")
            compose.onNodeWithTag("result").assertDoesNotExist()
            calculate()
            compose.onNodeWithTag("error").assertIsDisplayed().assertTextContains("fecha válida", substring = true)
        }
    }

    @Test fun complexJudicialExtensionPreservesBothDeadlines() {
        launch().use {
            date()
            selectRule(3)
            compose.onNodeWithTag("extension").assertIsNotEnabled()
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            compose.onNodeWithTag("extension").performScrollTo().performTextReplacement("8")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("10/11/2026")
            compose.onNodeWithTag("extended_due").performScrollTo().assertTextEquals("10/07/2027")
        }
    }

    @Test fun preliminaryFixedAndFiscalTermsUseTheirOwnStage() {
        launch().use { scenario ->
            date()
            tap("stage_PRELIMINARY")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("09/05/2026")
            editCalculation()
            compose.onNodeWithTag("custom_enabled").performScrollTo().performClick()
            compose.onNodeWithTag("custom_term").performScrollTo().performTextReplacement("45")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("24/04/2026")
            editCalculation()
            selectRule(1)
            calculate()
            compose.onNodeWithTag("error").assertExists()
            compose.onNodeWithTag("result").assertDoesNotExist()
            compose.onNodeWithTag("custom_term").performScrollTo().performTextReplacement("1")
            settleKeyboard()
            compose.onNodeWithTag("unit_MONTHS").performScrollTo().performClick()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("10/04/2026")
            scenario.recreate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("10/04/2026")
        }
    }

    @Test fun controlDistinguishesProvisionalAndConfirmedCalendar() {
        launch().use {
            date()
            tap("stage_CONTROL")
            selectRule(1)
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("24/03/2026")
            compose.onNodeWithTag("calendar_status").assertTextContains("PROVISIONAL", substring = true)
            Espresso.pressBack()
            compose.onNodeWithTag("reference").assertTextContains("10/03/2026")
            compose.onNodeWithTag("result").assertDoesNotExist()
            // Simulated suspension for this test, not an assertion of an official holiday.
            compose.onNodeWithTag("non_working_dates").performScrollTo().performTextReplacement("19/03/2026")
            settleKeyboard()
            compose.onNodeWithTag("calendar_confirmed").performScrollTo().performClick()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("25/03/2026")
            compose.onNodeWithTag("calendar_status").assertTextContains("confirmado", substring = true)
        }
    }

    @Test fun invalidControlCalendarDoesNotBlockAChangeToNaturalDays() {
        launch().use {
            date()
            tap("stage_CONTROL")
            compose.onNodeWithTag("non_working_dates").performScrollTo().performTextReplacement("31/02/2026")
            calculate()
            compose.onNodeWithTag("error").assertExists()
            compose.onNodeWithTag("result").assertDoesNotExist()
            tap("stage_PREPARATORY")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("08/07/2026")
            compose.onNodeWithTag("calendar_status").assertDoesNotExist()
        }
    }
}
