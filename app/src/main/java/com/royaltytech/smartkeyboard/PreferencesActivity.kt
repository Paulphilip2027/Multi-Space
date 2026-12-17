package com.royaltytech.smartkeyboard

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class PreferencesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(22))
            setBackgroundColor(Color.rgb(9, 18, 30))
        }
        root.addView(TextView(this).apply {
            text = "Smart Keyboard settings"
            textSize = 25f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "This first build provides the keyboard setup and core typing foundation. Theme selection, personal photo backgrounds, advanced fonts, clipboard tools and media collections will be added in later tested stages."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(18), 0, 0)
        })
        root.addView(TextView(this).apply {
            text = "Offline symbols include Nigerian Naira ₦, dollar $, pound £, euro €, yen ¥, rupee ₹, cedi ₵, won ₩, ruble ₽ and more."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, dp(18), 0, 0)
        })
        setContentView(root)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
