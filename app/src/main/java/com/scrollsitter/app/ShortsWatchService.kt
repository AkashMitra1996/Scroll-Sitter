package com.scrollsitter.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.scrollsitter.app.detect.ShortsCounter
import com.scrollsitter.app.detect.ShortsDetector
import com.scrollsitter.app.detect.YouTubeShortsDetector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** shortcut: kept in memory for the prototype, lost if the process dies. Replace with Room next. */
object WatchState {
    val connected = MutableStateFlow(false)
    val count = MutableStateFlow(0)
}

class ShortsWatchService : AccessibilityService() {
    private val watchers: Map<String, Pair<ShortsDetector, ShortsCounter>> =
        listOf(YouTubeShortsDetector()).associate { it.packageName to (it to ShortsCounter()) }
    private var toast: Toast? = null

    override fun onServiceConnected() {
        WatchState.connected.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val root = rootInActiveWindow ?: return
        // The active window can already belong to another app; never look inside those.
        if (root.packageName != event.packageName) return
        val (detector, counter) = watchers[root.packageName?.toString()] ?: return

        val state = detector.detect(event, root)
        val counted = counter.onState(state)
        if (BuildConfig.DEBUG) Diagnostics.record(event, root, state, counted)
        if (counted) {
            WatchState.count.update { it + 1 }
            showCount()
        }
    }

    /** Prototype only: the bubble replaces this. */
    private fun showCount() {
        toast?.cancel()
        toast = Toast.makeText(this, getString(R.string.toast_count, WatchState.count.value), Toast.LENGTH_SHORT)
            .also { it.show() }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        WatchState.connected.value = false
        return super.onUnbind(intent)
    }
}
