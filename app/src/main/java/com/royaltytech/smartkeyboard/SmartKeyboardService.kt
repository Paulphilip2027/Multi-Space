package com.royaltytech.smartkeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Bitmap
import android.net.Uri
import android.content.ClipDescription
import android.view.inputmethod.InputConnection
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import android.view.inputmethod.InputContentInfo
import java.io.File
import java.io.FileOutputStream
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.textservice.SpellCheckerSession
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import android.view.textservice.TextServicesManager
import java.util.Locale
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.PopupWindow
import android.widget.ScrollView
import java.util.ArrayDeque

class SmartKeyboardService : InputMethodService() {
    private var symbols = false
    private var badges = false
    private var emojiMode = false
    private var emojiCategory = 0
    private var selectedBadge = 0
    private var caps = true
    private var capsLocked = false
    private var lastShiftTapAt = 0L
    private var root: LinearLayout? = null
    private var suggestionsRow: LinearLayout? = null
    private var spellSession: SpellCheckerSession? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeWord: String = ""
    private val spellListener = object : SpellCheckerSession.SpellCheckerSessionListener {
        override fun onGetSuggestions(results: Array<out SuggestionsInfo>?) {
            val words = results?.flatMap { info -> (0 until info.suggestionsCount).mapNotNull { i -> info.getSuggestionAt(i) } }?.distinct()?.take(3).orEmpty()
            activeSuggestions = words
            Handler(Looper.getMainLooper()).post { renderSuggestions(words) }
        }
        override fun onGetSentenceSuggestions(results: Array<out android.view.textservice.SentenceSuggestionsInfo>?) {}
    }
    private var activeSuggestions: List<String> = emptyList()

    // Only keep text the user explicitly deleted through this keyboard.
    // It is held in memory for this keyboard session and is never uploaded.
    private val undoStack = ArrayDeque<String>()

    override fun onCreate() {
        super.onCreate()
        try {
            val manager = getSystemService(TEXT_SERVICES_MANAGER_SERVICE) as TextServicesManager
            spellSession = manager.newSpellCheckerSession(null, Locale("en", "US"), spellListener, true)
        } catch (_: Exception) { spellSession = null }
    }

    override fun onDestroy() {
        spellSession?.close()
        spellSession = null
        speechRecognizer?.destroy()
        speechRecognizer = null
        super.onDestroy()
    }

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Do not carry deleted text from one input field/app into another.
        undoStack.clear()
        root?.let { refreshKeyboard(it) }
    }

    override fun onFinishInput() {
        undoStack.clear()
        super.onFinishInput()
    }

    private fun buildKeyboard(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(7))
            setBackgroundColor(palette().panel)
        }
        root = panel
        refreshKeyboard(panel)
        return panel
    }

    private fun refreshKeyboard(panel: LinearLayout) {
        panel.removeAllViews()
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        toolbar.addView(tool("☺ Emoji") { emojiMode = !emojiMode; symbols = false; badges = false; refreshKeyboard(panel) })
        toolbar.addView(tool("↶ Undo") { undoDelete() })
        toolbar.addView(tool("Del →") { deleteForward() })
        toolbar.addView(tool("₦  $  €") { symbols = !symbols; badges = false; emojiMode = false; refreshKeyboard(panel) })
        toolbar.addView(tool("✓ Badge") { badges = !badges; symbols = false; emojiMode = false; refreshKeyboard(panel) })
        toolbar.addView(tool("🎙 Voice") { startVoiceTyping() })
        toolbar.addView(tool("⚙") {
            try {
                val i = android.content.Intent(this, PreferencesActivity::class.java)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i)
            } catch (_: Exception) {}
        })
        panel.addView(toolbar)
        suggestionsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        panel.addView(suggestionsRow)

        // Keep a dedicated 0–9 number row visible on the normal typing layout.
        // The compact punctuation row gives quick access without opening symbols.
        if (!badges && !symbols && !emojiMode) {
            addCompactRow(panel, listOf("1","2","3","4","5","6","7","8","9","0"))
            addCompactRow(panel, listOf("!","?",",",".","'",":",";","-","(",")"))
        }

        if (emojiMode) {
            val categorySets = listOf(
                listOf("😀","😃","😄","😁","😆","😅","😂","🤣","😊","😇","🙂","🙃","😉","😍","🥰","😘","😋","😎","🤩","🥳","😭","😢","😡","🤔","🤗","😴","🥺","😱","🤯","🤝"),
                listOf("👋","🤚","🖐️","✋","🖖","👌","🤌","🤏","✌️","🤞","🫰","🤟","🤘","🤙","👈","👉","👆","👇","☝️","✊","👊","🤛","🤜","👏","🙌","👐","🤲","🙏","💪","🫶"),
                listOf("❤️","🧡","💛","💚","💙","💜","🖤","🤍","🤎","💔","❣️","💕","💞","💓","💗","💖","💘","💝","💟","♥️"),
                listOf("🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼","🐨","🐯","🦁","🐸","🐵","🐧","🐦","🦋","🌹","🌻","🌴","🌳","🍀","🌍","🌞","🌙","⭐","🌈","☁️","🔥","🌊","🌸"),
                listOf("⚽","🏀","🏈","🎾","🏆","🎮","🎵","🎧","🎤","🎬","📷","📱","💻","⌚","🚗","✈️","🚀","🏠","📚","✏️","💰","💳","🎁","🎂","🍕","🍔","☕","🥤","🛍️","💯")
            )
            val categoryNames = listOf("Faces", "Hands", "Hearts", "Nature", "Objects")
            val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            categoryNames.forEachIndexed { index, name ->
                categoryRow.addView(tool(name) { emojiCategory = index; refreshKeyboard(panel) },
                    LinearLayout.LayoutParams(0, keyDp(38), 1f))
            }
            panel.addView(categoryRow)
            categorySets[emojiCategory.coerceIn(categorySets.indices)].chunked(10).forEach { group ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                group.forEach { emoji ->
                    row.addView(key(emoji) { insert(emoji) }, LinearLayout.LayoutParams(0, keyDp(42), 1f).apply {
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    })
                }
                repeat(10 - group.size) {
                    row.addView(View(this), LinearLayout.LayoutParams(0, keyDp(42), 1f))
                }
                panel.addView(row)
            }
            addActionRow(panel, listOf(
                "ABC" to { emojiMode = false; refreshKeyboard(panel) },
                "⌫" to { deleteBackward() },
                "Space" to { insert(" ") }
            ))
        } else if (badges) {
            // Only real, individually named platform variants are listed.
            // Artwork remains unavailable until a first-party asset is packaged.
            val platforms = listOf(
                BadgePlatform("X — Blue Check", Color.rgb(29, 155, 240), "x_blue.png"),
                BadgePlatform("X — Gold Check", Color.rgb(231, 185, 72), "x_gold.png"),
                BadgePlatform("X — Grey Check", Color.rgb(130, 142, 156), "x_grey.png"),
                BadgePlatform("Facebook — Facebook Verified", Color.rgb(24, 119, 242), "facebook_verified.png"),
                BadgePlatform("Facebook — Meta Verified", Color.rgb(24, 119, 242), "facebook_meta_verified.png"),
                BadgePlatform("Instagram — Meta Verified", Color.rgb(193, 53, 132), "instagram_meta_verified.png"),
                BadgePlatform("TikTok — Verified", Color.rgb(0, 0, 0), "tiktok_verified.png"),
                BadgePlatform("YouTube — Verified Channel", Color.rgb(255, 0, 0), "youtube_verified.png"),
                BadgePlatform("WhatsApp — Meta Verified Business", Color.rgb(37, 211, 102), "whatsapp_meta_verified_business.png"),
                BadgePlatform("Snapchat — Snap Star", Color.rgb(255, 252, 0), "snapchat_snap_star.png"),
                BadgePlatform("LinkedIn — Verified", Color.rgb(10, 102, 194), "linkedin_verified.png"),
                BadgePlatform("Roblox — Verified Badge", Color.rgb(0, 0, 0), "roblox_verified.png"),
                BadgePlatform("Discord — Verified Game Server", Color.rgb(88, 101, 242), "discord_verified_server.png"),
                BadgePlatform("Pinterest — Verified Merchant", Color.rgb(189, 8, 28), "pinterest_verified_merchant.png"),
                BadgePlatform("Telegram — Verified Channel / Group / Bot", Color.rgb(38, 165, 228), "telegram_verified.png"),
                BadgePlatform("Twitch — Verified", Color.rgb(145, 70, 255), "twitch_verified.png"),
                BadgePlatform("Kick — Verified", Color.rgb(83, 252, 24), "kick_verified.png")
            )
            val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            platforms.indices.chunked(2).forEach { indices ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                indices.forEach { index ->
                    val cell = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(9), dp(7), dp(9), dp(7))
                        setBackground(GradientDrawable().apply {
                            setColor(if (selectedBadge == index) Color.rgb(40, 76, 112) else Color.rgb(27, 39, 56))
                            cornerRadius = dp(8).toFloat()
                            setStroke(dp(1), Color.rgb(58, 75, 96))
                        })
                        setOnClickListener { selectedBadge = index; refreshKeyboard(panel) }
                    }
                    val preview = ImageView(this@SmartKeyboardService).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        adjustViewBounds = true
                        setBackgroundColor(Color.TRANSPARENT)
                        try {
                            assets.open("badges/${platforms[index].assetFileName}").use { stream ->
                                setImageDrawable(android.graphics.drawable.Drawable.createFromStream(stream, null))
                            }
                        } catch (_: Exception) {
                            contentDescription = "Original badge artwork not packaged yet"
                        }
                    }
                    cell.addView(preview, LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(28)
                    ))
                    cell.addView(TextView(this@SmartKeyboardService).apply {
                        text = platforms[index].name
                        textSize = 11f
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(platforms[index].accent)
                    })
                    cell.addView(TextView(this@SmartKeyboardService).apply {
                        text = if (preview.drawable == null) "Original artwork pending" else "Select to insert sticker"
                        textSize = 9f
                        setTextColor(Color.rgb(170, 184, 202))
                    })
                    row.addView(cell, LinearLayout.LayoutParams(0, keyDp(78), 1f).apply {
                        setMargins(dp(3), dp(3), dp(3), dp(3))
                    })
                }
                grid.addView(row)
            }
            val badgeScroll = ScrollView(this).apply {
                isFillViewport = true
                addView(grid)
            }
            panel.addView(badgeScroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
            panel.addView(tool("These are decorative stickers only — no platform connection or account verification.") {})
            panel.addView(tool("Each sticker will preserve the badge design and proportions shown by its platform.") {})
            panel.addView(tool("Insert selected sticker") {
                insertBadgeSticker(platforms[selectedBadge.coerceIn(platforms.indices)].assetFileName)
            })
        } else if (symbols) {
            // Full symbol page: compact rows keep the complete layout usable on small phones.
            addCompactRow(panel, listOf("₦","$","€","£","¥","₹","₵","₩","₽","₺"))
            addCompactRow(panel, listOf("₫","₱","฿","₪","₴","₡","₲","₭","₮","₼"))
            addCompactRow(panel, listOf("+","−","×","÷","=","%","≠","±","√","∞"))
            addCompactRow(panel, listOf("@","#","&","*","_","\\","/","|","~","^"))
            addCompactRow(panel, listOf("!","?",".",",",":",";","'","\\\"","…","—"))
            addCompactRow(panel, listOf("(",")","[","]","{","}","<",">","©","®"))
            addCompactRow(panel, listOf("™","°","•","·","§","¶","¿","¡","¤","‰"))
            addActionRow(panel, listOf(
                "ABC" to { symbols = false; refreshKeyboard(panel) },
                "⌫" to { deleteBackward() },
                "Del" to { deleteForward() },
                "Space" to { insert(" ") },
                "↵" to { sendEnter() }
            ))
        } else {
            addRow(panel, listOf("q","w","e","r","t","y","u","i","o","p").map { if (caps) it.uppercase() else it })
            addRow(panel, listOf("a","s","d","f","g","h","j","k","l").map { if (caps) it.uppercase() else it })
            addActionRow(panel, listOf("⇧" to { handleShiftTap() }) +
                listOf("z","x","c","v","b","n","m").map { letter ->
                    letter to { insert(if (caps) letter.uppercase() else letter) }
                } +
                listOf("⌫" to { deleteBackward() }, "Del" to { deleteForward() }))
            addActionRow(panel, listOf(
                "?123" to { symbols = true; refreshKeyboard(panel) },
                "," to { insert(",") },
                "☺" to { insert("😊") },
                "English" to { insert(" ") },
                "." to { insert(".") },
                "↵" to { sendEnter() }
            ))
        }
        val undoHint = tool(if (undoStack.isEmpty()) "Undo history is empty" else "Undo available · Clear") {
            undoStack.clear()
            root?.let { refreshKeyboard(it) }
        }
        panel.addView(undoHint)
    }

    private fun handleShiftTap() {
        val now = android.os.SystemClock.uptimeMillis()
        when {
            // One tap while locked turns Caps Lock fully off.
            capsLocked -> {
                capsLocked = false
                caps = false
                lastShiftTapAt = 0L
            }
            // Two quick taps enable Caps Lock.
            lastShiftTapAt != 0L && now - lastShiftTapAt in 1..350 -> {
                capsLocked = true
                caps = true
                lastShiftTapAt = 0L
            }
            // A single tap toggles one-shot uppercase.
            else -> {
                caps = !caps
                lastShiftTapAt = now
            }
        }
        root?.let { refreshKeyboard(it) }
    }

    private fun addCompactRow(panel: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        keys.forEach { label ->
            row.addView(key(label) { insert(label) }, LinearLayout.LayoutParams(0, keyDp(38), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
        panel.addView(row)
    }

    private fun addRow(panel: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        keys.forEach { label ->
            row.addView(key(label) { insert(label) }, LinearLayout.LayoutParams(0, keyDp(58), 1f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            })
        }
        panel.addView(row)
    }

    private fun addActionRow(panel: LinearLayout, keys: List<Pair<String, () -> Unit>>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { pair ->
            row.addView(key(pair.first, pair.second), LinearLayout.LayoutParams(
                0, keyDp(58), if (pair.first == "Space" || pair.first == "English") 2f else 1f
            ).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) })
        }
        panel.addView(row)
    }

    private data class BadgePlatform(val name: String, val accent: Int, val assetFileName: String)

    private fun key(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = if (label.length > 2) 15f else 25f
        typeface = Typeface.DEFAULT
        setTextColor(palette().text)
        background = GradientDrawable().apply {
            setColor(if (label == "↵" || label == "?123" || label == "Del" || (label == "⇧" && caps))
                palette().accent else palette().key)
            cornerRadius = dp(7).toFloat()
        }
        setPadding(0, 0, 0, 0)
        setOnClickListener {
            if (getSharedPreferences("keyboard_preferences", MODE_PRIVATE).getBoolean("key_haptics", false)) {
                performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
            }
            action()
        }
        setOnLongClickListener {
            val alternatives = when (label.lowercase()) {
                "a" -> listOf("á", "à", "â", "ä", "æ")
                "e" -> listOf("é", "è", "ê", "ë")
                "i" -> listOf("í", "ì", "î", "ï")
                "o" -> listOf("ó", "ò", "ô", "ö", "ø")
                "u" -> listOf("ú", "ù", "û", "ü")
                "n" -> listOf("ñ")
                "c" -> listOf("ç")
                "y" -> listOf("ý", "ÿ")
                "." -> listOf("…", "•")
                "!" -> listOf("¡")
                "?" -> listOf("¿")
                "-" -> listOf("—", "–")
                "'" -> listOf("’", "‘", "“", "”")
                "\\" -> listOf("|", "¦")
                "/" -> listOf("\\")
                "1" -> listOf("¹", "½")
                "2" -> listOf("²")
                "3" -> listOf("³", "¾")
                "0" -> listOf("°")
                else -> emptyList()
            }
            if (alternatives.isEmpty()) {
                false
            } else {
                val popupRow = LinearLayout(this@SmartKeyboardService).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(3), dp(3), dp(3))
                    background = GradientDrawable().apply {
                        setColor(Color.rgb(25, 39, 58))
                        cornerRadius = dp(10).toFloat()
                        setStroke(dp(1), Color.rgb(91, 132, 180))
                    }
                }
                val popup = PopupWindow(
                    popupRow,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(54),
                    true
                ).apply {
                    setBackgroundDrawable(GradientDrawable().apply {
                        setColor(Color.TRANSPARENT)
                    })
                    isOutsideTouchable = true
                    elevation = dp(8).toFloat()
                }
                alternatives.forEach { option ->
                    val shown = if (caps && label.length == 1 && label[0].isLetter()) option.uppercase() else option
                    popupRow.addView(TextView(this@SmartKeyboardService).apply {
                        text = shown
                        textSize = 22f
                        gravity = Gravity.CENTER
                        setTextColor(Color.WHITE)
                        setPadding(dp(8), 0, dp(8), 0)
                        setOnClickListener {
                            insert(shown)
                            popup.dismiss()
                        }
                    }, LinearLayout.LayoutParams(dp(48), dp(48)))
                }
                popup.showAsDropDown(this, 0, -keyDp(58))
                true
            }
        }
    }

    private fun tool(label: String, action: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(palette().text)
        setPadding(dp(7), dp(7), dp(7), dp(7))
        setOnClickListener { action() }
    }

    private fun insertBadgeSticker(assetFileName: String) {
        if (android.os.Build.VERSION.SDK_INT < 25) {
            Toast.makeText(this, "Image stickers require Android 7.1 or later.", Toast.LENGTH_LONG).show()
            return
        }
        val editor = currentInputEditorInfo
        val acceptsPng = editor?.contentMimeTypes?.any {
            ClipDescription.compareMimeTypes("image/png", it)
        } == true
        if (!acceptsPng) {
            Toast.makeText(this, "This app's current text field does not accept image stickers.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            require(assetFileName.matches(Regex("[a-z0-9_]+\\.png"))) { "Invalid sticker filename" }
            val directory = File(cacheDir, "badges").apply { mkdirs() }
            val target = File(directory, assetFileName)
            assets.open("badges/$assetFileName").use { input ->
                FileOutputStream(target).use { output -> input.copyTo(output) }
            }
            val uri = Uri.parse("content://$packageName.badges/$assetFileName")
            val description = ClipDescription("Royalty Smart Keyboard decorative sticker", arrayOf("image/png"))
            val content = InputContentInfo(uri, description, null)
            val committed = currentInputConnection?.commitContent(
                content,
                InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                null
            ) == true
            if (!committed) {
                Toast.makeText(this, "The receiving app declined this image sticker.", Toast.LENGTH_LONG).show()
            }
        } catch (_: java.io.FileNotFoundException) {
            Toast.makeText(this, "This sticker's original artwork has not been packaged yet.", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Could not insert this sticker in the current app.", Toast.LENGTH_LONG).show()
        }
    }

    private fun insert(value: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(value, 1)
        if (value.length == 1 && value[0].isLetter()) updateWordSuggestions()
        else { activeWord = ""; activeSuggestions = emptyList(); renderSuggestions(emptyList()) }
    }

    // A small built-in offline word list makes suggestions available even when
    // the phone has no downloadable spell-checker dictionary installed.
    private val offlineWords = (
        "about above after again all also always am an and any are around as ask at " +
        "back be because been before being best better between big can come could day " +
        "did different do does doing down each even every feel few find first for from " +
        "get give go good great had has have he her here him his how i if in into is it " +
        "its just know like little long look love make many may me more most much my new " +
        "no not now of off on one only or other our out over people please really right " +
        "said same see she should so some something still take than that the their them " +
        "then there these they thing think this time to too try up us use very want was " +
        "way we well were what when where which who why will with work would yes you your " +
        "hello thanks thank welcome morning afternoon evening today tomorrow nigeria " +
        "keyboard smart royalty limited friend family message typing word words"
    ).split(" ").distinct()

    private fun updateWordSuggestions() {
        val before = currentInputConnection?.getTextBeforeCursor(80, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it.isLetter() }
        activeWord = word
        if (word.length < 2) { renderSuggestions(emptyList()); return }
        val local = offlineWords.filter { it.startsWith(word, ignoreCase = true) }
            .sortedBy { it.length }.take(3)
        renderSuggestions(local)
        try { spellSession?.getSuggestions(arrayOf(TextInfo(word)), 5, true) }
        catch (_: Exception) { /* Offline candidates remain visible. */ }
    }

    private fun renderSuggestions(words: List<String>) {
        val row = suggestionsRow ?: return
        row.removeAllViews()
        val candidates = (listOf(activeWord).filter { it.isNotBlank() } + words + activeSuggestions)
            .distinct().take(4)
        candidates.forEach { candidate ->
            val item = TextView(this).apply {
                text = candidate
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(palette().text)
                setPadding(dp(10), dp(7), dp(10), dp(7))
                setOnClickListener { chooseSuggestion(candidate) }
            }
            row.addView(item, LinearLayout.LayoutParams(0, dp(36), 1f))
        }
    }

    private fun chooseSuggestion(word: String) {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(80, 0)?.toString().orEmpty()
        val current = before.takeLastWhile { it.isLetter() }
        if (current.isNotEmpty()) ic.deleteSurroundingText(current.length, 0)
        val replacement = if (current.firstOrNull()?.isUpperCase() == true) word.replaceFirstChar { it.uppercase() } else word
        ic.commitText("$replacement ", 1)
        activeWord = ""
        activeSuggestions = emptyList()
        renderSuggestions(emptyList())
    }

    private fun deleteBackward() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (before.isEmpty()) return
        // Delete one Unicode code point (including a surrogate pair when needed).
        val count = Character.charCount(before.codePointBefore(before.length))
        val removed = before.takeLast(count)
        if (ic.deleteSurroundingText(count, 0)) {
            undoStack.addLast(removed)
        }
    }

    private fun deleteForward() {
        val ic = currentInputConnection ?: return
        val after = ic.getTextAfterCursor(2, 0)?.toString().orEmpty()
        if (after.isEmpty()) return
        val count = Character.charCount(after.codePointAt(0))
        val removed = after.take(count)
        if (ic.deleteSurroundingText(0, count)) {
            undoStack.addLast(removed)
        }
    }

    private fun undoDelete() {
        val ic = currentInputConnection ?: return
        if (undoStack.isEmpty()) return
        val deleted = undoStack.removeLast()
        ic.commitText(deleted, 1)
        root?.let { refreshKeyboard(it) }
    }

    private fun startVoiceTyping() {
        if (android.os.Build.VERSION.SDK_INT >= 23 &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Open Smart Keyboard and tap Enable voice typing first.", Toast.LENGTH_LONG).show()
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "No speech recognition service is available on this device.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: android.os.Bundle?) {
                        Toast.makeText(this@SmartKeyboardService, "Listening…", Toast.LENGTH_SHORT).show()
                    }
                    override fun onResults(results: android.os.Bundle?) {
                        val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                        if (spoken.isNotBlank()) currentInputConnection?.commitText("$spoken ", 1)
                    }
                    override fun onError(error: Int) {
                        Toast.makeText(this@SmartKeyboardService, "Voice typing stopped. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: android.os.Bundle?) {}
                    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
                })
            }
            val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not start voice typing on this device.", Toast.LENGTH_LONG).show()
        }
    }

    private fun sendEnter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.commitText("\n", 1)
        }
    }

    private data class KeyboardPalette(val panel: Int, val key: Int, val text: Int, val accent: Int)

    private fun palette(): KeyboardPalette {
        return when (getSharedPreferences("keyboard_preferences", MODE_PRIVATE).getString("theme", "midnight")) {
            "ocean" -> KeyboardPalette(Color.rgb(8, 32, 55), Color.rgb(22, 91, 137), Color.WHITE, Color.rgb(48, 156, 225))
            "forest" -> KeyboardPalette(Color.rgb(13, 38, 31), Color.rgb(35, 91, 66), Color.WHITE, Color.rgb(54, 154, 105))
            "light" -> KeyboardPalette(Color.rgb(232, 238, 245), Color.WHITE, Color.rgb(25, 39, 55), Color.rgb(45, 105, 190))
            else -> KeyboardPalette(Color.rgb(18, 27, 42), Color.rgb(44, 57, 75), Color.WHITE, Color.rgb(45, 105, 190))
        }
    }

    private fun keyDp(base: Int): Int {
        val size = getSharedPreferences("keyboard_preferences", MODE_PRIVATE)
            .getString("key_height", "standard")
        val factor = when (size) {
            "compact" -> 0.88f
            "tall" -> 1.12f
            else -> 1.0f
        }
        return dp((base * factor).toInt())
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
