package com.royaltytech.smartkeyboard

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.graphics.drawable.GradientDrawable

class PreferencesActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard_preferences", MODE_PRIVATE) }
    private val themes = listOf(
        Theme("Midnight", "midnight", Color.rgb(18, 27, 42), Color.rgb(44, 57, 75), Color.WHITE),
        Theme("Ocean blue", "ocean", Color.rgb(8, 32, 55), Color.rgb(22, 91, 137), Color.WHITE),
        Theme("Forest green", "forest", Color.rgb(13, 38, 31), Color.rgb(35, 91, 66), Color.WHITE),
        Theme("Clean light", "light", Color.rgb(232, 238, 245), Color.rgb(255, 255, 255), Color.rgb(25, 39, 55))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(22))
            setBackgroundColor(Color.rgb(9, 18, 30))
        }
        root.addView(TextView(this).apply {
            text = "Keyboard appearance"
            textSize = 26f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Choose a built-in colour theme. Your choice is saved on this device and used by the keyboard."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(10), 0, dp(18))
        })
        val current = prefs.getString("theme", "midnight") ?: "midnight"
        themes.forEach { theme ->
            val selected = theme.id == current
            val button = Button(this).apply {
                text = (if (selected) "✓  " else "") + theme.name
                isAllCaps = false
                textSize = 16f
                setTextColor(theme.text)
                background = GradientDrawable().apply {
                    setColor(theme.key)
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(if (selected) 3 else 1), if (selected) Color.rgb(67, 156, 255) else Color.rgb(105, 122, 142))
                }
                setOnClickListener {
                    prefs.edit().putString("theme", theme.id).apply()
                    render()
                }
            }
            root.addView(button, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)).apply {
                bottomMargin = dp(10)
            })
        }
        val hapticsEnabled = prefs.getBoolean("key_haptics", false)
        val hapticButton = Button(this).apply {
            text = if (hapticsEnabled) "Key vibration: ON" else "Key vibration: OFF"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(40, 76, 112))
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener {
                prefs.edit().putBoolean("key_haptics", !hapticsEnabled).apply()
                render()
            }
        }
        root.addView(hapticButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(54)).apply {
            topMargin = dp(18)
        })
        root.addView(TextView(this).apply {
            text = "Vibration is off by default. Turn it on if you want a small tactile response when pressing keys. Your choice is saved on this device."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(7), 0, dp(4))
        })
        root.addView(TextView(this).apply {
            text = "Keyboard size"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(0, dp(22), 0, dp(8))
        })
        val currentSize = prefs.getString("key_height", "standard") ?: "standard"
        listOf("compact" to "Compact", "standard" to "Standard", "tall" to "Tall").forEach { (value, label) ->
            val selected = currentSize == value
            root.addView(Button(this).apply {
                text = (if (selected) "✓  " else "") + label
                isAllCaps = false
                textSize = 15f
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    setColor(if (selected) Color.rgb(40, 76, 112) else Color.rgb(35, 48, 65))
                    cornerRadius = dp(10).toFloat()
                    setStroke(dp(if (selected) 2 else 1), if (selected) Color.rgb(67, 156, 255) else Color.rgb(105, 122, 142))
                }
                setOnClickListener {
                    prefs.edit().putString("key_height", value).apply()
                    render()
                }
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)).apply {
                bottomMargin = dp(7)
            })
        }
        root.addView(TextView(this).apply {
            text = "Compact fits more comfortably on smaller screens; Tall gives larger keys. The setting is saved on this device."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(3), 0, dp(5))
        })
        root.addView(TextView(this).apply {
            text = "More personalisation"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(0, dp(20), 0, dp(8))
        })
        root.addView(TextView(this).apply {
            text = "Personal photo backgrounds, font styles, clipboard history and swipe typing are not included yet. They need separate implementation and testing. Core typing and bundled symbols work offline. Voice typing depends on your phone's speech-recognition service."
            textSize = 14f
            setTextColor(Color.LTGRAY)
        })
        root.addView(TextView(this).apply {
            text = "Royalty Smart Keyboard • Royalty Tech Limited"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(165, 180, 198))
            setPadding(0, dp(26), 0, 0)
        })
        // Keep every setting reachable on short screens and with larger display scaling.
        setContentView(android.widget.ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        })
    }

    private data class Theme(val name: String, val id: String, val panel: Int, val key: Int, val text: Int)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
