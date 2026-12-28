package com.scrollsitter.app

import android.os.Build
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.scrollsitter.app.detect.ShortsChange
import com.scrollsitter.app.detect.ShortsState

/**
 * Debug builds only. Records layout IDs, class names and list positions so broken rules can be
 * repaired. Must never record text or content descriptions.
 */
object Diagnostics {
    private const val MAX_LINES = 200
    private const val MAX_NODES = 400
    private val lines = ArrayDeque<String>()
    private var layout = ""
    private var layoutAt = 0L

    fun record(event: AccessibilityEvent, root: AccessibilityNodeInfo, state: ShortsState, change: ShortsChange) {
        val scrolled = event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED
        val line = buildString {
            append(AccessibilityEvent.eventTypeToString(event.eventType))
            if (scrolled) append(" ${event.source?.viewIdResourceName} ${event.fromIndex}..${event.toIndex}")
            append(" -> $state")
            if (change != ShortsChange.NONE) append(" $change")
        }
        if (line != lines.lastOrNull()) lines.addLast(line)
        if (lines.size > MAX_LINES) lines.removeFirst()

        val now = SystemClock.elapsedRealtime()
        if (scrolled && now - layoutAt > 2_000) {
            layoutAt = now
            layout = describe(root)
        }
    }

    fun report(youTubeVersion: String?) = buildString {
        appendLine("Scrollsitter ${BuildConfig.VERSION_NAME}, Android ${Build.VERSION.RELEASE}, ${Build.MODEL}")
        appendLine("YouTube $youTubeVersion")
        appendLine("--- events")
        lines.forEach { appendLine(it) }
        appendLine("--- layout at last scroll")
        append(layout)
    }

    private fun describe(root: AccessibilityNodeInfo) = buildString {
        var nodes = 0
        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (nodes++ >= MAX_NODES) return
            append(" ".repeat(depth))
            append("${node.className} ${node.viewIdResourceName ?: "-"}")
            node.collectionItemInfo?.let { append(" row=${it.rowIndex}") }
            if (!node.isVisibleToUser) append(" hidden")
            appendLine()
            for (i in 0 until node.childCount) node.getChild(i)?.let { visit(it, depth + 1) }
        }
        visit(root, 0)
    }
}
