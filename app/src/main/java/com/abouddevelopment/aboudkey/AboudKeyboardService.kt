
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.view.Gravity
import android.view.SoundEffectConstants
import android.view.inputmethod.InputConnection
import android.widget.*
import android.app.AlertDialog

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var mode = "letters"

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(38, 38, 38)

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", MODE_PRIVATE)
    }

    private fun height() = prefs.getInt("height", 48)
    private fun size() = prefs.getInt("size", 20)
    private fun sound() = prefs.getBoolean("sound", true)

    override fun onCreateInputView(): View = keyboard()

    private fun refresh() {
        setInputView(keyboard())
    }

    private fun keyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(4, 5, 4, 5)
        }

        fun row(keys: List<String>, h: Int = height()) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val b = Button(this).apply {
                    text = key
                    textSize = size().toFloat()
                    setTextColor(gold)
                    setTypeface(null, Typeface.BOLD)
                    setBackgroundColor(dark)
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)

                    setOnClickListener {
                        if (sound()) {
                            it.playSoundEffect(
                                SoundEffectConstants.CLICK
                            )
                        }
                        press(key)
                    }
                }

                line.addView(
                    b,
                    LinearLayout.LayoutParams(
                        0, dp(h), 1f
                    ).apply {
                        setMargins(2, 2, 2, 2)
                    }
                )
            }

            root.addView(line)
        }

        // شريط الأدوات
        val tools = LinearLayout(this).apply {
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
                setOnClickListener { action() }
            }
            tools.addView(
                b,
                LinearLayout.LayoutParams(0, dp(42), 1f)
            )
        }

        tool("🌍") { languages() }
        tool("▤") { clipboard() }
        tool("⚙") { settings() }
        tool("⋯") { menu() }

        root.addView(tools)

        when (mode) {
            "letters" -> {
                if (isArabic) {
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

        // الشريط السفلي
        row(
            listOf(
                "123",
                "😀",
                "🌐",
                "مسافة",
                "⌫",
                "↵"
            ),
            48
        )

        return root
    }

    private fun press(key: String) {
        val ic = currentInputConnection ?: return

        when (key) {
            "😀" -> {
                mode = "emoji"
                refresh()
            }

            "123" -> {
                mode = if (mode == "numbers") "letters" else "numbers"
                refresh()
            }

            "🌐" -> languages()

            "مسافة" -> ic.commitText(" ", 1)

            "⌫" -> ic.deleteSurroundingText(1, 0)

            "↵" -> ic.commitText("\n", 1)

            else -> ic.commitText(key, 1)
        }
    }

    private fun languages() {
        val names = arrayOf(
            "🇸🇦 العربية",
            "🇬🇧 English"
        )

        AlertDialog.Builder(this)
            .setTitle("اختيار اللغة")
            .setItems(names) { _, which ->
                isArabic = which == 0
                mode = "letters"
                refresh()
            }
            .show()
    }

    private fun menu() {
        val items = arrayOf(
            "الإيموجي 😀",
            "التشكيل العربي",
            "الزخارف والرموز",
            "لوحة الأرقام",
            "لوحة الحروف",
            "الإعدادات"
        )

        AlertDialog.Builder(this)
            .setTitle("أدوات ABOUD KEY")
            .setItems(items) { _, which ->
                mode = when (which) {
                    0 -> "emoji"
                    1 -> "diacritics"
                    2 -> "decorations"
                    3 -> "numbers"
                    else -> "letters"
                }
                if (which == 5) {
                    settings()
                } else {
                    refresh()
                }
            }
            .show()
    }

    private fun settings() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(25, 15, 25, 10)
        }

        val hTitle = TextView(this).apply {
            text = "ارتفاع لوحة المفاتيح"
            textSize = 16f
        }

        val hBar = SeekBar(this).apply {
            max = 35
            progress = height() - 35
        }

        val sTitle = TextView(this).apply {
            text = "حجم الحروف"
            textSize = 16f
        }

        val sBar = SeekBar(this).apply {
            max = 20
            progress = size() - 12
        }

        val soundCheck = CheckBox(this).apply {
            text = "صوت الأزرار"
            isChecked = sound()
        }

        layout.addView(hTitle)
        layout.addView(hBar)
        layout.addView(sTitle)
        layout.addView(sBar)
        layout.addView(soundCheck)

        AlertDialog.Builder(this)
            .setTitle("إعدادات ABOUD KEY")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                prefs.edit()
                    .putInt("height", hBar.progress + 35)
                    .putInt("size", sBar.progress + 12)
                    .putBoolean("sound", soundCheck.isChecked)
                    .apply()
                refresh()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun clipboard() {
        val manager = getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        val clip = manager.primaryClip

        if (clip == null || clip.itemCount == 0) {
            Toast.makeText(
                this,
                "الحافظة فارغة",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val items = (0 until clip.itemCount).map {
            clip.getItemAt(it).coerceToText(this).toString()
        }

        AlertDialog.Builder(this)
            .setTitle("الحافظة")
            .setItems(items.toTypedArray()) { _, which ->
                currentInputConnection?.commitText(
                    items[which], 1
                )
            }
            .show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
