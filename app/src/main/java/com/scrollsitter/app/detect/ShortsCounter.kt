package com.scrollsitter.app.detect

sealed interface ShortsState {
    data object NotInShorts : ShortsState

    /** [page] is the position in the feed, or null while swiping or when it can't be read. */
    data class InShorts(val page: Int?) : ShortsState
}

/** Counts each position in a Shorts feed once. It never needs to know which video is showing. */
class ShortsCounter {
    private val seenPages = mutableSetOf<Int>()
    private var lastPage: Int? = null
    private var newVisit = true

    /** Returns true when [state] shows a Short that has not been counted yet. */
    fun onState(state: ShortsState): Boolean {
        if (state !is ShortsState.InShorts) {
            newVisit = true
            return false
        }
        val page = state.page ?: return false
        // shortcut: a feed closed and resumed on its first Short counts that Short again, because
        // new feeds also start at 0. Upgrade if a feed identity that isn't video content turns up.
        val resumed = page > 0 && page == lastPage
        if (newVisit && !resumed) seenPages.clear()
        newVisit = false
        lastPage = page
        return seenPages.add(page)
    }
}
