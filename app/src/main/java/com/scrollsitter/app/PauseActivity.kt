package com.scrollsitter.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.scrollsitter.app.data.EXTRA_TIMES_PER_DAY
import com.scrollsitter.app.ui.PauseScreen
import com.scrollsitter.app.ui.ScrollsitterTheme
import kotlinx.coroutines.launch

/** Shown over YouTube once Shorts has been left. Closing it returns to the rest of YouTube. */
class PauseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by app.settings.settings.collectAsState(null)
            val days by app.days.days.collectAsState(null)
            val today by app.days.today.collectAsState()
            ScrollsitterTheme {
                val userSettings = settings ?: return@ScrollsitterTheme
                val allDays = days ?: return@ScrollsitterTheme
                val used = allDays.find { it.epochDay == today.toEpochDay() }?.extraTimesUsed ?: 0
                PauseScreen(
                    settings = userSettings,
                    extraTimesLeft = EXTRA_TIMES_PER_DAY - used,
                    onDoItNow = {
                        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                        finish()
                    },
                    onExtraTime = {
                        lifecycleScope.launch {
                            app.days.useExtraTime()
                            finish()
                        }
                    },
                    onBackToYouTube = ::finish,
                )
            }
        }
    }
}
