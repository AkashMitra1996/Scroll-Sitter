package com.scrollsitter.app.detect

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** One implementation per app. Implementations must never read text or content descriptions. */
interface ShortsDetector {
    val packageName: String

    fun detect(event: AccessibilityEvent, root: AccessibilityNodeInfo): ShortsState
}
