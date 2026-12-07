package com.thomaskuenneth.tkweek

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.thomaskuenneth.tkweek.procesal.ProcesalCalculatorActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProcesalCalculatorTest {
    @get:Rule val compose = createEmptyComposeRule()

    private fun launch() = ActivityScenario.launch(ProcesalCalculatorActivity::class.java)

    private fun date(value: String = "10/03/2026") {
        compose.onNodeWithTag("reference").performScrollTo().performTextReplacement(value)
    }

    private fun calculate() {
        compose.onNodeWithTag("calculate").performScrollTo().performClick()
    }

    @Test fun launcherShowsSpanishCalculatorAndOrdinaryResult() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(ProcesalCalculatorActivity::class.java.name,
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.component?.className)
        launch().use {
            compose.onNodeWithText("Calculadora de plazos procesales").assertExists()
            date()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("08/07/2026")
            compose.onNodeWithText("11/03/2026").assertExists()
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
        }
    }

    @Test fun complexCalendarMonthsAndMonthEnd() {
        launch().use {
            date()
            compose.onNodeWithTag("type_1").performScrollTo().performClick()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("10/11/2026")
            date("30/06/2026")
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("28/02/2027")
        }
    }

    @Test fun onlyGrantedExtensionAddsThirtyDaysAndSurvivesRecreation() {
        launch().use { scenario ->
            date()
            compose.onNodeWithTag("type_2").performScrollTo().performClick()
            compose.onNodeWithTag("extension").assertIsNotEnabled()
            calculate()
            compose.onNodeWithTag("original_due").performScrollTo().assertTextEquals("08/07/2026")
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            compose.onNodeWithTag("extension").performScrollTo().performTextReplacement("30")
            calculate()
            compose.onNodeWithTag("extended_due").performScrollTo().assertTextEquals("07/08/2026")
            scenario.recreate()
            compose.onNodeWithTag("extended_due").performScrollTo().assertTextEquals("07/08/2026")
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            calculate()
            compose.onNodeWithTag("extended_due").assertDoesNotExist()
        }
    }

    @Test fun rejectsSixtyOneDaysWithoutShowingAResult() {
        launch().use {
            date()
            compose.onNodeWithTag("type_2").performScrollTo().performClick()
            compose.onNodeWithTag("granted").performScrollTo().performClick()
            compose.onNodeWithTag("extension").performScrollTo().performTextReplacement("61")
            calculate()
            compose.onNodeWithTag("error").performScrollTo()
                .assertTextEquals("La prórroga debe ser de 1 a 60 días naturales.")
            compose.onNodeWithTag("result").assertDoesNotExist()
        }
    }

    @Test fun editingReferenceClearsStaleResultAndRejectsImpossibleDate() {
        launch().use {
            date()
            calculate()
            compose.onNodeWithTag("result").assertExists()
            date("31/02/2026")
            compose.onNodeWithTag("result").assertDoesNotExist()
            calculate()
            compose.onNodeWithTag("error").performScrollTo().assertTextContains("fecha válida", substring = true)
        }
    }
}
