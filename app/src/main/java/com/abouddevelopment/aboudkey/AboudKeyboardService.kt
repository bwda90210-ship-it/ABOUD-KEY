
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
import android.view.MotionEvent
import android.view.inputmethod.InputConnection
import android.view.KeyEvent
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import android.app.AlertDialog
import android.os.Handler
import android.os.Looper

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var mode = 0
    private var emojiCategory = 0
    private var keyHeight = 48
    private var keySize = 21
    private var soundOn = true
    private var soundStyle = 0

    private var tone: ToneGenerator? = null
    private var keyboardRoot: LinearLayout? = null

    private val handler = Handler(Looper.getMainLooper())
    private var deleteRunnable: Runnable? = null

    private val deleteInitialDelay = 420L
    private val deleteRepeatDelay = 55L

    private val red = Color.rgb(115, 10, 25)
    private val redLight = Color.rgb(155, 18, 38)
    private val dark = Color.rgb(25, 16, 20)
    private val black = Color.rgb(8, 8, 10)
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

    private val emojiCategories = listOf(
        "😀", "❤️", "🐻", "🍎",
        "⚽", "🚗", "💡", "🏳️"
    )

    private val emojiGroups = listOf(
        listOf(
            "😀","😃","😄","😁","😆","😅","😂","🤣",
            "😊","😇","🙂","🙃","😉","😍","🥰","😘",
            "😎","🤓","🤔","🤗","😴","😭","😡","🥳"
        ),
        listOf(
            "❤️","🧡","💛","💚","💙","💜","🖤","🤍",
            "🤎","💕","💞","💓","💗","💖","💘","💝",
            "💟","❣️","💔","❤️‍🔥","💌","💋","💐","🌹"
        ),
        listOf(
            "🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼",
            "🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔",
            "🐧","🐦","🦋","🐢","🐬","🦄","🐝","🦉"
        ),
        listOf(
            "🍎","🍏","🍊","🍋","🍉","🍇","🍓","🍒",
            "🍑","🥭","🍍","🥥","🥝","🍅","🥑","🥕",
            "🌽","🍔","🍕","🍟","🌭","🍿","🍩","🎂"
        ),
        listOf(
            "⚽","🏀","🏈","⚾","🎾","🏐","🏓","🏸",
            "🥊","🥋","🎯","🎮","🎲","🎳","🏆","🥇",
            "🚴","🏃","🏊","⛷️","🎣","🏹","🛹","🎿"
        ),
        listOf(
            "🚗","🚕","🚙","🚌","🚎","🏎️","🚓","🚑",
            "🚒","🚚","🚜","🏍️","🚲","✈️","🚀","🚁",
            "🚢","⛵","🚂","🚆","🚇","🚉","🛵","🚤"
        ),
        listOf(
            "💡","🔥","✨","⭐","🌟","🌙","☀️","🌈",
            "☁️","⛈️","❄️","🌊","🌸","🌺","🌻","🌷",
            "🍀","🌳","🌴","🌵","🌍","🌎","🌏","⚡"
        ),
        listOf(
            "🇸🇾","🇧🇬","🇸🇦","🇪🇬","🇮🇶","🇯🇴",
            "🇱🇧","🇵🇸","🇹🇷","🇺🇸","🇬🇧","🇫🇷",
            "🇩🇪","🇮🇹","🇪🇸","🇷🇺","🇺🇦","🇨🇦",
            "🇦🇺","🇯🇵","🇨🇳","🇰🇷","🇮🇳","🇧🇷"
        )
    )

    private val countries = listOf(
        "🇸🇾 سوريا", "🇧🇬 بلغاريا", "🇸🇦 السعودية",
        "🇪🇬 مصر", "🇮🇶 العراق", "🇯🇴 الأردن",
        "🇱🇧 لبنان", "🇵🇸 فلسطين", "🇹🇷 تركيا",
        "🇺🇸 أمريكا", "🇬🇧 بريطانيا", "🇫🇷 فرنسا",
        "🇩🇪 ألمانيا", "🇮🇹 إيطاليا", "🇪🇸 إسبانيا",
        "🇷🇺 روسيا", "🇺🇦 أوكرانيا", "🇨🇦 كندا",
        "🇦🇺 أستراليا", "🇯🇵 اليابان", "🇨🇳 الصين",
        "🇰🇷 كوريا", "🇮🇳 الهند", "🇧🇷 البرازيل",
        "🇳🇱 هولندا", "🇧🇪 بلجيكا", "🇨🇭 سويسرا",
        "🇸🇪 السويد", "🇳🇴 النرويج", "🇩🇰 الدنمارك",
        "🇵🇱 بولندا", "🇬🇷 اليونان", "🇦🇪 الإمارات",
        "🇰🇼 الكويت", "🇶🇦 قطر", "🇧🇭 البحرين",
        "🇴🇲 عمان", "🇲🇦 المغرب", "🇩🇿 الجزائر",
        "🇹🇳 تونس", "🇾🇪 اليمن"
    )

    private val soundNames = listOf(
        "نقرة إلكترونية",
        "نبضة ناعمة",
        "صوت تأكيد",
        "نغمة آركيد",
        "نقرة معدنية"
    )

    private fun getCustomStickers(): MutableSet<String> {
        return prefs.getStringSet("custom_stickers", emptySet())
            ?.toMutableSet() ?: mutableSetOf()
    }

    override fun onCreate() {
        super.onCreate()

        keyHeight = prefs.getInt("height", 48)
        keySize = prefs.getInt("size", 21)
        soundOn = prefs.getBoolean("sound", true)
        soundStyle = prefs.getInt("sound_style", 0)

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
        if (!soundOn) return

        try {
            val sound = when (soundStyle) {
                0 -> ToneGenerator.TONE_PROP_BEEP
                1 -> ToneGenerator.TONE_PROP_PROMPT
                2 -> ToneGenerator.TONE_PROP_ACK
                3 -> ToneGenerator.TONE_DTMF_1
                4 -> ToneGenerator.TONE_PROP_NACK
                else -> ToneGenerator.TONE_PROP_BEEP
            }

            tone?.startTone(sound, 55)
        } catch (_: Exception) {
        }
    }

    private fun commit(value: String) {
        playSound()
        currentInputConnection?.commitText(value, 1)
    }

    private fun deleteCharacter(playKeySound: Boolean = true) {
        if (playKeySound) playSound()

        val connection = currentInputConnection ?: return

        connection.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)
        )

        connection.sendKeyEvent(
            KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL)
        )
    }

    // المسح المستمر أثناء الضغط على زر الحذف
    private fun startContinuousDelete() {
        stopContinuousDelete()

        deleteCharacter()

        deleteRunnable = object : Runnable {
            override fun run() {
                deleteCharacter()
                handler.postDelayed(this, deleteRepeatDelay)
            }
        }

        handler.postDelayed(
            deleteRunnable!!,
            deleteInitialDelay
        )
    }

    private fun stopContinuousDelete() {
        deleteRunnable?.let {
            handler.removeCallbacks(it)
        }

        deleteRunnable = null
    }

    private fun pasteClipboard() {
        try {
            val clipboard =
                getSystemService(Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager

            if (clipboard.hasPrimaryClip()) {
                val text = clipboard.primaryClip
                    ?.getItemAt(0)
                    ?.coerceToText(this)

                if (text != null) {
                    commit(text.toString())
                }
            } else {
                Toast.makeText(
                    this, "الحافظة فارغة",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (_: Exception) {
            Toast.makeText(
                this, "تعذر الوصول إلى الحافظة",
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
            if (special) white else white
        )

        val keyColor = when {
            value == "⌫" -> redLight
            value == "↵" -> red
            special -> red
            else -> dark
        }

        key.background = background(
            keyColor,
            8,
            if (special) redLight else Color.rgb(65, 30, 38)
        )

        val params = LinearLayout.LayoutParams(
            0, dp(keyHeight), weight
        )

        params.setMargins(dp(2), dp(3), dp(2), dp(3))
        key.layoutParams = params

        if (value == "⌫") {
            key.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startContinuousDelete()
                        true
                    }

                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL,
                    MotionEvent.ACTION_OUTSIDE -> {
                        stopContinuousDelete()
                        true
                    }

                    MotionEvent.ACTION_MOVE -> true

                    else -> true
                }
            }

            return key
        }

        key.setOnClickListener {
            when (value) {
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

                "ABC" -> {
                    mode = 0
                    refreshKeyboard()
                }

                "☺" -> {
                    mode = if (mode == 2) 0 else 2
                    refreshKeyboard()
                }

                "ملصقات" -> {
                    mode = 4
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
            val button = makeText(item.first, 19, redLight)
            button.background = background(dark, 10, red)

            val params = LinearLayout.LayoutParams(
                0, dp(38), 1f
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
            4 -> buildStickers(root)
            else -> {
                buildLetters(root)

                addRow(
                    root,
                    listOf("★", "♡", "✓", "→", "←", "∞", "♛")
                )
            }
        }

        addToolbar(root)
        addBottomBar(root)

        return root
    }

    private fun buildLetters(root: LinearLayout) {
        if (isArabic) {

            addRow(
                root,
                listOf(
                    "ض", "ص", "ث", "ق", "ف", "غ",
                    "ع", "ه", "خ", "ح", "ج", "د", "ذ"
                )
            )

            addRow(
                root,
                listOf(
                    "ش", "س", "ي", "ب", "ل", "ا",
                    "ت", "ن", "م", "ك", "ط", "ظ"
                )
            )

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
                listOf(
                    "q", "w", "e", "r", "t",
                    "y", "u", "i", "o", "p"
                )
            )

            addRow(
                root,
                listOf(
                    "a", "s", "d", "f", "g",
                    "h", "j", "k", "l"
                )
            )

            addRow(
                root,
                listOf(
                    "z", "x", "c", "v",
                    "b", "n", "m", "⌫"
                )
            )
        }
    }

    private fun buildNumbers(root: LinearLayout) {
        addRow(
            root,
            listOf("1","2","3","4","5","6","7","8","9","0")
        )

        addRow(
            root,
            listOf("@","#","$","%","&","-","+","(",")")
        )

        addRow(
            root,
            listOf("*","\"","'",":",";","!","؟","⌫")
        )
    }

    private fun buildEmoji(root: LinearLayout) {

        val categoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        emojiCategories.forEachIndexed { index, category ->

            val button = makeText(
                category,
                20,
                if (emojiCategory == index) redLight else white
            )

            button.background = background(
                if (emojiCategory == index) dark else black,
                7,
                red
            )

            val params = LinearLayout.LayoutParams(
                0, dp(40), 1f
            )

            params.setMargins(dp(1), dp(2), dp(1), dp(2))
            button.layoutParams = params

            button.setOnClickListener {
                emojiCategory = index
                refreshKeyboard()
            }

            categoryRow.addView(button)
        }

        root.addView(categoryRow)

        val emojis = emojiGroups[emojiCategory]

        emojis.chunked(8).forEach { group ->
            addRow(root, group)
        }

        val stickerButton = makeKey("ملصقات", 1f, true)
        val abcButton = makeKey("ABC", 1f, true)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        row.addView(stickerButton)
        row.addView(abcButton)
        root.addView(row)
    }

    private fun buildSymbols(root: LinearLayout) {
        addRow(
            root,
            listOf("َ","ُ","ِ","ْ","ّ","ً","ٌ","ٍ")
        )

        addRow(
            root,
            listOf("ـ","ٱ","ٰ","ۖ","ۗ","ۚ","ۛ","۞")
        )

        addRow(
            root,
            listOf("★","☆","♡","♥","✦","✧","❖","⌫")
        )
    }

    private fun buildStickers(root: LinearLayout) {

        val stickers = mutableListOf(
            "🌹❤️🌹",
            "🌸✨🌸",
            "👑❤️👑",
            "🌺💐🌺",
            "😍💕😍",
            "🤍🕊️🤍",
            "✨🌙✨",
            "🎉🎊🎉",
            "💖🥰💖",
            "🌷🌷🌷",
            "🔥👑🔥",
            "❤️‍🔥❤️‍🔥"
        )

        stickers.addAll(getCustomStickers())

        val addButton = makeKey("＋ إضافة ملصق", 1f, true)

        addButton.setOnClickListener {
            addCustomSticker()
        }

        root.addView(
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                addView(addButton)
            }
        )

        stickers.chunked(3).forEach { group ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            group.forEach { sticker ->
                val button = makeText(sticker, 23, white)
                button.background = background(dark, 10, red)

                val params = LinearLayout.LayoutParams(
                    0, dp(58), 1f
                )

                params.setMargins(dp(3), dp(3), dp(3), dp(3))
                button.layoutParams = params

                button.setOnClickListener {
                    commit(sticker)
                }

                row.addView(button)
            }

            root.addView(row)
        }

        val abc = makeKey("ABC", 1f, true)

        root.addView(
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                addView(abc)
            }
        )
    }

    private fun addCustomSticker() {
        val input = EditText(this).apply {
            hint = "اكتب نص الملصق"
            textSize = 18f
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }

        AlertDialog.Builder(this)
            .setTitle("إضافة ملصق جديد")
            .setView(input)
            .setPositiveButton("إضافة") { _, _ ->
                val value = input.text.toString().trim()

                if (value.isNotEmpty()) {
                    val stickers = getCustomStickers()
                    stickers.add(value)

                    prefs.edit()
                        .putStringSet("custom_stickers", stickers)
                        .apply()

                    refreshKeyboard()

                    Toast.makeText(
                        this,
                        "تمت إضافة الملصق",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun addBottomBar(root: LinearLayout) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val buttons = listOf(
            "123",
            "🌐",
            "مسافة",
            "رمز",
            "↵"
        )

        buttons.forEach { value ->

            val weight = if (value == "مسافة") 2f else 1f

            row.addView(
                makeKey(value, weight, true)
            )
        }

        root.addView(row)
    }

    private fun showPopup(
        anchor: View,
        content: View,
        width: Int = 260
    ): PopupWindow {

        val popup = PopupWindow(
            content,
            dp(width),
            dp(300),
            true
        )

        popup.isOutsideTouchable = true
        popup.setBackgroundDrawable(background(dark, 12, red))
        popup.elevation = dp(8).toFloat()
        popup.showAsDropDown(anchor)

        return popup
    }

    private fun showVariants(
        anchor: View,
        options: List<String>
    ) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }

        val popup = showPopup(anchor, layout, 250)

        options.forEach { value ->
            val button = makeText(value, 23, redLight)

            val params = LinearLayout.LayoutParams(
                dp(48), dp(55)
            )

            params.setMargins(dp(3), dp(3), dp(3), dp(3))
            button.layoutParams = params
            button.background = background(dark, 8, red)

            button.setOnClickListener {
                commit(value)
                popup.dismiss()
            }

            layout.addView(button)
        }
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
            val button = makeText(item.first, 17, white)
            button.background = background(dark, 8, red)

            val params = LinearLayout.LayoutParams(
                -1, dp(45)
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

        val items = countries.map { country ->

            country to {
                val flag = country.substringBefore(" ")
                commit(flag)
            }
        }

        popupList(anchor, items)
    }

    private fun showSettings(anchor: View) {

        val items = mutableListOf<Pair<String, () -> Unit>>()

        items.add(
            (if (soundOn) "🔊 الصوت: يعمل" else "🔇 الصوت: متوقف") to {
                soundOn = !soundOn
                prefs.edit().putBoolean("sound", soundOn).apply()

                Toast.makeText(
                    this,
                    if (soundOn) "تم تشغيل الصوت" else "تم إيقاف الصوت",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        items.add(
            "🎵 الصوت الحالي: ${soundNames[soundStyle]}" to {
                soundStyle = (soundStyle + 1) % soundNames.size

                prefs.edit()
                    .putInt("sound_style", soundStyle)
                    .apply()

                playSound()

                Toast.makeText(
                    this,
                    "الصوت: ${soundNames[soundStyle]}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        items.add(
            "زيادة ارتفاع الأزرار" to {
                keyHeight = (keyHeight + 4).coerceAtMost(65)
                prefs.edit().putInt("height", keyHeight).apply()
                refreshKeyboard()
            }
        )

        items.add(
            "تقليل ارتفاع الأزرار" to {
                keyHeight = (keyHeight - 4).coerceAtLeast(38)
                prefs.edit().putInt("height", keyHeight).apply()
                refreshKeyboard()
            }
        )

        items.add(
            "تكبير الحروف" to {
                keySize = (keySize + 1).coerceAtMost(28)
                prefs.edit().putInt("size", keySize).apply()
                refreshKeyboard()
            }
        )

        items.add(
            "تصغير الحروف" to {
                keySize = (keySize - 1).coerceAtLeast(14)
                prefs.edit().putInt("size", keySize).apply()
                refreshKeyboard()
            }
        )

        popupList(anchor, items)
    }

    private fun refreshKeyboard() {
        stopContinuousDelete()
        setInputView(buildKeyboard())
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopContinuousDelete()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        stopContinuousDelete()

        try {
            tone?.release()
        } catch (_: Exception) {
        }

        tone = null
        super.onDestroy()
    }
}
