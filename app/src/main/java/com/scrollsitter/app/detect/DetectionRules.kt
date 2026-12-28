package com.scrollsitter.app.detect

/** Everything that depends on another app's internals. When an app update breaks counting, fix it here. */
object DetectionRules {
    object YouTube {
        const val PACKAGE = "com.google.android.youtube"

        /** The vertical list that holds one Short per page. */
        const val SHORTS_PAGER_ID = "$PACKAGE:id/reel_recycler"
    }
}
