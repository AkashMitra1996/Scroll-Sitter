package com.scrollsitter.app.detect

sealed interface ShortsState {
    data object NotInShorts : ShortsState

    /** [page] is the position in the feed, or null while swiping or when it can't be read. */
    data class InShorts(val page: Int?) : ShortsState
}

enum class ShortsChange {
    NONE,
    NEW_SHORT,

    /** Shorts was reopened on a Short that is already counted. */
    RETURNED,
}

/** Counts each position in a Shorts feed once. It never needs to know which video is showing. */
class ShortsCounter {
    private val seenPages = mutableSetOf<Int>()
    private var lastPage: Int? = null
    private var newVisit = true

    fun onState(state: ShortsState): ShortsChange {
        if (state !is ShortsState.InShorts) {
            newVisit = true
            return ShortsChange.NONE
        }
        val page = state.page ?: return ShortsChange.NONE
        // shortcut: a feed closed and resumed on its first Short counts that Short again, because
        // new feeds also start at 0. Upgrade if a feed identity that isn't video content turns up.
        val resumed = newVisit && page > 0 && page == lastPage
        if (newVisit && !resumed) seenPages.clear()
        newVisit = false
        lastPage = page
        return when {
            seenPages.add(page) -> ShortsChange.NEW_SHORT
            resumed -> ShortsChange.RETURNED
            else -> ShortsChange.NONE
        }
    }

    /** For a Short that was stopped before it could be watched. */
    fun uncountLast() {
        seenPages.remove(lastPage)
    }
}
