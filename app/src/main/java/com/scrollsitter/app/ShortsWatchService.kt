package com.scrollsitter.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.scrollsitter.app.detect.ShortsChange
import com.scrollsitter.app.detect.ShortsCounter
import com.scrollsitter.app.detect.ShortsDetector
import com.scrollsitter.app.detect.ShortsState
import com.scrollsitter.app.detect.YouTubeShortsDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ShortsWatchService : AccessibilityService() {
    private class Watcher(val detector: ShortsDetector, val counter: ShortsCounter = ShortsCounter())

    private val watchers = listOf(YouTubeShortsDetector()).associate { it.packageName to Watcher(it) }
    private val bubble by lazy { CountBubble(this) }
    private var scope: CoroutineScope? = null
    private var agreed = false
    private var todayCount = 0
    private var bubbleJob: Job? = null
    private var pausing = false

    override fun onServiceConnected() {
        connected.value = true
        val scope = MainScope().also { scope = it }
        scope.launch {
            combine(app.settings.settings.map { it.agreed }.distinctUntilChanged(), app.days.today) { agreed, _ -> agreed }
                .collect {
                    agreed = it
                    if (it) app.days.ensureToday()
                }
        }
        scope.launch {
            combine(app.days.days, app.days.today) { days, today -> days.find { it.epochDay == today.toEpochDay() } }
                .collect {
                    todayCount = it?.shorts ?: 0
                    if (bubbleJob?.isActive == true) bubble.show(todayCount)
                }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!agreed || pausing) return
        val root = rootInActiveWindow ?: return
        // The active window can already belong to another app; never look inside those.
        if (root.packageName != event.packageName) return
        val watcher = watcherFor(root) ?: return

        val state = watcher.detector.detect(event, root)
        val change = watcher.counter.onState(state)
        if (BuildConfig.DEBUG) Diagnostics.record(event, root, state, change)
        if (state is ShortsState.InShorts) showBubble() else hideBubble()
        if (change != ShortsChange.NONE) {
            scope?.launch { if (app.days.onShortsChange(change)) pause(watcher, change) }
        }
    }

    /** Leaves Shorts but not YouTube, then shows the pause screen. */
    private suspend fun pause(watcher: Watcher, change: ShortsChange) {
        if (pausing) return
        pausing = true
        try {
            hideBubble()
            if (change == ShortsChange.NEW_SHORT) watcher.counter.uncountLast()
            // The first Back may only close comments, so try again before giving up on YouTube.
            for (attempt in 1..3) {
                if (!isShortsOnScreen()) break
                performGlobalAction(GLOBAL_ACTION_BACK)
                delay(600)
            }
            if (isShortsOnScreen()) performGlobalAction(GLOBAL_ACTION_HOME)
            watcher.counter.onState(ShortsState.NotInShorts)
            startActivity(Intent(this, PauseActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } finally {
            pausing = false
        }
    }

    private fun showBubble() {
        if (bubbleJob?.isActive == true) return
        bubble.show(todayCount)
        // Events only arrive from YouTube, so leaving it for another app has to be noticed by looking.
        bubbleJob = scope?.launch {
            do delay(500) while (isShortsOnScreen())
            bubble.hide()
        }
    }

    private fun hideBubble() {
        bubbleJob?.cancel()
        bubble.hide()
    }

    private fun watcherFor(root: AccessibilityNodeInfo) = watchers[root.packageName?.toString()]

    private fun isShortsOnScreen(): Boolean {
        val root = rootInActiveWindow ?: return false
        return watcherFor(root)?.detector?.detect(null, root) is ShortsState.InShorts
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        connected.value = false
        hideBubble()
        scope?.cancel()
        return super.onUnbind(intent)
    }

    companion object {
        /** Whether Android is running the service right now. */
        val connected = MutableStateFlow(false)
    }
}
