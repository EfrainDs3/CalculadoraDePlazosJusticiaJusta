package com.thomaskuenneth.tkweek.procesal

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import org.json.JSONObject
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
        val preferences = getPreferences(MODE_PRIVATE)
        val brand = JSONObject(assets.open("brand.json").bufferedReader().use { it.readText() })
        val brandName = brand.optString("brandName")
        val publicPageUrl = brand.optString("publicPageUrl")
        setContent {
            var showIntro by remember { mutableStateOf(savedInstanceState == null) }
            var overrideDark by remember {
                mutableStateOf(if (preferences.contains("dark_mode")) preferences.getBoolean("dark_mode", false) else null)
            }
            val systemDark = isSystemInDarkTheme()
            val darkMode = overrideDark ?: systemDark
            LaunchedEffect(darkMode) {
                val style = if (darkMode) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, BrandIdentity.Plum.toArgb())
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            MaterialTheme(colorScheme = if (darkMode) BrandIdentity.dark else BrandIdentity.light,
                typography = BrandIdentity.typography) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (showIntro) {
                        LogoTransition(brandName, darkMode) { showIntro = false }
                    } else {
                        ProcessCalculatorScreen(brandName, publicPageUrl, darkMode) {
                            overrideDark = !darkMode
                            preferences.edit().putBoolean("dark_mode", !darkMode).apply()
                        }
                    }
                }
            }
        }
    }
}
