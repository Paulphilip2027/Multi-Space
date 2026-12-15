package com.royaltytech.multispace

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.GridLayout
import android.widget.Toast
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
    private val background = Color.rgb(7, 19, 15)
    private val surface = Color.rgb(15, 34, 27)
    private val green = Color.rgb(54, 211, 153)
    private val muted = Color.rgb(160, 181, 170)
    private lateinit var root: LinearLayout
    private var installedApps: List<android.content.pm.ResolveInfo> = emptyList()
    private lateinit var appList: LinearLayout
    private lateinit var emptyMessage: TextView
    private val pinnedApps = mutableSetOf<String>()
    private var showingHome = true
    private var firstAppPackage: String? = null
    private var secondAppPackage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        pinnedApps.addAll(getSharedPreferences("multispace", MODE_PRIVATE).getStringSet("pinned_apps", emptySet()) ?: emptySet())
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
        showingHome = true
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
        content.addView(text("QUICK LAUNCH", 11, green, true).apply {
            setPadding(0, dp(8), 0, dp(10))
        })
        val pinnedGrid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }
        val pinned = loadInstalledApps().filter { pinnedApps.contains(it.activityInfo.packageName) }
        if (pinned.isEmpty()) {
            content.addView(text("Pin your favourite apps from the app drawer to keep them here.", 13, muted, false).apply {
                setPadding(0, 0, 0, dp(12))
            })
        } else {
            pinned.forEach { app ->
                val tile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(5), dp(10), dp(5), dp(10))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { launchApp(app.activityInfo.packageName) }
                    setOnLongClickListener {
                        pinnedApps.remove(app.activityInfo.packageName)
                        savePinnedApps()
                        Toast.makeText(this@MainActivity, "Removed from Quick Launch", Toast.LENGTH_SHORT).show()
                        showHome()
                        true
                    }
                }
                tile.addView(ImageView(this).apply {
                    setImageDrawable(app.loadIcon(packageManager))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }, LinearLayout.LayoutParams(dp(42), dp(42)))
                tile.addView(text(app.loadLabel(packageManager).toString(), 10, Color.WHITE, true).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setPadding(0, dp(5), 0, 0)
                })
                pinnedGrid.addView(tile, GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
            }
            content.addView(pinnedGrid, margin(bottom = 12))
        }
        content.addView(actionButton("Multi-window", "Choose two apps and set up Android split-screen") { showMultiWindow() })
        content.addView(actionButton("Open app drawer", "Search and launch apps installed on this phone") { showAppDrawer() })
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

    private fun showMultiWindow() {
        showingHome = false
        root = baseScreen()
        root.addView(actionButton("←  Back to MultiSpace") { showHome() })
        root.addView(text("Two apps. One screen.", 27, Color.WHITE, true).apply {
            setPadding(0, dp(18), 0, dp(8))
        })
        root.addView(text("Choose the two apps you want to use together.", 14, muted, false))
        val firstName = selectedAppName(firstAppPackage) ?: "Choose first app"
        val secondName = selectedAppName(secondAppPackage) ?: "Choose second app"
        root.addView(actionButton("APP 1  ·  $firstName", "Tap to select the first app") { showAppPicker(1) })
        root.addView(actionButton("APP 2  ·  $secondName", "Tap to select the second app") { showAppPicker(2) })
        val ready = firstAppPackage != null && secondAppPackage != null &&
            firstAppPackage != secondAppPackage
        root.addView(actionButton(
            if (ready) "Continue to split-screen setup" else "Select two different apps first",
            "Android controls the actual split-screen windows"
        ) {
            if (firstAppPackage == null || secondAppPackage == null) {
                Toast.makeText(this, "Please choose both apps", Toast.LENGTH_SHORT).show()
            } else if (firstAppPackage == secondAppPackage) {
                Toast.makeText(this, "Choose two different apps", Toast.LENGTH_SHORT).show()
            } else {
                showSplitScreenInstructions()
            }
        })
        root.addView(text(
            "Important: MultiSpace can prepare and launch your chosen apps, but Android itself decides whether split-screen is available. Some phone software may not offer it.",
            12, muted, false
        ).apply { setPadding(0, dp(18), 0, 0) })
        setContentView(root)
    }

    private fun selectedAppName(packageName: String?): String? {
        if (packageName == null) return null
        return try {
            val app = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(app).toString()
        } catch (_: Exception) { null }
    }

    private fun showAppPicker(slot: Int) {
        showingHome = false
        root = baseScreen()
        root.addView(actionButton("←  Back to two-app setup") { showMultiWindow() })
        root.addView(text(if (slot == 1) "Choose first app" else "Choose second app", 25, Color.WHITE, true)
            .apply { setPadding(0, dp(16), 0, dp(8)) })
        val search = EditText(this).apply {
            hint = "Search installed apps"
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(surface, 14)
        }
        root.addView(search, margin(top = 12, bottom = 12))
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        val apps = loadInstalledApps()
        fun render(filter: String) {
            list.removeAllViews()
            apps.filter { it.loadLabel(packageManager).toString().contains(filter.trim(), true) }
                .forEach { app ->
                    val item = actionButton(app.loadLabel(packageManager).toString()) {
                        if (slot == 1) firstAppPackage = app.activityInfo.packageName
                        else secondAppPackage = app.activityInfo.packageName
                        showMultiWindow()
                    }
                    list.addView(item)
                }
        }
        render("")
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                render(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        setContentView(root)
    }

    private fun showSplitScreenInstructions() {
        showingHome = false
        root = baseScreen()
        root.addView(text("Ready to open both apps", 25, Color.WHITE, true))
        root.addView(text(
            "1. MultiSpace will open ${selectedAppName(firstAppPackage) ?: "your first app"}.\\n" +
            "2. Open Android's Recent Apps screen.\\n" +
            "3. Use the first app's icon or menu and choose Split screen, if your phone shows that option.\\n" +
            "4. Select ${selectedAppName(secondAppPackage) ?: "your second app"} as the other app.",
            15, muted, false
        ).apply { setPadding(0, dp(14), 0, dp(18)) })
        root.addView(text(
            "This uses Android's built-in split-screen feature. MultiSpace cannot bypass phone restrictions or force unsupported apps into split-screen.",
            12, muted, false
        ).apply { setPadding(0, 0, 0, dp(12)) })
        root.addView(actionButton("Open first app: ${selectedAppName(firstAppPackage) ?: "App 1"}") {
            val intent = firstAppPackage?.let { packageManager.getLaunchIntentForPackage(it) }
            if (intent != null) {
                try { startActivity(intent) }
                catch (_: Exception) { Toast.makeText(this, "Android could not open the selected app", Toast.LENGTH_LONG).show() }
            }
        })
        root.addView(actionButton("Back to app selection") { showMultiWindow() })
        setContentView(root)
    }

    private fun showAppDrawer() {
        showingHome = false
        root = baseScreen()
        root.addView(actionButton("←  Back to MultiSpace") { showHome() })
        root.addView(text("Your apps", 28, Color.WHITE, true).apply {
            setPadding(0, dp(14), 0, dp(5))
        })
        root.addView(text("Find an app and tap it to open.", 13, muted, false))

        val search = EditText(this).apply {
            hint = "Search installed apps"
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(surface, 14)
        }
        root.addView(search, margin(top = 16, bottom = 12))

        val scroll = ScrollView(this)
        appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(appList)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        emptyMessage = text("No matching apps found.", 14, muted, false).apply {
            gravity = Gravity.CENTER
            visibility = View.GONE
        }
        root.addView(emptyMessage, margin(top = 12))

        loadInstalledApps()
        renderApps("")
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderApps(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        setContentView(root)
    }

    private fun savePinnedApps() {
        getSharedPreferences("multispace", MODE_PRIVATE).edit()
            .putStringSet("pinned_apps", pinnedApps.toSet())
            .apply()
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            try {
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(this, "Unable to open this app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onBackPressed() {
        if (!showingHome) showHome() else super.onBackPressed()
    }

    private fun loadInstalledApps(): List<android.content.pm.ResolveInfo> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            .also { installedApps = it }
    }

    private fun renderApps(query: String) {
        appList.removeAllViews()
        val filtered = installedApps.filter {
            it.loadLabel(packageManager).toString().contains(query.trim(), ignoreCase = true)
        }
        emptyMessage.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE

        filtered.forEach { app ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(surface, 14)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val launchIntent = packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)
                    if (launchIntent != null) {
                        try {
                            startActivity(launchIntent)
                        } catch (_: Exception) {
                            showNotice("Cannot open app", "Android did not allow this app to launch.")
                        }
                    }
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            row.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            val label = text(app.loadLabel(packageManager).toString(), 15, Color.WHITE, true).apply {
                setPadding(dp(14), 0, 0, 0)
            }
            row.addView(label, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.setOnLongClickListener {
                pinnedApps.add(app.activityInfo.packageName)
                savePinnedApps()
                Toast.makeText(this@MainActivity, "${app.loadLabel(packageManager)} pinned to Quick Launch", Toast.LENGTH_SHORT).show()
                true
            }
            appList.addView(row, margin(bottom = 8))
        }
    }

    private fun showWallpapers() {
        showingHome = false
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
        showingHome = false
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
