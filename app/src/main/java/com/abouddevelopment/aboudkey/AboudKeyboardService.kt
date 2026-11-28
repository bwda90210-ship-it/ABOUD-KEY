
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Toast
import android.media.AudioManager
import android.media.ToneGenerator
import android.content.ClipboardManager
import android.content.Intent
import org.json.JSONArray

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var isNumbers = false
    private var isShift = false

    private var showingPanel = false
    private var panelMode = "keyboard"
    private var panelTitle = ""
    private var panelItems = emptyList<String>()

    private var keyHeight = 49
    private var themeIndex = 0

    private var soundEnabled = true
    private var vibrationEnabled = true

    private var tone: ToneGenerator? = null
    private var currentToneVolume = -1

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", MODE_PRIVATE)
    }

    private val toneOptions = listOf(
        "classic" to "النغمة الكلاسيكية",
        "soft" to "النغمة الناعمة",
        "mechanical" to "النغمة الميكانيكية",
        "digital" to "النغمة الرقمية",
        "bell" to "نغمة الجرس"
    )

    private data class KeyboardTheme(
        val name: String,
        val background: Int,
        val key: Int,
        val text: Int,
        val border: Int,
        val accent: Int
    )

    private val themes = listOf(
        KeyboardTheme(
            "الأسود الذهبي",
            Color.rgb(12, 12, 15),
            Color.rgb(34, 34, 40),
            Color.rgb(220, 180, 65),
            Color.rgb(90, 72, 35),
            Color.rgb(220, 180, 65)
        ),
        KeyboardTheme(
            "الأزرق الملكي",
            Color.rgb(7, 15, 35),
            Color.rgb(20, 35, 65),
            Color.rgb(100, 190, 255),
            Color.rgb(35, 85, 145),
            Color.rgb(50, 150, 255)
        ),
        KeyboardTheme(
            "البنفسجي الفاخر",
            Color.rgb(22, 10, 30),
            Color.rgb(48, 25, 60),
            Color.rgb(220, 160, 255),
            Color.rgb(110, 55, 130),
            Color.rgb(195, 110, 255)
        ),
        KeyboardTheme(
            "الأخضر الملكي",
            Color.rgb(7, 22, 17),
            Color.rgb(20, 48, 37),
            Color.rgb(115, 230, 160),
            Color.rgb(40, 105, 70),
            Color.rgb(65, 200, 125)
        )
    )

    private val currentTheme: KeyboardTheme
        get() = themes[themeIndex.coerceIn(0, themes.lastIndex)]

    private val emojis = listOf(
        "😀","😃","😄","😁","😆","😅",
        "😂","🤣","😊","😇","🙂","🙃",
        "😉","😍","🥰","😘","😎","🤩",
        "😭","😢","😡","🤔","😴","🥳",
        "❤️","🧡","💛","💚","💙","💜",
        "🖤","🤍","💔","💕","💞","💖",
        "🔥","✨","🌹","🌷","👑","⭐",
        "👍","👏","🙏","🤝","💪","🎉",
        "💯","☀️","🌙","💫","🌍","🎁"
    )

    private val flags = listOf(
        "🇸🇾","🇵🇸","🇧🇬","🇸🇦","🇦🇪","🇪🇬",
        "🇯🇴","🇱🇧","🇮🇶","🇰🇼","🇶🇦","🇴🇲",
        "🇧🇭","🇲🇦","🇩🇿","🇹🇳","🇹🇷","🇫🇷",
        "🇩🇪","🇬🇧","🇺🇸","🇨🇦","🇷🇺","🇮🇹",
        "🇪🇸","🇧🇷","🇯🇵","🇨🇳","🇮🇳","🇵🇰",
        "🇦🇺","🇨🇭","🇳🇱","🇸🇪","🇳🇴","🇬🇷",
        "🇺🇦","🇰🇷","🇲🇽","🇿🇦","🇮🇷","🇾🇪",
        "🇵🇱","🇵🇹","🇦🇷","🇲🇾","🇮🇩","🇳🇬"
    )

    override fun onCreate() {
        super.onCreate()

        themeIndex = prefs.getInt("theme", 0)
            .coerceIn(0, themes.lastIndex)

        keyHeight = prefs.getInt("key_height", 49)
            .coerceIn(40, 65)

        soundEnabled = prefs.getBoolean("sound", true)
        vibrationEnabled = prefs.getBoolean("vibration", true)

        currentToneVolume = -1
    }

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun applyThemeBackground(
        view: View,
        theme: KeyboardTheme
    ) {
        view.setBackgroundColor(theme.background)
    }

    private fun createKeyboard(): View {

        if (showingPanel) {
            return createPanel()
        }

        val theme = currentTheme

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(6))
        }

        applyThemeBackground(root, theme)

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addTool(toolbar, "😀") {
            showPanel("emoji", "الإيموجي", emojis)
        }

        addTool(toolbar, "📋") {
            showClipboardPanel()
        }

        addTool(toolbar, "🌍") {
            showPanel("flags", "أعلام الدول", flags)
        }

        addTool(toolbar, "🎙") {
            mediaMessage("الإدخال الصوتي يحتاج إلى تكامل إضافي")
        }

        addTool(toolbar, "🖼") {
            mediaMessage("إرفاق الصور يحتاج إلى تكامل إضافي")
        }

        addTool(toolbar, "🎬") {
            mediaMessage("إرفاق الفيديو يحتاج إلى تكامل إضافي")
        }

        addTool(toolbar, "📁") {
            mediaMessage("إرفاق الملفات يحتاج إلى تكامل إضافي")
        }

        addTool(toolbar, "⚙") {
            showSettings()
        }

        root.addView(toolbar)

        addRow(root, listOf("★","♡","✓","→","←","∞","♛"))

        if (isNumbers) {

            addRow(root, listOf("1","2","3","4","5","6","7","8","9","0"))
            addRow(root, listOf("@","#","$","%","&","-","+","(",")","="))
            addRow(root, listOf("*","\"","'",";",":","!","?","/","\\","⌫"))

        } else if (isArabic) {

            addRow(root, listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"))
            addRow(root, listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"))
            addRow(root, listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"))

        } else {

            addRow(root, listOf("q","w","e","r","t","y","u","i","o","p"))
            addRow(root, listOf("a","s","d","f","g","h","j","k","l"))
            addRow(root, listOf("⇧","z","x","c","v","b","n","m","⌫"))
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val bottomKeys = listOf(
            "🌐", "?123", "📋", ",",
            "مسافة", ".", "⌫", "↵"
        )

        bottomKeys.forEach { key ->

            val weight = if (key == "مسافة") 2.5f else 1f
            val button = makeButton(key, 13f)

            bottom.addView(
                button,
                LinearLayout.LayoutParams(0, dp(keyHeight), weight).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
            )

            button.setOnClickListener {
                tap(button)
                when (key) {
                    "📋" -> showClipboardPanel()
                    else -> handleKey(key)
                }
            }

            if (key == "⌫") {
                button.setOnLongClickListener {
                    tap(button)
                    currentInputConnection?.deleteSurroundingText(30, 0)
                    true
                }
            }
        }

        root.addView(bottom)
        return root
    }

    private fun addTool(
        row: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = makeButton(label, 16f)

        row.addView(
            button,
            LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                setMargins(dp(1), dp(2), dp(1), dp(2))
            }
        )

        button.setOnClickListener {
            tap(button)
            action()
        }
    }

    private fun addRow(root: LinearLayout, keys: List<String>) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        keys.forEach { key ->

            val button = makeButton(key, 16f)

            row.addView(
                button,
                LinearLayout.LayoutParams(0, dp(keyHeight), 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
            )

            button.setOnClickListener {
                tap(button)
                handleKey(key)
            }

            button.setOnLongClickListener {
                tap(button)

                if (key == "⌫") {
                    currentInputConnection?.deleteSurroundingText(30, 0)
                } else {
                    val alternatives = getAlternatives(key)
                    if (alternatives.isNotEmpty()) {
                        showPanel("alternatives", "الحروف البديلة", alternatives)
                    }
                }
                true
            }
        }

        root.addView(row)
    }

    private fun makeButton(text: String, size: Float): Button {

        val theme = currentTheme

        return Button(this).apply {
            this.text = text
            textSize = size
            setTextColor(theme.text)
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            stateListAnimator = null

            background = GradientDrawable().apply {
                setColor(theme.key)
                cornerRadius = dp(9).toFloat()
                setStroke(dp(1), theme.border)
            }

            setPadding(dp(1), dp(1), dp(1), dp(1))
        }
    }

    private fun showPanel(mode: String, title: String, items: List<String>) {
        panelMode = mode
        panelTitle = title
        panelItems = items
        showingPanel = true
        setInputView(createKeyboard())
    }

    private fun createPanel(): View {

        val theme = currentTheme

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
        }

        applyThemeBackground(root, theme)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = panelTitle
            textSize = 18f
            setTextColor(theme.accent)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        header.addView(title, LinearLayout.LayoutParams(0, dp(45), 1f))

        if (panelMode == "clipboard") {
            val clearButton = makeButton("مسح الكل", 11f)
            header.addView(clearButton, LinearLayout.LayoutParams(dp(85), dp(42)))
            clearButton.setOnClickListener { clearClipboardHistory() }
        }

        val back = makeButton("رجوع ↩", 13f)
        header.addView(back, LinearLayout.LayoutParams(dp(80), dp(42)))
        back.setOnClickListener { closePanel() }

        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        panelItems.chunked(6).forEach { group ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            group.forEach { item ->
                val button = makeButton(
                    item,
                    if (panelMode == "clipboard") 11f else 22f
                )

                row.addView(
                    button,
                    LinearLayout.LayoutParams(0, dp(keyHeight), 1f).apply {
                        setMargins(dp(2), dp(3), dp(2), dp(3))
                    }
                )

                button.setOnClickListener {
                    tap(button)
                    currentInputConnection?.commitText(item, 1)
                    closePanel()
                }
            }

            repeat(6 - group.size) {
                row.addView(View(this), LinearLayout.LayoutParams(0, dp(keyHeight), 1f))
            }

            content.addView(row)
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        return root
    }

    private fun closePanel() {
        showingPanel = false
        panelMode = "keyboard"
        panelItems = emptyList()
        setInputView(createKeyboard())
    }

    private fun showClipboardPanel() {

        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val history = JSONArray(
            prefs.getString("clipboard_history", "[]") ?: "[]"
        )

        val current = try {
            if (clipboard.hasPrimaryClip()) {
                clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
            } else ""
        } catch (e: Exception) {
            ""
        }

        val updated = JSONArray()

        if (current.isNotBlank()) updated.put(current.take(5000))

        for (i in 0 until history.length()) {
            val item = history.optString(i)
            if (item.isNotBlank() && item != current && updated.length() < 30) {
                updated.put(item)
            }
        }

        prefs.edit().putString("clipboard_history", updated.toString()).apply()

        val items = mutableListOf<String>()
        for (i in 0 until updated.length()) {
            items.add(updated.optString(i))
        }

        if (items.isEmpty()) {
            Toast.makeText(this, "الحافظة فارغة", Toast.LENGTH_SHORT).show()
            return
        }

        showPanel("clipboard", "الحافظة 📋", items)
    }

    private fun clearClipboardHistory() {
        prefs.edit().putString("clipboard_history", "[]").apply()
        Toast.makeText(this, "تم مسح سجل الحافظة", Toast.LENGTH_SHORT).show()
        closePanel()
    }

    private fun showSettings() {
        panelMode = "settings"
        panelTitle = "إعدادات ABOUD KEY"
        showingPanel = true
        setInputView(createSettingsPanel())
    }

    private fun createSettingsPanel(): View {

        val theme = currentTheme

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }

        applyThemeBackground(root, theme)

        val title = TextView(this).apply {
            text = "إعدادات لوحة المفاتيح ⚙"
            textSize = 19f
            setTextColor(theme.accent)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(45)
        ))

        addSettingsButton(root, "🎨 تغيير الثيمات") {
            showThemes()
        }

        addSettingsButton(root, "ارتفاع المفاتيح: $keyHeight  +") {
            keyHeight = (keyHeight + 3).coerceAtMost(65)
            saveSettings()
            setInputView(createSettingsPanel())
        }

        addSettingsButton(root, "ارتفاع المفاتيح: $keyHeight  -") {
            keyHeight = (keyHeight - 3).coerceAtLeast(40)
            saveSettings()
            setInputView(createSettingsPanel())
        }

        addSettingsButton(root, if (soundEnabled) "🔊 الصوت: تشغيل" else "🔇 الصوت: إيقاف") {
            soundEnabled = !soundEnabled
            saveSettings()
            setInputView(createSettingsPanel())
        }

        val volume = prefs.getInt("sound_volume", 70).coerceIn(0, 100)

        val volumeTitle = TextView(this).apply {
            text = "مستوى صوت المفاتيح: $volume%"
            textSize = 15f
            setTextColor(theme.text)
            gravity = Gravity.CENTER
        }

        root.addView(volumeTitle)

        val volumeBar = SeekBar(this).apply {
            max = 100
            progress = volume

            setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    volumeTitle.text = "مستوى صوت المفاتيح: $progress%"
                    if (fromUser) {
                        prefs.edit()
                            .putInt("sound_volume", progress)
                            .apply()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        root.addView(
            volumeBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(45)
            )
        )

        addSettingsButton(root, "🎵 النغمة: ${selectedToneName()}") {
            changeTone()
            setInputView(createSettingsPanel())
        }

        addSettingsButton(root, if (vibrationEnabled) "📳 الاهتزاز: تشغيل" else "الاهتزاز: إيقاف") {
            vibrationEnabled = !vibrationEnabled
            saveSettings()
            setInputView(createSettingsPanel())
        }

        addSettingsButton(root, "تغيير اللغة 🌐") {
            isArabic = !isArabic
            isNumbers = false
            closePanel()
        }

        addSettingsButton(root, "العودة إلى لوحة المفاتيح") {
            closePanel()
        }

        return root
    }

    private fun selectedToneName(): String {
        val selected = prefs.getString("sound_tone", "classic")
        return toneOptions.firstOrNull { it.first == selected }?.second
            ?: toneOptions[0].second
    }

    private fun changeTone() {
        val selected = prefs.getString("sound_tone", "classic")
        val index = toneOptions.indexOfFirst { it.first == selected }
            .let { if (it < 0) 0 else it }

        val next = (index + 1) % toneOptions.size

        prefs.edit()
            .putString("sound_tone", toneOptions[next].first)
            .apply()

        Toast.makeText(
            this,
            "تم اختيار ${toneOptions[next].second}",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun addSettingsButton(
        root: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = makeButton(label, 14f)

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(45)
            ).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
        )

        button.setOnClickListener {
            tap(button)
            action()
        }
    }

    private fun showThemes() {
        panelMode = "themes"
        panelTitle = "اختر المظهر"
        showingPanel = true
        setInputView(createThemesPanel())
    }

    private fun createThemesPanel(): View {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }

        applyThemeBackground(root, currentTheme)

        val title = TextView(this).apply {
            text = "ثيمات كيبورد أبو خلف الشرابي 👑"
            textSize = 20f
            setTextColor(currentTheme.accent)
            gravity = Gravity.CENTER
        }

        root.addView(title)

        themes.forEachIndexed { index, theme ->

            val button = Button(this).apply {
                text = if (index == themeIndex) "✓  ${theme.name}" else theme.name
                textSize = 15f
                setTextColor(theme.text)
                typeface = Typeface.DEFAULT_BOLD
                isAllCaps = false
                stateListAnimator = null

                background = GradientDrawable().apply {
                    setColor(theme.key)
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(2), theme.accent)
                }
            }

            root.addView(
                button,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(48)
                ).apply {
                    setMargins(dp(2), dp(5), dp(2), dp(5))
                }
            )

            button.setOnClickListener {
                themeIndex = index
                saveSettings()

                Toast.makeText(
                    this,
                    "تم تغيير الثيم إلى ${theme.name}",
                    Toast.LENGTH_SHORT
                ).show()

                setInputView(createThemesPanel())
            }
        }

        val back = makeButton("رجوع للإعدادات", 14f)
        root.addView(back, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(45)
        ))
        back.setOnClickListener { showSettings() }

        return root
    }

    private fun saveSettings() {
        prefs.edit()
            .putInt("theme", themeIndex)
            .putInt("key_height", keyHeight)
            .putBoolean("sound", soundEnabled)
            .putBoolean("vibration", vibrationEnabled)
            .apply()
    }

    private fun getAlternatives(key: String): List<String> {
        return when (key) {
            "ا" -> listOf("أ","إ","آ","ٱ")
            "ي" -> listOf("ى","ئ","ي")
            "ه" -> listOf("ة","ه")
            "و" -> listOf("ؤ","و")
            "ض" -> listOf("ظ","ض")
            "س" -> listOf("ش","س")
            "ت" -> listOf("ة","ت")
            "ن" -> listOf("ں","ن")
            "ر" -> listOf("ڕ","ر")
            "a" -> listOf("á","à","â","ä")
            "e" -> listOf("é","è","ê","ë")
            "i" -> listOf("í","ì","î","ï")
            "o" -> listOf("ó","ò","ô","ö")
            "u" -> listOf("ú","ù","û","ü")
            else -> emptyList()
        }
    }

    private fun handleKey(key: String) {

        val connection: InputConnection = currentInputConnection ?: return

        when (key) {
            "🌐" -> {
                isArabic = !isArabic
                isNumbers = false
                isShift = false
                refreshKeyboard()
            }
            "?123" -> {
                isNumbers = !isNumbers
                refreshKeyboard()
            }
            "مسافة" -> connection.commitText(" ", 1)
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "↵" -> connection.commitText("\n", 1)
            "⇧" -> {
                isShift = !isShift
                refreshKeyboard()
            }
            "," -> connection.commitText(",", 1)
            "." -> connection.commitText(".", 1)
            else -> {
                val output = if (isShift && !isArabic) key.uppercase() else key
                connection.commitText(output, 1)
            }
        }
    }

    private fun refreshKeyboard() {
        setInputView(createKeyboard())
    }

    private fun selectedToneCode(): Int {
        return when (prefs.getString("sound_tone", "classic")) {
            "soft" -> ToneGenerator.TONE_DTMF_1
            "mechanical" -> ToneGenerator.TONE_DTMF_5
            "digital" -> ToneGenerator.TONE_PROP_ACK
            "bell" -> ToneGenerator.TONE_PROP_NACK
            else -> ToneGenerator.TONE_PROP_BEEP
        }
    }

    private fun playKeySound() {

        if (!prefs.getBoolean("sound", true)) return

        val volume = prefs.getInt("sound_volume", 70)
            .coerceIn(0, 100)

        if (volume == 0) return

        try {
            if (tone == null || currentToneVolume != volume) {
                tone?.release()
                tone = ToneGenerator(AudioManager.STREAM_SYSTEM, volume)
                currentToneVolume = volume
            }

            tone?.startTone(selectedToneCode(), 45)

        } catch (e: Exception) {
            tone?.release()
            tone = null
            currentToneVolume = -1
        }
    }

    private fun tap(view: View) {

        soundEnabled = prefs.getBoolean("sound", true)
        vibrationEnabled = prefs.getBoolean("vibration", true)

        if (soundEnabled) {
            playKeySound()
        }

        if (vibrationEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    private fun openSettings() {
        try {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "تعذر فتح الإعدادات", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mediaMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        tone?.release()
        tone = null
        currentToneVolume = -1
        super.onDestroy()
    }
}
