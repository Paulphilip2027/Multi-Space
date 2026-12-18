package com.royaltytech.smartkeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 18, 30)
    private val accent = Color.rgb(46, 128, 255)
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSetup()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) updateStatus()
    }

    private fun showSetup() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "SMART KEYBOARD"
            textSize = 13f
            letterSpacing = .18f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Your keyboard.\nYour style."
            textSize = 32f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(16), 0, dp(10))
        })
        root.addView(TextView(this).apply {
            text = "Personalise your typing with themes, currency symbols, emojis and helpful shortcuts. Core typing works offline."
            textSize = 15f
            setTextColor(Color.LTGRAY)
        })
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(28), 0, dp(14))
        }
        root.addView(status)
        root.addView(action("1. Enable Smart Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(action("2. Choose Smart Keyboard") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        root.addView(action("Enable voice typing") {
            if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 701)
            }
        })
        root.addView(action("Keyboard settings") {
            startActivity(Intent(this, PreferencesActivity::class.java))
        })
        root.addView(TextView(this).apply {
            text = "If you skip setup, return here at any time. Android requires you to approve the keyboard yourself. Smart Keyboard does not collect or transmit what you type."
            textSize = 12f
            setTextColor(Color.rgb(165, 180, 198))
            setPadding(0, dp(22), 0, 0)
        })
        root.addView(TextView(this).apply {
            text = "By Royalty Tech Limited"
            textSize = 12f
            setTextColor(Color.rgb(165, 180, 198))
            gravity = Gravity.CENTER
            setPadding(0, dp(30), 0, 0)
        })
        // Allow setup instructions and actions to remain reachable on compact displays.
        setContentView(android.widget.ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        })
        updateStatus()
    }

    private fun updateStatus() {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_INPUT_METHODS)
            ?.contains(packageName) == true
        val selected = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.contains(packageName) == true
        status.text = when {
            selected -> "✓ Smart Keyboard is your current keyboard."
            enabled -> "Smart Keyboard is enabled. Choose it as your default keyboard."
            else -> "Setup needed: enable Smart Keyboard, then select it."
        }
    }

    private fun action(label: String, run: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(accent)
            cornerRadius = dp(14).toFloat()
        }
        setOnClickListener { run() }
        val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(54))
        p.topMargin = dp(10)
        layoutParams = p
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
