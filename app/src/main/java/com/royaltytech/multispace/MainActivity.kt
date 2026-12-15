package com.royaltytech.multispace

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val background = Color.rgb(7, 19, 15)
    private val surface = Color.rgb(15, 34, 27)
    private val green = Color.rgb(54, 211, 153)
    private val muted = Color.rgb(160, 181, 170)
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        showHome()
    }

    private fun baseScreen(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(this@MainActivity.background)
            setPadding(dp(20), dp(22), dp(20), dp(20))
        }
    }

    private fun showHome() {
        root = baseScreen()
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(text("MULTISPACE", 13, green, true).apply {
            letterSpacing = 0.18f
        })
        content.addView(text("Make your phone\nfeel brand new.", 30, Color.WHITE, true).apply {
            setPadding(0, dp(12), 0, dp(8))
        })
        content.addView(text("A personal space for your apps, style and moving wallpapers.", 14, muted, false))

        val hero = panel().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        hero.addView(text("WALLPAPER OF THE DAY", 11, green, true))
        hero.addView(text("Nature in Motion", 23, Color.WHITE, true).apply {
            setPadding(0, dp(9), 0, dp(4))
        })
        hero.addView(text("Discover short cinematic videos that bring your screen to life.", 13, muted, false))
        hero.addView(actionButton("Explore video wallpapers") { showWallpapers() })
        content.addView(hero, margin(top = 24, bottom = 18))

        content.addView(text("YOUR MULTISPACE", 12, muted, true).apply {
            setPadding(0, dp(8), 0, dp(10))
        })
        content.addView(actionButton("Moving wallpapers", "Browse video wallpaper collections") { showWallpapers() })
        content.addView(actionButton("Personalise home screen", "Themes, icons and widgets — coming in stages") {
            showNotice("Personalisation", "Home-screen customisation is planned for the next development stage.")
        })
        content.addView(actionButton("SmartBoost", "Device information and storage tools — planned") {
            showNotice("SmartBoost", "We will add safe device information and storage tools after the launcher foundation.")
        })
        content.addView(actionButton("BoomSound", "Audio enhancements — planned") {
            showNotice("BoomSound", "Audio effects depend on Android and device support. This feature is planned.")
        })

        content.addView(text("Built by Royalty Tech Limited", 12, muted, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(26), 0, dp(8))
        })
        root.addView(scroll)
        setContentView(root)
    }

    private fun showWallpapers() {
        root = baseScreen()
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        content.addView(actionButton("←  Back to MultiSpace") { showHome() })
        content.addView(text("Living Wallpapers", 28, Color.WHITE, true).apply {
            setPadding(0, dp(18), 0, dp(6))
        })
        content.addView(text("Short, looping video scenes for your phone. The first gallery is being prepared.", 14, muted, false))
        content.addView(text("EXPLORE COLLECTIONS", 12, green, true).apply {
            setPadding(0, dp(22), 0, dp(10))
        })

        val categories = listOf(
            "African heritage" to "Ancient kingdoms, legends, hunters and cultural scenes",
            "Christian scenes" to "Peaceful cinematic scenes inspired by faith",
            "Fire & elements" to "Flames, embers, rain, lightning and smoke",
            "Nature in motion" to "Waterfalls, rivers, oceans and forests",
            "Wildlife" to "Lions, eagles, horses and other animals",
            "Anime worlds" to "Colourful animated scenes and fantasy landscapes",
            "Modern life" to "Futuristic cities, cars and beautiful architecture"
        )
        categories.forEach { (name, description) ->
            content.addView(actionButton(name, description) {
                showNotice(name, "The $name collection is reserved in the gallery. Video files and previews will be added in a later stage.")
            })
        }
        root.addView(scroll)
        setContentView(root)
    }

    private fun showNotice(title: String, message: String) {
        root = baseScreen()
        root.addView(text(title, 26, Color.WHITE, true))
        root.addView(text(message, 15, muted, false).apply {
            setPadding(0, dp(14), 0, dp(22))
        })
        root.addView(actionButton("Back to MultiSpace") { showHome() })
        setContentView(root)
    }

    private fun actionButton(title: String, subtitle: String? = null, onClick: () -> Unit): LinearLayout {
        val card = panel().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        card.addView(text(title, 16, Color.WHITE, true))
        if (subtitle != null) {
            card.addView(text(subtitle, 12, muted, false).apply {
                setPadding(0, dp(5), 0, 0)
            })
        }
        return card.apply { layoutParams = margin(bottom = 10) }
    }

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        background = rounded(surface, 20)
    }

    private fun actionButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.rgb(5, 24, 17))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(green, 16)
            setOnClickListener { onClick() }
            layoutParams = margin(top = 16)
        }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun margin(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
