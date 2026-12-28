package com.scrollsitter.app

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import android.widget.TextView

/** A small count drawn over Shorts. It takes no touches, so it never gets in YouTube's way. */
class CountBubble(private val context: Context) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: TextView? = null

    fun show(count: Int) {
        val bubble = view ?: createView().also {
            windowManager.addView(it, layoutParams())
            view = it
        }
        bubble.text = count.toString()
        bubble.contentDescription = context.resources.getQuantityString(R.plurals.shorts_today, count, count)
    }

    fun hide() {
        view?.let(windowManager::removeView)
        view = null
    }

    private fun createView() = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
        setTextColor(context.getColor(R.color.navy))
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        minWidth = dp(44)
        setPadding(dp(12), dp(6), dp(12), dp(6))
        background = GradientDrawable().apply {
            setColor(context.getColor(R.color.mustard))
            cornerRadius = dp(18).toFloat()
        }
    }

    private fun layoutParams() = LayoutParams(
        LayoutParams.WRAP_CONTENT,
        LayoutParams.WRAP_CONTENT,
        LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        y = dp(16)
    }

    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
}
