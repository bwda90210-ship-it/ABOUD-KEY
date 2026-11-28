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
import android.widget.*
import android.app.AlertDialog

class AboudKeyboardService : InputMethodService() {

    private var arabic = true
    private var mode = "letters"
    private var keyHeight = 48
    private var keySize = 19
    private var soundOn = true
    private var tone: ToneGenerator? = null

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(35, 35, 35)
    private val black = Color.rgb(10, 10, 10)

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    private val variants = mapOf(
        "ا" to listOf("أ", "إ", "آ", "ٱ", "ء"),
        "أ" to listOf("ا", "إ", "آ"),
        "إ" to listOf("ا", "أ", "آ"),
        "ي" to listOf("ئ", "ى"),
        "ه" to listOf("ة"),
        "ة" to listOf("ه"),
        "و" to listOf("ؤ"),
        "ك" to listOf("ڪ"),
        "ض" to listOf("ظ"),
        "د" to listOf("ذ"),
        "ر" to listOf("ز"),
        "ت" to listOf("ة"),
        "a" to listOf("á", "à", "ä"),
        "e" to listOf("é", "è", "ë"),
        "i" to listOf("í", "ï"),
        "o" to listOf("ó", "ö"),
        "u" to listOf("ú", "ü")
    )

    private val countries = listOf(
        "🇸🇦 العربية",
        "🇬🇧 English",
        "🇺🇸 English US",
        "🇧🇬 Български",
        "🇫🇷 Français",
        "🇩🇪 Deutsch",
        "🇪🇸 Español",
        "🇹🇷 Türkçe",
        "🇮🇹 Italiano",
        "🇷🇺 Русский"
    )

    override fun onCreate() {
        super.onCreate()
        keyHeight = prefs.getInt("height", 48)
        keySize = prefs.getInt("size", 19)
        soundOn = prefs.getBoolean("sound", true)

        try {
            tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (_: Exception) {
            tone = null
        }
    }

    override fun onDestroy() {
        tone?.release()
        tone = null
        super.onDestroy()
    }

    override fun onCreateInputView(): View = buildKeyboard()

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun playSound() {
        if (!soundOn) return
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
        } catch (_: Exception) {
        }
    }

    private fun refresh() {
        setInputView(buildKeyboard())
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
    }

    private fun delete() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun makeBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(dark)
            setStroke(dp(1), Color.rgb(105, 85, 40))
            cornerRadius = dp(7).toFloat()
        }
    }

    private fun makeButton(
        label: String,
        size: Int = keySize,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = size.toFloat()
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = makeBackground()
            isClickable = true
            isFocusable = true
            setPadding(dp(2), dp(2), dp(2), dp(2))
            setOnClickListener {
                playSound()
                action()
            }
        }
    }

    private fun keyParams(weight: Float = 1f): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, dp(keyHeight), weight).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        }
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val tools = listOf(
            "👑 ABOUD" to { showTools(itAnchor = root) },
            "🌍" to { showCountries(root) },
            "⚙" to { showSettings(root) },
            "⋯" to { showTools(root) }
        )

        tools.forEach { (label, action) ->
            toolbar.addView(
                makeButton(label, 17) { action() },
                LinearLayout.LayoutParams(0, dp(40), 1f)
            )
        }

        root.addView(toolbar)

        fun addRow(keys: List<String>) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val button = makeButton(key) {
                    when (key) {
                        "⌫" -> delete()
                        else -> commit(key)
                    }
                }

                if (variants.containsKey(key)) {
                    button.setOnLongClickListener {
                        showVariants(button, key)
                        true
                    }
                }

                line.addView(button, keyParams())
            }

            root.addView(line)
        }

        when (mode) {
            "letters" -> {
                if (arabic) {
                    addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"))
                    addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"))
                    addRow(listOf("ذ","ع","ؤ","ر","ى","ة","و","ز","ظ","د","⌫"))
                } else {
                    addRow(listOf("q","w","e","r","t","y","u","i","o","p"))
                    addRow(listOf("a","s","d","f","g","h","j","k","l"))
                    addRow(listOf("z","x","c","v","b","n","m","⌫"))
                }
            }

            "emoji" -> {
                addRow(listOf("😀","😂","🥰","😍","😘","😎"))
                addRow(listOf("😭","😡","🤔","👍","👎","❤️"))
                addRow(listOf("💔","💕","🔥","🌹","👏","🙏"))
                addRow(listOf("🎉","⭐","🌙","☀️","💯","🤣"))
                addRow(listOf("🐱","🐶","🦁","🌺","🍀","⚽"))
            }

            "numbers" -> {
                addRow(listOf("1","2","3","4","5","6"))
                addRow(listOf("7","8","9","0","@","#"))
                addRow(listOf("!","؟","،","؛","%","&"))
                addRow(listOf("+","-","=","/","*","⌫"))
            }

            "diacritics" -> {
                addRow(listOf("َ","ُ","ِ","ْ","ّ","ٰ"))
                addRow(listOf("ً","ٌ","ٍ","ٓ","ٔ","ٕ"))
                addRow(listOf("ـ","ۡ","ۢ","ۣ","ۤ","ۥ"))
            }

            "decorations" -> {
                addRow(listOf("ـ","۞","❀","♡","ღ","✦"))
                addRow(listOf("★","☆","♛","♕","❥","❦"))
                addRow(listOf("『","』","【","】","彡","乂"))
                addRow(listOf("༺","༻","◈","◇","◆","✿"))
            }
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun bottomKey(label: String, weight: Float = 1f, action: () -> Unit) {
            bottom.addView(
                makeButton(label, 16, action),
                LinearLayout.LayoutParams(0, dp(46), weight).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                }
            )
        }

        bottomKey("123") {
            mode = if (mode == "numbers") "letters" else "numbers"
            refresh()
        }

        bottomKey("😊") {
            mode = if (mode == "emoji") "letters" else "emoji"
            refresh()
        }

        bottomKey("🌐") {
            showCountries(root)
        }

        bottomKey("مسافة", 2f) {
            commit(" ")
        }

        bottomKey("⌫") {
            delete()
        }

        bottomKey("↵") {
            currentInputConnection?.commitText("\n", 1)
        }

        root.addView(bottom)
        return root
    }

    private fun showVariants(anchor: View, key: String) {
        val options = variants[key] ?: return

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(dark)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        val popup = PopupWindow(
            content,
            dp(options.size * 48),
            dp(55),
            true
        )

        options.forEach { option ->
            content.addView(
                makeButton(option, 21) {
                    commit(option)
                    popup.dismiss()
                },
                LinearLayout.LayoutParams(dp(48), dp(48))
            )
        }

        popup.elevation = dp(8).toFloat()
        popup.showAsDropDown(anchor, 0, -dp(60))
    }

    private fun showMenu(
        anchor: View,
        title: String,
        items: List<Pair<String, () -> Unit>>
    ) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        val popup = PopupWindow(
            content,
            dp(230),
            dp((items.size * 48 + 12).coerceAtMost(330)),
            true
        )

        items.forEach { (label, action) ->
            content.addView(
                makeButton(label, 16) {
                    popup.dismiss()
                    action()
                },
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(46)
                )
            )
        }

        popup.elevation = dp(10).toFloat()
        popup.showAsDropDown(anchor)
    }

    private fun showCountries(anchor: View) {
        val items = countries.mapIndexed { index, country ->
            country to {
                when (index) {
                    0 -> {
                        arabic = true
                        mode = "letters"
                        refresh()
                    }
                    1, 2 -> {
                        arabic = false
                        mode = "letters"
                        refresh()
                    }
                    else -> Toast.makeText(
                        this,
                        "تخطيط هذه اللغة غير مضاف حالياً",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        showMenu(anchor, "اللغات والأعلام", items)
    }

    private fun showTools(anchor: View) {
        val items = listOf(
            "😀 الإيموجي" to {
                mode = "emoji"
                refresh()
            },
            "َ التشكيل" to {
                mode = "diacritics"
                refresh()
            },
            "✦ الزخارف والرموز" to {
                mode = "decorations"
                refresh()
            },
            "123 الأرقام" to {
                mode = "numbers"
                refresh()
            },
            "⌨ الحروف" to {
                mode = "letters"
                refresh()
            },
            "📋 الحافظة" to {
                Toast.makeText(
                    this,
                    "يمكنك استخدام أمر لصق من حافظة الهاتف",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        showMenu(anchor, "أدوات ABOUD KEY", items)
    }

    private fun showSettings(anchor: View) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(dark)
        }

        val heightLabel = TextView(this).apply {
            text = "ارتفاع الأزرار"
            setTextColor(gold)
        }

        val heightBar = SeekBar(this).apply {
            max = 24
            progress = keyHeight - 40
        }

        val sizeLabel = TextView(this).apply {
            text = "حجم الحروف"
            setTextColor(gold)
        }

        val sizeBar = SeekBar(this).apply {
            max = 16
            progress = keySize - 12
        }

        val sound = CheckBox(this).apply {
            text = "تشغيل صوت الأزرار"
            setTextColor(gold)
            isChecked = soundOn
        }

        val save = makeButton("حفظ الإعدادات", 16) {
            keyHeight = heightBar.progress + 40
            keySize = sizeBar.progress + 12
            soundOn = sound.isChecked

            prefs.edit()
                .putInt("height", keyHeight)
                .putInt("size", keySize)
                .putBoolean("sound", soundOn)
                .apply()

            refresh()
        }

        content.addView(heightLabel)
        content.addView(heightBar)
        content.addView(sizeLabel)
        content.addView(sizeBar)
        content.addView(sound)
        content.addView(save, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(45)
        ))

        val popup = PopupWindow(
            content,
            dp(260),
            dp(270),
            true
        )

        popup.elevation = dp(10).toFloat()
        popup.showAsDropDown(anchor)
    }
}
