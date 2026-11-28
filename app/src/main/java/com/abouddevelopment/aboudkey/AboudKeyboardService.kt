
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.View
import android.view.SoundEffectConstants
import android.view.ViewConfiguration
import android.view.inputmethod.InputConnection
import android.widget.*
import android.graphics.drawable.GradientDrawable

class AboudKeyboardService : InputMethodService() {

    private var arabic = true
    private var mode = "letters"
    private var keyHeight = 48
    private var keySize = 19
    private var soundOn = true
    private var tone: ToneGenerator? = null

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(38, 38, 38)
    private val black = Color.BLACK

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    private val variants = mapOf(
        "ا" to listOf("أ","إ","آ","ٱ","ء"),
        "أ" to listOf("ا","إ","آ","ٱ"),
        "إ" to listOf("ا","أ","آ","ٱ"),
        "و" to listOf("ؤ","و"),
        "ي" to listOf("ئ","ى","ي"),
        "ه" to listOf("ة","ه"),
        "ة" to listOf("ه","ة"),
        "ى" to listOf("ي","ى"),
        "ك" to listOf("ڪ","ك"),
        "س" to listOf("س","ش"),
        "د" to listOf("ذ","د"),
        "ر" to listOf("ز","ر"),
        "ض" to listOf("ظ","ض"),
        "ت" to listOf("ة","ت")
    )

    private val countries = listOf(
        "🇸🇦  العربية",
        "🇬🇧  English",
        "🇧🇬  Български",
        "🇫🇷  Français",
        "🇩🇪  Deutsch",
        "🇪🇸  Español",
        "🇹🇷  Türkçe",
        "🇮🇹  Italiano",
        "🇷🇺  Русский",
        "🇺🇸  English (US)"
    )

    override fun onCreate() {
        super.onCreate()
        keyHeight = prefs.getInt("height", 48)
        keySize = prefs.getInt("size", 19)
        soundOn = prefs.getBoolean("sound", true)
        tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 65)
    }

    override fun onDestroy() {
        tone?.release()
        tone = null
        super.onDestroy()
    }

    override fun onCreateInputView(): View = buildKeyboard()

    private fun playKeySound() {
        if (soundOn) {
            try {
                tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
            } catch (_: Exception) {
                // الصوت قد يتأثر بإعدادات الجهاز
            }
        }
    }

    private fun refresh() {
        setInputView(buildKeyboard())
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            setPadding(3, 5, 3, 5)
        }

        fun row(
            keys: List<String>,
            height: Int = keyHeight
        ) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = keySize.toFloat()
                    setTextColor(gold)
                    setTypeface(null, Typeface.BOLD)
                    setBackgroundColor(dark)
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)

                    setOnClickListener {
                        playKeySound()
                        press(key)
                    }

                    if (variants.containsKey(key)) {
                        setOnLongClickListener {
                            playKeySound()
                            showVariants(it, key)
                            true
                        }
                    }
                }

                line.addView(
                    button,
                    LinearLayout.LayoutParams(
                        0, dp(height), 1f
                    ).apply {
                        setMargins(2, 2, 2, 2)
                    }
                )
            }

            root.addView(line)
        }

        // شريط الأدوات
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun tool(label: String, action: () -> Unit) {
            val b = Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(gold)
                setBackgroundColor(dark)
                isAllCaps = false
                setOnClickListener {
                    playKeySound()
                    action()
                }
            }

            toolbar.addView(
                b,
                LinearLayout.LayoutParams(0, dp(42), 1f)
            )
        }

        tool("🌍") { showCountries() }
        tool("⚙") { showSettings() }
        tool("⋯") { showTools() }

        root.addView(toolbar)

        when (mode) {
            "letters" -> {
                if (arabic) {
                    row(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"))
                    row(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"))
                    row(listOf("ذ","ع","ؤ","ر","ى","ة","و","ز","ظ","د","⌫"))
                } else {
                    row(listOf("q","w","e","r","t","y","u","i","o","p"))
                    row(listOf("a","s","d","f","g","h","j","k","l"))
                    row(listOf("z","x","c","v","b","n","m","⌫"))
                }
            }

            "emoji" -> {
                row(listOf("😀","😂","🥰","😍","😘","😎"))
                row(listOf("😭","😡","🤔","👍","👎","❤️"))
                row(listOf("💔","💕","🔥","🌹","👏","🙏"))
                row(listOf("🎉","⭐","🌙","☀️","💯","🤣"))
                row(listOf("🐱","🐶","🦁","🌺","🍀","⚽"))
            }

            "diacritics" -> {
                row(listOf("َ","ُ","ِ","ْ","ّ","ٰ"))
                row(listOf("ً","ٌ","ٍ","ٓ","ٔ","ٕ"))
                row(listOf("ـ","ۡ","ۢ","ۣ","ۤ","ۥ"))
            }

            "decorations" -> {
                row(listOf("ـ","۞","❀","♡","ღ","✦"))
                row(listOf("★","☆","♛","♕","❥","❦"))
                row(listOf("『","』","【","】","彡","乂"))
                row(listOf("༺","༻","◈","◇","◆","✿"))
            }

            "numbers" -> {
                row(listOf("1","2","3","4","5","6"))
                row(listOf("7","8","9","0","@","#"))
                row(listOf("!","؟","،","؛","%","&"))
                row(listOf("+","-","=","/","*","("))
            }
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        fun bottomButton(label: String, weight: Float = 1f, action: () -> Unit) {
            val b = Button(this).apply {
                text = label
                textSize = 16f
                setTextColor(gold)
                setBackgroundColor(dark)
                isAllCaps = false
                setOnClickListener {
                    playKeySound()
                    action()
                }
            }
            bottom.addView(
                b,
                LinearLayout.LayoutParams(0, dp(48), weight)
                    .apply { setMargins(2, 2, 2, 2) }
            )
        }

        bottomButton("123") {
            mode = if (mode == "numbers") "letters" else "numbers"
            refresh()
        }

        bottomButton("😀") {
            mode = if (mode == "emoji") "letters" else "emoji"
            refresh()
        }

        bottomButton("🌐") {
            showCountries()
        }

        bottomButton("مسافة", 2f) {
            currentInputConnection?.commitText(" ", 1)
        }

        bottomButton("⌫") {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }

        bottomButton("↵") {
            currentInputConnection?.commitText("\n", 1)
        }

        root.addView(bottom)
        return root
    }

    private fun press(key: String) {
        val ic = currentInputConnection ?: return

        when (key) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            else -> ic.commitText(key, 1)
        }
    }

    private fun showVariants(anchor: View, key: String) {
        val options = variants[key] ?: return

        val popupContent = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(dark)
            setPadding(5, 5, 5, 5)
        }

        val popup = PopupWindow(
            popupContent,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(55),
            true
        )

        options.forEach { option ->
            val b = Button(this).apply {
                text = option
                textSize = 22f
                setTextColor(gold)
                setBackgroundColor(dark)
                isAllCaps = false
                setOnClickListener {
                    playKeySound()
                    currentInputConnection?.commitText(option, 1)
                    popup.dismiss()
                }
            }
            popupContent.addView(
                b,
                LinearLayout.LayoutParams(dp(48), dp(48))
            )
        }

        popup.elevation = dp(8).toFloat()
        popup.showAsDropDown(anchor, 0, -dp(65))
    }

    private fun showCountries() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
            setPadding(8, 8, 8, 8)
        }

        val popup = PopupWindow(
            layout,
            dp(230),
            dp(330),
            true
        )

        countries.forEachIndexed { index, country ->
            val b = Button(this).apply {
                text = country
                textSize = 16f
                setTextColor(gold)
                setBackgroundColor(dark)
                isAllCaps = false
                setOnClickListener {
                    when (index) {
                        0 -> arabic = true
                        1, 9 -> arabic = false
                        else -> {
                            Toast.makeText(
                                this@AboudKeyboardService,
                                "هذه اللغة تحتاج إضافة تخطيط حروف خاص بها",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setOnClickListener
                        }
                    }
                    mode = "letters"
                    popup.dismiss()
                    refresh()
                }
            }
            layout.addView(
                b,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(44)
                )
            )
        }

        popup.elevation = dp(8).toFloat()
        popup.showAtLocation(
            window?.window?.decorView,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            0,
            dp(80)
        )
    }

    private fun showTools() {
        val items = arrayOf(
            "الإيموجي",
            "التشكيل",
            "الزخارف",
            "الأرقام",
            "الحروف"
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        val popup = PopupWindow(
            layout,
            dp(210),
            dp(260),
            true
        )

        items.forEachIndexed { index, item ->
            val b = Button(this).apply {
                text = item
                setTextColor(gold)
                setBackgroundColor(dark)
                isAllCaps = false
                setOnClickListener {
                    mode = when (index) {
                        0 -> "emoji"
                        1 -> "diacritics"
                        2 -> "decorations"
                        3 -> "numbers"
                        else -> "letters"
                    }
                    popup.dismiss()
                    refresh()
                }
            }
            layout.addView(b)
        }

        popup.showAtLocation(
            window?.window?.decorView,
            Gravity.CENTER,
            0,
            0
        )
    }

    private fun showSettings() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 10, 20, 10)
            setBackgroundColor(Color.WHITE)
        }

        val hTitle = TextView(this).apply {
            text = "ارتفاع الأزرار"
            setTextColor(Color.BLACK)
        }

        val hBar = SeekBar(this).apply {
            max = 35
            progress = keyHeight - 35
        }

        val sTitle = TextView(this).apply {
            text = "حجم الحروف"
            setTextColor(Color.BLACK)
        }

        val sBar = SeekBar(this).apply {
            max = 20
            progress = keySize - 12
        }

        val sound = CheckBox(this).apply {
            text = "تفعيل الصوت"
            setTextColor(Color.BLACK)
            isChecked = soundOn
        }

        layout.addView(hTitle)
        layout.addView(hBar)
        layout.addView(sTitle)
        layout.addView(sBar)
        layout.addView(sound)

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("إعدادات ABOUD KEY")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                keyHeight = hBar.progress + 35
                keySize = sBar.progress + 12
                soundOn = sound.isChecked

                prefs.edit()
                    .putInt("height", keyHeight)
                    .putInt("size", keySize)
                    .putBoolean("sound", soundOn)
                    .apply()

                refresh()
            }
            .setNegativeButton("إلغاء", null)
            .create()

        dialog.show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
