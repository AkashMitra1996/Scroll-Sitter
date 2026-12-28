package com.scrollsitter.app.detect

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.scrollsitter.app.detect.DetectionRules.YouTube

class YouTubeShortsDetector : ShortsDetector {
    override val packageName = YouTube.PACKAGE

    override fun detect(event: AccessibilityEvent?, root: AccessibilityNodeInfo): ShortsState {
        val pager = root.findAccessibilityNodeInfosByViewId(YouTube.SHORTS_PAGER_ID)
            .orEmpty()
            .firstOrNull { it.refresh() && it.isVisibleToUser }
            ?: return ShortsState.NotInShorts
        return ShortsState.InShorts(pageFromScroll(event) ?: pageFromTree(pager))
    }

    private fun pageFromScroll(event: AccessibilityEvent?): Int? {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return null
        if (event.source?.viewIdResourceName != YouTube.SHORTS_PAGER_ID) return null
        return event.fromIndex.takeIf { it >= 0 && it == event.toIndex }
    }

    /** Two visible pages means the user is mid-swipe, so the page is unknown. */
    private fun pageFromTree(pager: AccessibilityNodeInfo): Int? =
        (0 until pager.childCount)
            .mapNotNull { pager.getChild(it) }
            .filter { it.refresh() && it.isVisibleToUser }
            .singleOrNull()
            ?.collectionItemInfo?.rowIndex
            ?.takeIf { it >= 0 }
}
