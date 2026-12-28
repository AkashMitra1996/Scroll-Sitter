package com.scrollsitter.app.detect

import org.junit.Assert.assertEquals
import org.junit.Test

class ShortsCounterTest {
    private val left = ShortsState.NotInShorts
    private val swiping = ShortsState.InShorts(null)
    private fun page(n: Int) = ShortsState.InShorts(n)

    private fun count(vararg states: ShortsState): Int {
        val counter = ShortsCounter()
        return states.count { counter.onState(it) == ShortsChange.NEW_SHORT }
    }

    @Test fun `normal YouTube screens are not counted`() = assertEquals(0, count(left, left))

    @Test fun `the first Short counts as soon as it opens`() = assertEquals(1, count(left, page(0)))

    @Test fun `each swipe to a new Short counts once`() =
        assertEquals(3, count(page(0), swiping, page(1), swiping, page(2)))

    @Test fun `pausing, looping and comments on the same Short do not count again`() =
        assertEquals(1, count(page(0), page(0), page(0)))

    @Test fun `a swipe that snaps back does not count`() =
        assertEquals(1, count(page(0), swiping, page(0)))

    @Test fun `swiping back to a Short already seen does not count`() =
        assertEquals(3, count(page(0), page(1), page(0), page(1), page(2)))

    @Test fun `opening Shorts again counts the new Short`() =
        assertEquals(3, count(page(0), page(1), left, page(0)))

    @Test fun `returning to the same place in the feed does not count again`() =
        assertEquals(3, count(page(0), page(1), left, page(1), page(0), page(2)))

    @Test fun `nothing counts while the page is unknown`() =
        assertEquals(0, count(swiping, swiping))

    @Test fun `returning mid-swipe still recognises the same place`() =
        assertEquals(2, count(page(0), page(1), left, swiping, page(1)))

    @Test fun `coming back to the same Short is reported without counting it`() {
        val counter = ShortsCounter()
        listOf(page(0), page(1), left).forEach(counter::onState)
        assertEquals(ShortsChange.RETURNED, counter.onState(page(1)))
        assertEquals(ShortsChange.NONE, counter.onState(page(1)))
    }

    @Test fun `a Short stopped by the limit counts when it is finally watched`() {
        val counter = ShortsCounter()
        listOf(page(0), page(1)).forEach(counter::onState)
        counter.uncountLast()
        counter.onState(left)
        assertEquals(ShortsChange.NEW_SHORT, counter.onState(page(1)))
    }
}
