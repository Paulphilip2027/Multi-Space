package com.royaltytech.smartkeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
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
import android.widget.LinearLayout
import android.widget.TextView
import java.util.ArrayDeque

class SmartKeyboardService : InputMethodService() {
    private var symbols = false
    private var badges = false
    private var caps = true
    private var root: LinearLayout? = null
    private var suggestionsRow: LinearLayout? = null
    private var spellSession: SpellCheckerSession? = null
    private var activeWord: String = ""
    private val spellListener = object : SpellCheckerSession.SpellCheckerSessionListener {
        override fun onGetSuggestions(results: Array<out SuggestionsInfo>?, sequence: Int) {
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
            setBackgroundColor(Color.rgb(18, 27, 42))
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
        toolbar.addView(tool("☺") { insert("😊") })
        toolbar.addView(tool("↶ Undo") { undoDelete() })
        toolbar.addView(tool("Del →") { deleteForward() })
        toolbar.addView(tool("₦  $  €") { symbols = !symbols; badges = false; refreshKeyboard(panel) })
        toolbar.addView(tool("✓ Badge") { badges = !badges; symbols = false; refreshKeyboard(panel) })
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

        if (badges) {
            val badgeRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            badgeRow.addView(badgeChoice(Color.rgb(75, 155, 245)) { insert("🔵✓"); badges = false; refreshKeyboard(panel) },
                LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(dp(3), dp(5), dp(3), dp(5)) })
            badgeRow.addView(badgeChoice(Color.rgb(45, 130, 235)) { insert("🔵✓"); badges = false; refreshKeyboard(panel) },
                LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(dp(3), dp(5), dp(3), dp(5)) })
            badgeRow.addView(badgeChoice(Color.rgb(35, 105, 210)) { insert("🔵✓"); badges = false; refreshKeyboard(panel) },
                LinearLayout.LayoutParams(0, dp(54), 1f).apply { setMargins(dp(3), dp(5), dp(3), dp(5)) })
            panel.addView(badgeRow)
            panel.addView(tool("Tap a badge to insert it. These are decorative symbols, not account verification." ) {})
        } else if (symbols) {
            addRow(panel, listOf("₦","$","€","£","¥","₹","₵","₩","₽","₺"))
            addRow(panel, listOf("₫","₱","฿","₪","₴","₡","₲","₭","₮","₼"))
            addRow(panel, listOf("+","-","×","÷","=","%","#","@","&","*"))
            addRow(panel, listOf("!","?","(",")","[","]","{","}",":",";"))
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
            addActionRow(panel, listOf("⇧" to { caps = !caps; refreshKeyboard(panel) }) +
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

    private fun addRow(panel: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        keys.forEach { label ->
            row.addView(key(label) { insert(label) }, LinearLayout.LayoutParams(0, dp(50), 1f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            })
        }
        panel.addView(row)
    }

    private fun addActionRow(panel: LinearLayout, keys: List<Pair<String, () -> Unit>>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { pair ->
            row.addView(key(pair.first, pair.second), LinearLayout.LayoutParams(
                0, dp(50), if (pair.first == "Space" || pair.first == "English") 2f else 1f
            ).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) })
        }
        panel.addView(row)
    }

    // Keep the badge itself compact and circular, centered in its picker cell.
    // The inserted Unicode symbol may render differently across receiving apps/fonts.
    private fun badgeChoice(baseBlue: Int, action: () -> Unit): FrameLayout {
        val badge = TextView(this).apply {
            text = "✓"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(
                        (Color.red(baseBlue) + 24).coerceAtMost(255),
                        (Color.green(baseBlue) + 24).coerceAtMost(255),
                        (Color.blue(baseBlue) + 24).coerceAtMost(255)
                    ),
                    baseBlue,
                    Color.rgb(
                        (Color.red(baseBlue) - 18).coerceAtLeast(0),
                        (Color.green(baseBlue) - 18).coerceAtLeast(0),
                        (Color.blue(baseBlue) - 18).coerceAtLeast(0)
                    )
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(1), Color.argb(150, 205, 230, 255))
            }
            elevation = dp(2).toFloat()
            contentDescription = "Blue decorative check badge"
        }
        return FrameLayout(this).apply {
            addView(badge, FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER))
            setOnClickListener { action() }
            isClickable = true
            isFocusable = true
        }
    }

    private fun key(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = if (label.length > 2) 14f else 20f
        typeface = Typeface.DEFAULT
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(if (label == "↵" || label == "?123" || label == "⇧" || label == "Del")
                Color.rgb(45, 105, 190) else Color.rgb(44, 57, 75))
            cornerRadius = dp(7).toFloat()
        }
        setPadding(0, 0, 0, 0)
        setOnClickListener { action() }
    }

    private fun tool(label: String, action: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(Color.rgb(210, 225, 245))
        setPadding(dp(7), dp(7), dp(7), dp(7))
        setOnClickListener { action() }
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
        try { spellSession?.getSuggestions(TextInfo(word), 5, true) }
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
                setTextColor(Color.WHITE)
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

    private fun sendEnter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.commitText("\n", 1)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
