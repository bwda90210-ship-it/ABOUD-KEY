package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var mode = 0
    private var keyHeight = 48
    private var keySize = 21
    private var soundOn = true

    private var tone: ToneGenerator? = null
    private var keyboardRoot: LinearLayout? = null

    private val gold = Color.rgb(218, 175, 75)
    private val dark = Color.rgb(28, 25, 22)
    private val black = Color.rgb(13, 13, 13)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("aboud_key_settings", Context.MODE_PRIVATE)
    }

    private val variants = mapOf(
        "ا" to listOf("أ", "إ", "آ", "ٱ"),
        "ي" to listOf("ى", "ئ"),
        "ه" to listOf("ة"),
        "و" to listOf("ؤ"),
        "ك" to listOf("گ"),
        "س" to listOf("ش"),
        "د" to listOf("ذ"),
        "ر" to listOf("ز"),
        "ت" to listOf("ط", "ث"),
        "ض" to listOf("ظ"),
        "ن" to listOf("ں")
    )

    override fun onCreate() {
        super.onCreate()

        keyHeight = prefs.getInt("height", 48)
        keySize = prefs.getInt("size", 21)
        soundOn = prefs.getBoolean("sound", true)

        try {
            tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
            tone = null
        }
    }

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun playSound() {
        if (soundOn) {
            try {
                tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 65)
            } catch (_: Exception) {
            }
        }
    }

    private fun commit(value: String) {
        playSound()
        currentInputConnection?.commitText(value, 1)
    }

    private fun deleteCharacter() {
        playSound()

        currentInputConnection?.sendKeyEvent(
            android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN,
                android.view.KeyEvent.KEYCODE_DEL
            )
        )

        currentInputConnection?.sendKeyEvent(
            android.view.KeyEvent(
                android.view.KeyEvent.ACTION_UP,
                android.view.KeyEvent.KEYCODE_DEL
            )
        )
    }

    private fun pasteClipboard() {
        try {
            val clipboard =
                getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager

            if (clipboard.hasPrimaryClip()) {
                val clip = clipboard.primaryClip
                val text = clip?.getItemAt(0)?.coerceToText(this)

                if (text != null) {
                    commit(text.toString())
                }
            } else {
                Toast.makeText(
                    this,
                    "الحافظة فارغة",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "تعذر الوصول إلى الحافظة",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun background(
        color: Int,
        radius: Int = 9,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), strokeColor)
        }
    }

    private fun makeText(
        value: String,
        size: Int = 16,
        color: Int = white
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = true
        }
    }

    private fun makeKey(
        value: String,
        weight: Float = 1f,
        special: Boolean = false
    ): TextView {

        val key = makeText(
            value,
            keySize,
            if (special) black else white
        )

        key.background = background(
            if (special) gold else dark,
            8,
            if (special) gold else Color.rgb(65, 58, 45)
        )

        val params = LinearLayout.LayoutParams(
            0,
            dp(keyHeight),
            weight
        )

        params.setMargins(dp(2), dp(3), dp(2), dp(3))
        key.layoutParams = params

        key.setOnClickListener {
            when (value) {
                "⌫" -> deleteCharacter()

                "↵" -> {
                    playSound()
                    val connection = currentInputConnection

                    if (connection != null &&
                        !sendDefaultEditorAction(true)
                    ) {
                        connection.commitText("\n", 1)
                    }
                }

                "مسافة" -> commit(" ")

                "🌐" -> {
                    isArabic = !isArabic
                    mode = 0
                    refreshKeyboard()
                }

                "123" -> {
                    mode = if (mode == 1) 0 else 1
                    refreshKeyboard()
                }

                "☺" -> {
                    mode = if (mode == 2) 0 else 2
                    refreshKeyboard()
                }

                "رمز" -> {
                    mode = if (mode == 3) 0 else 3
                    refreshKeyboard()
                }

                else -> commit(value)
            }
        }

        key.setOnLongClickListener {
            val options = variants[value]

            if (!options.isNullOrEmpty()) {
                showVariants(key, options)
                true
            } else {
                false
            }
        }

        return key
    }

    private fun addRow(
        parent: LinearLayout,
        values: List<String>
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        values.forEach { value ->
            val weight = when (value) {
                "⌫" -> 1.3f
                "↵" -> 1.25f
                else -> 1f
            }

            row.addView(
                makeKey(
                    value,
                    weight,
                    value == "⌫" || value == "↵"
                )
            )
        }

        parent.addView(row)
    }

    // شريط الأدوات: أربعة أزرار فقط
    private fun addToolbar(root: LinearLayout) {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }

        val items = listOf(
            "☺" to {
                mode = 2
                refreshKeyboard()
            },
            "📋" to {
                pasteClipboard()
            },
            "🌍" to {
                showCountries(bar)
            },
            "⚙" to {
                showSettings(bar)
            }
        )

        items.forEach { item ->
            val button = makeText(item.first, 19, gold)
            button.background = background(dark, 10, gold)

            val params = LinearLayout.LayoutParams(
                0,
                dp(38),
                1f
            )

            params.setMargins(dp(3), 0, dp(3), 0)
            button.layoutParams = params
            button.setOnClickListener { item.second() }

            bar.addView(button)
        }

        root.addView(bar)
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(3), dp(4), dp(4))
            setBackgroundColor(black)
        }

        keyboardRoot = root

        when (mode) {
            1 -> buildNumbers(root)
            2 -> buildEmoji(root)
            3 -> buildSymbols(root)
            else -> {
                buildLetters(root)

                // شريط الرموز أسفل الحروف
                addRow(
                    root,
                    listOf("★", "♡", "✓", "→", "←", "∞", "♛")
                )
            }
        }

        // الأدوات تأتي بعد الحروف والرموز
        addToolbar(root)

        // شريط الأزرار المساعدة
        addBottomBar(root)

        // المسافة في شريط مستقل، آخر عنصر بالأسفل
        addSpaceBar(root)

        return root
    }

    private fun buildLetters(root: LinearLayout) {
        if (isArabic) {

            // الصف الأول
            addRow(
                root,
                listOf(
                    "ض", "ص", "ث", "ق", "ف", "غ",
                    "ع", "ه", "خ", "ح", "ج", "د", "ذ"
                )
            )

            // الصف الثاني
            addRow(
                root,
                listOf(
                    "ش", "س", "ي", "ب", "ل", "ا",
                    "ت", "ن", "م", "ك", "ط", "ظ"
                )
            )

            // الصف الثالث
            addRow(
                root,
                listOf(
                    "ئ", "ء", "ؤ", "ر", "ى",
                    "ة", "و", "ز", "⌫"
                )
            )

        } else {

            addRow(
                root,
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
            )

            addRow(
                root,
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
            )

            addRow(
                root,
                listOf("z", "x", "c", "v", "b", "n", "m", "⌫")
            )
        }
    }

    private fun buildNumbers(root: LinearLayout) {
        addRow(
            root,
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        )

        addRow(
            root,
            listOf("@", "#", "$", "%", "&", "-", "+", "(", ")")
        )

        addRow(
            root,
            listOf("*", "\"", "'", ":", ";", "!", "؟", "⌫")
        )
    }

    private fun buildEmoji(root: LinearLayout) {
        addRow(
            root,
            listOf("😀", "😂", "🥰", "😍", "😎", "😭", "😊", "😉")
        )

        addRow(
            root,
            listOf("❤️", "💛", "💚", "💙", "💜", "🖤", "🤍", "💕")
        )

        addRow(
            root,
            listOf("👍", "👏", "🙏", "🔥", "🌹", "✨", "👑", "🎉")
        )
    }

    private fun buildSymbols(root: LinearLayout) {
        addRow(
            root,
            listOf("َ", "ُ", "ِ", "ْ", "ّ", "ً", "ٌ", "ٍ")
        )

        addRow(
            root,
            listOf("ـ", "ٱ", "ٰ", "ۖ", "ۗ", "ۚ", "ۛ", "۞")
        )

        addRow(
            root,
            listOf("★", "☆", "♡", "♥", "✦", "✧", "❖", "⌫")
        )
    }

    // شريط الأزرار المساعدة، دون زر المسافة
    private fun addBottomBar(root: LinearLayout) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val buttons = listOf(
            "123",
            "🌐",
            "رمز",
            "↵"
        )

        buttons.forEach { value ->
            row.addView(
                makeKey(
                    value,
                    1f,
                    true
                )
            )
        }

        root.addView(row)
    }

    // شريط مستقل للمسافة في أسفل الكيبورد
    private fun addSpaceBar(root: LinearLayout) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val spaceKey = makeKey(
            "مسافة",
            1f,
            false
        )

        spaceKey.text = "مسافة"
        spaceKey.textSize = 16f

        row.addView(
            spaceKey,
            LinearLayout.LayoutParams(
                -1,
                dp(keyHeight)
            ).apply {
                setMargins(dp(2), dp(3), dp(2), dp(3))
            }
        )

        root.addView(row)
    }

    private fun showPopup(
        anchor: View,
        content: View,
        width: Int = 230
    ) {
        val popup = PopupWindow(
            content,
            dp(width),
            dp(280),
            true
        )

        popup.isOutsideTouchable = true
        popup.setBackgroundDrawable(background(dark, 12, gold))
        popup.elevation = dp(8).toFloat()
        popup.showAsDropDown(anchor)
    }

    private fun showVariants(
        anchor: View,
        options: List<String>
    ) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }

        options.forEach { value ->
            val button = makeText(value, 23, gold)

            val params = LinearLayout.LayoutParams(
                dp(48),
                dp(55)
            )

            params.setMargins(dp(3), dp(3), dp(3), dp(3))
            button.layoutParams = params
            button.background = background(dark, 8, gold)

            button.setOnClickListener {
                commit(value)
                (layout.parent as? PopupWindow)?.dismiss()
            }

            layout.addView(button)
        }

        showPopup(anchor, layout, 250)
    }

    private fun popupList(
        anchor: View,
        items: List<Pair<String, () -> Unit>>
    ) {
        val scroll = ScrollView(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
        }

        items.forEach { item ->
            val button = makeText(item.first, 17, gold)
            button.background = background(dark, 8)

            val params = LinearLayout.LayoutParams(
                -1,
                dp(45)
            )

            params.setMargins(0, dp(3), 0, dp(3))
            button.layoutParams = params

            button.setOnClickListener {
                item.second()
            }

            layout.addView(button)
        }

        scroll.addView(layout)
        showPopup(anchor, scroll)
    }

    private fun showCountries(anchor: View) {
        val countries = listOf(
            "🇸🇾 سوريا",
            "🇬🇧 English",
            "🇺🇸 United States",
            "🇫🇷 France",
            "🇩🇪 Germany",
            "🇹🇷 Türkiye",
            "🇸🇦 السعودية",
            "🇪🇬 مصر",
            "🇮🇶 العراق",
            "🇯🇴 الأردن"
        )

        val items = countries.map { country ->
            country to {
                when (country) {
                    "🇬🇧 English", "🇺🇸 United States" -> {
                        isArabic = false
                        mode = 0
                        refreshKeyboard()
                    }

                    else -> {
                        isArabic = true
                        mode = 0
                        refreshKeyboard()

                        if (country != "🇸🇾 سوريا") {
                            Toast.makeText(
                                this,
                                "تخطيط هذه اللغة غير مضاف حالياً",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        popupList(anchor, items)
    }

    private fun showTools(anchor: View) {
        val items = listOf(
            "👑 ABOUD KEY" to { },

            "الحروف" to {
                mode = 0
                refreshKeyboard()
            },

            "الأرقام" to {
                mode = 1
                refreshKeyboard()
            },

            "الإيموجي" to {
                mode = 2
                refreshKeyboard()
            },

            "التشكيل والزخارف" to {
                mode = 3
                refreshKeyboard()
            }
        )

        popupList(anchor, items)
    }

    private fun showSettings(anchor: View) {
        val items = listOf(
            (if (soundOn) "🔊 الصوت: يعمل" else "🔇 الصوت: متوقف") to {
                soundOn = !soundOn
                prefs.edit().putBoolean("sound", soundOn).apply()

                Toast.makeText(
                    this,
                    if (soundOn) "تم تشغيل الصوت" else "تم إيقاف الصوت",
                    Toast.LENGTH_SHORT
                ).show()
            },

            "زيادة ارتفاع الأزرار" to {
                keyHeight = (keyHeight + 4).coerceAtMost(65)
                prefs.edit().putInt("height", keyHeight).apply()
                refreshKeyboard()
            },

            "تقليل ارتفاع الأزرار" to {
                keyHeight = (keyHeight - 4).coerceAtLeast(38)
                prefs.edit().putInt("height", keyHeight).apply()
                refreshKeyboard()
            },

            "تكبير الحروف" to {
                keySize = (keySize + 1).coerceAtMost(28)
                prefs.edit().putInt("size", keySize).apply()
                refreshKeyboard()
            },

            "تصغير الحروف" to {
                keySize = (keySize - 1).coerceAtLeast(14)
                prefs.edit().putInt("size", keySize).apply()
                refreshKeyboard()
            }
        )

        popupList(anchor, items)
    }

    private fun refreshKeyboard() {
        setInputView(buildKeyboard())
    }

    override fun onDestroy() {
        try {
            tone?.release()
        } catch (_: Exception) {
        }

        tone = null
        super.onDestroy()
    }
}
