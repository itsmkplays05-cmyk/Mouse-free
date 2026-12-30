package com.mousefree.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.widget.TextView

class SettingsActivity : Activity() {
    private lateinit var text: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        text = TextView(this)
        text.gravity = Gravity.CENTER
        text.textSize = 22f
        setContentView(text)
        show(getSharedPreferences(PREFS, MODE_PRIVATE).getInt(KEY, DEFAULT_KEY))
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_HOME ||
            code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN
        ) return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(KEY, code).apply()
            show(code)
        }
        return true
    }

    private fun show(code: Int) {
        val name = KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_")
        text.text = "Toggle key: $name\n\nबदलने के लिए कीबोर्ड की कोई भी key दबाएँ"
    }
}
