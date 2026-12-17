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
import android.widget.LinearLayout
import android.widget.TextView
import java.util.ArrayDeque

class SmartKeyboardService : InputMethodService() {
    private var symbols = false
    private var badges = false
    private var selectedBadge = 0
    private var caps = true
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

        if (badges) {
            // Named platform catalogue with brand-colour labels.
            // The artwork is a visual reference, not an official asset or proof of verification.
            val platforms = listOf(
                BadgePlatform("Facebook", Color.rgb(24, 119, 242), 0),
                BadgePlatform("Instagram", Color.rgb(193, 53, 132), 0),
                BadgePlatform("TikTok", Color.rgb(0, 0, 0), 0),
                BadgePlatform("YouTube", Color.rgb(255, 0, 0), 1),
                BadgePlatform("WhatsApp", Color.rgb(37, 211, 102), 0),
                BadgePlatform("X", Color.rgb(0, 0, 0), 0),
                BadgePlatform("Snap Star", Color.rgb(255, 252, 0), 2),
                BadgePlatform("Spotify", Color.rgb(30, 215, 96), 0)
            )
            val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            platforms.indices.chunked(4).forEach { indices ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                indices.forEach { index ->
                    val cell = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                        setPadding(dp(3), dp(3), dp(3), dp(3))
                        setBackgroundColor(if (selectedBadge == index) Color.rgb(40, 76, 112) else Color.TRANSPARENT)
                        setOnClickListener { selectedBadge = index; refreshKeyboard(panel) }
                    }
                    cell.addView(BadgePreview(this@SmartKeyboardService, platforms[index].badgeStyle), LinearLayout.LayoutParams(dp(42), dp(42)))
                    cell.addView(TextView(this@SmartKeyboardService).apply {
                        text = platforms[index].name
                        textSize = 10f
                        gravity = Gravity.CENTER
                        setTextColor(platforms[index].accent)
                    })
                    row.addView(cell, LinearLayout.LayoutParams(0, dp(66), 1f))
                }
                grid.addView(row)
            }
            panel.addView(grid)
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            actions.addView(tool("Insert sticker") { insertBadgeImage(selectedBadge) }, LinearLayout.LayoutParams(0, dp(42), 1f))
            actions.addView(tool("Share image") { shareBadgeImage(selectedBadge) }, LinearLayout.LayoutParams(0, dp(42), 1f))
            actions.addView(tool("ABC") { badges = false; refreshKeyboard(panel) }, LinearLayout.LayoutParams(0, dp(42), 1f))
            panel.addView(actions)
            panel.addView(tool("Badge previews are visual references, not proof of verification") {})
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
            row.addView(key(label) { insert(label) }, LinearLayout.LayoutParams(0, dp(58), 1f).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            })
        }
        panel.addView(row)
    }

    private fun addActionRow(panel: LinearLayout, keys: List<Pair<String, () -> Unit>>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { pair ->
            row.addView(key(pair.first, pair.second), LinearLayout.LayoutParams(
                0, dp(58), if (pair.first == "Space" || pair.first == "English") 2f else 1f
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


    private data class BadgePlatform(val name: String, val accent: Int, val badgeStyle: Int)

    private inner class BadgePreview(context: android.content.Context, private val style: Int) : View(context) {
        override fun onDraw(canvas: Canvas) { super.onDraw(canvas); drawBadge(canvas, width.toFloat(), height.toFloat(), style) }
    }

    // Compact transparent verification marks: no surrounding panel, frame or glow.
    // Styles: 0 = blue check, 1 = neutral check, 2 = Snap Star.
    private fun drawBadge(canvas: Canvas, width: Float, height: Float, style: Int) {
        val cx = width / 2f
        val cy = height / 2f
        val size = minOf(width, height) * 0.84f
        val fillColor = when (style) {
            1 -> Color.rgb(96, 96, 96)
            2 -> Color.rgb(20, 20, 20)
            else -> Color.rgb(24, 119, 242)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor; this.style = Paint.Style.FILL }
        if (style == 2) {
            val star = Path()
            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) size * .47f else size * .25f
                val angle = -Math.PI / 2 + i * Math.PI / 5
                val x = cx + (kotlin.math.cos(angle) * radius).toFloat()
                val y = cy + (kotlin.math.sin(angle) * radius).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            canvas.drawPath(star, fill)
        } else {
            canvas.drawCircle(cx, cy, size * .46f, fill)
            val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                this.style = Paint.Style.STROKE
                strokeWidth = size * .115f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val check = Path().apply {
                moveTo(cx - size * .21f, cy + size * .01f)
                lineTo(cx - size * .055f, cy + size * .16f)
                lineTo(cx + size * .24f, cy - size * .17f)
            }
            canvas.drawPath(check, tick)
        }
    }

    private fun createBadgeFile(style:Int):File {
        val dir=File(cacheDir,"badges").apply{mkdirs()};val file=File(dir,"badge_$style.png")
        val bitmap=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888)
        drawBadge(Canvas(bitmap),72f,72f,when(style){3->1;6->2;else->0})
        FileOutputStream(file).use{bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
        bitmap.recycle();return file
    }

    private fun insertBadgeImage(style:Int) {
        if(android.os.Build.VERSION.SDK_INT<25){shareBadgeImage(style);return}
        try{
            val file=createBadgeFile(style)
            val uri=Uri.parse("content://$packageName.badges/badge/${file.name}")
            val info=InputContentInfo(uri,ClipDescription("Decorative badge",arrayOf("image/png")),null)
            val ok=currentInputConnection?.commitContent(info,InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null)==true
            if(!ok)shareBadgeImage(style)
        }catch(_:Exception){shareBadgeImage(style)}
    }

    private fun shareBadgeImage(style:Int) {
        try{
            val file=createBadgeFile(style)
            val uri=Uri.parse("content://$packageName.badges/badge/${file.name}")
            val send=android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="image/png";putExtra(android.content.Intent.EXTRA_STREAM,uri);addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)}
            startActivity(android.content.Intent.createChooser(send,"Share badge").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
        }catch(_:Exception){}
    }
    private fun key(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = if (label.length > 2) 15f else 25f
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

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
