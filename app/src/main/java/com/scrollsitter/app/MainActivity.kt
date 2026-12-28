package com.scrollsitter.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scrollsitter.app.detect.DetectionRules

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    PrototypeScreen(
                        onOpenSettings = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                        onCopyReport = ::copyReport,
                    )
                }
            }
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

@Composable
private fun PrototypeScreen(onOpenSettings: () -> Unit, onCopyReport: () -> Unit) {
    val connected by WatchState.connected.collectAsState()
    val count by WatchState.count.collectAsState()
    Column(
        Modifier.verticalScroll(rememberScrollState()).safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Text(pluralStringResource(R.plurals.shorts_counted, count, count), style = MaterialTheme.typography.displaySmall)
        Text(stringResource(if (connected) R.string.status_on else R.string.status_off))
        Text(stringResource(R.string.service_description))
        Button(onClick = onOpenSettings) { Text(stringResource(R.string.open_settings)) }
        OutlinedButton(onClick = { WatchState.count.value = 0 }) { Text(stringResource(R.string.reset)) }
        if (BuildConfig.DEBUG) {
            OutlinedButton(onClick = onCopyReport) { Text(stringResource(R.string.copy_report)) }
            Text(stringResource(R.string.report_note), style = MaterialTheme.typography.bodySmall)
        }
    }
}
