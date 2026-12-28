package com.scrollsitter.app

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.scrollsitter.app.data.UserSettings
import com.scrollsitter.app.detect.DetectionRules
import com.scrollsitter.app.ui.DisclosureScreen
import com.scrollsitter.app.ui.EnableScreen
import com.scrollsitter.app.ui.GoalScreen
import com.scrollsitter.app.ui.HomeScreen
import com.scrollsitter.app.ui.LimitScreen
import com.scrollsitter.app.ui.PlanScreen
import com.scrollsitter.app.ui.PrivacyScreen
import com.scrollsitter.app.ui.ScrollsitterTheme
import com.scrollsitter.app.ui.WelcomeScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Screen { WELCOME, GOAL, LIMIT, DISCLOSURE, ENABLE, HOME, PLAN, PRIVACY }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by app.settings.settings.collectAsState(null)
            ScrollsitterTheme { settings?.let { Screens(it) } }
        }
    }

    override fun onResume() {
        super.onResume()
        app.days.refreshDate()
    }

    @Composable
    private fun Screens(settings: UserSettings) {
        var screen by rememberSaveable { mutableStateOf(if (settings.onboarded) Screen.HOME else Screen.WELCOME) }
        val connected by ShortsWatchService.connected.collectAsState()
        val on = connected && settings.agreed
        val today by app.days.today.collectAsState()
        val days by app.days.days.collectAsState(emptyList())

        fun finishSetup() {
            lifecycleScope.launch { app.settings.setOnboarded() }
            screen = Screen.HOME
        }

        BackHandler(enabled = screen != Screen.WELCOME && screen != Screen.HOME) {
            screen = when (screen) {
                Screen.GOAL -> Screen.WELCOME
                Screen.LIMIT -> Screen.GOAL
                Screen.DISCLOSURE -> if (settings.onboarded) Screen.HOME else Screen.LIMIT
                Screen.ENABLE -> Screen.DISCLOSURE
                else -> Screen.HOME
            }
        }

        when (screen) {
            Screen.WELCOME -> WelcomeScreen { screen = Screen.GOAL }
            Screen.GOAL -> GoalScreen(settings) { goal, minutes ->
                lifecycleScope.launch { app.settings.setGoal(goal, minutes) }
                screen = Screen.LIMIT
            }
            Screen.LIMIT -> LimitScreen(settings) { limit ->
                lifecycleScope.launch { app.days.setDailyLimit(limit) }
                screen = Screen.DISCLOSURE
            }
            Screen.DISCLOSURE -> DisclosureScreen(
                onAgree = {
                    lifecycleScope.launch { app.settings.setAgreed() }
                    screen = Screen.ENABLE
                },
                onNotNow = ::finishSetup,
            )
            Screen.ENABLE -> EnableScreen(
                on = on,
                shorts = days.find { it.epochDay == today.toEpochDay() }?.shorts ?: 0,
                onOpenSettings = ::openAccessibilitySettings,
                onOpenYouTube = ::openYouTube,
                onDone = ::finishSetup,
            )
            Screen.HOME -> {
                // Android reconnects the service shortly after the app starts, so wait before warning.
                var waited by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(1_500)
                    waited = true
                }
                HomeScreen(
                    days = days,
                    today = today,
                    dailyLimit = settings.dailyLimit,
                    showOffWarning = waited && !on,
                    onTurnOn = { screen = Screen.DISCLOSURE },
                    onEditPlan = { screen = Screen.PLAN },
                    onPrivacy = { screen = Screen.PRIVACY },
                )
            }
            Screen.PLAN -> PlanScreen(settings) { goal, minutes, limit ->
                lifecycleScope.launch {
                    app.settings.setGoal(goal, minutes)
                    app.days.setDailyLimit(limit)
                }
                screen = Screen.HOME
            }
            Screen.PRIVACY -> PrivacyScreen(
                onOpenSettings = ::openAccessibilitySettings,
                onCopyReport = if (BuildConfig.DEBUG) ::copyReport else null,
                onBack = { screen = Screen.HOME },
            )
        }
    }

    private fun openAccessibilitySettings() = startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    private fun openYouTube() {
        try {
            startActivity(packageManager.getLaunchIntentForPackage(DetectionRules.YouTube.PACKAGE) ?: throw ActivityNotFoundException())
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.youtube_missing, Toast.LENGTH_LONG).show()
        }
    }

    private fun copyReport() {
        val version = try {
            packageManager.getPackageInfo(DetectionRules.YouTube.PACKAGE, 0).versionName
        } catch (_: PackageManager.NameNotFoundException) {
            "not found"
        }
        getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("Scrollsitter report", Diagnostics.report(version)))
    }
}
