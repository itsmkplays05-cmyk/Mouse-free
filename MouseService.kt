package com.mousefree.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

const val PREFS = "mousefree"
const val KEY = "toggle_key"
const val DEFAULT_KEY = KeyEvent.KEYCODE_F8

class MouseService : AccessibilityService() {
    private var holder: View? = null

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val bound = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(KEY, DEFAULT_KEY)
        if (event.keyCode != bound) return false
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            if (holder == null) free() else release()
        }
        return true
    }

    /** A 1px focusable window takes focus, so Android drops the game's pointer capture. */
    private fun free() {
        val view = object : View(this) {
            private var hadFocus = false
            override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
                super.onWindowFocusChanged(hasWindowFocus)
                if (hasWindowFocus) hadFocus = true
                // User clicked back into the game: reset the toggle state
                else if (hadFocus) post { if (holder === this) release() }
            }
        }
        @Suppress("DEPRECATION")
        view.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN

        val params = WindowManager.LayoutParams(
            1, 1,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        windowManager().addView(view, params)
        holder = view
        Toast.makeText(this, "Mouse FREE", Toast.LENGTH_SHORT).show()
    }

    private fun release() {
        val view = holder ?: return
        holder = null
        windowManager().removeView(view)
        Toast.makeText(this, "Mouse GAME", Toast.LENGTH_SHORT).show()
    }

    private fun windowManager() = getSystemService(Context.WINDOW_SERVICE) as WindowManager

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        release()
        super.onDestroy()
    }
}
