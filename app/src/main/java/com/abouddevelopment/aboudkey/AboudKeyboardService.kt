
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context
import android.content.ClipboardManager
import android.view.View
import android.view.Gravity
import android.view.SoundEffectConstants
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var mode = "letters"

    private var keyHeight = 48
    private var keySize = 19
    private var soundEnabled = true

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(38, 38, 38)
    private val black = Color.BLACK

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    override fun onCreateInputView(): View {
        keyHeight = prefs.getInt("height", 48)
        keySize = prefs.getInt("size", 19)
        soundEnabled = prefs.getBoolean("sound", true)
        return createKeyboard()
    }

    private fun refreshKeyboard() {
        setInputView(createKeyboard())
    }

    private fun createKeyboard(): View {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            setPadding(3, 5, 3, 5)
        }

        fun addButton(
            parent: LinearLayout,
            label: String,
            weight: Float = 1f,
            height: Int = keyHeight,
            action: () -> Unit
        ) {
            val button = Button(this).apply {
                text = label
                textSize = if (label.length > 3) 13f
                           else keySize.toFloat()
                setTextColor(gold)
                setTypeface(null, Typeface.BOLD)
                setBackgroundColor(dark)
                isAllCaps = false
                setPadding(0, 0, 0, 0)

                setOnClickListener {
                    if (soundEnabled) {
                        it.playSoundEffect(
                            SoundEffectConstants.CLICK
                        )
                    }
                    action()
                }
            }

            parent.addView(
                button,
                LinearLayout.LayoutParams(
                    0, dp(height), weight
                ).apply {
                    setMargins(2, 2, 2, 2)
                }
            )
        }

        fun addRow(
            keys: List<String>,
            height: Int = keyHeight
        ) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                addButton(row, key, 1f, height) {
                    handleKey(key)
                }
            }

            root.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        // الشريط العلوي
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addButton(toolbar, "🌍", height = 43) {
            isArabic = !isArabic
            mode = "letters"
            Toast.makeText(
                this,
                if (isArabic) "العربية" else "English",
                Toast.LENGTH_SHORT
            ).show()
            refreshKeyboard()
        }

        addButton(toolbar, "▤", height = 43) {
            pasteClipboard()
        }

        addButton(toolbar, "⚙", height = 43) {
            mode = "settings"
            refreshKeyboard()
        }

        addButton(toolbar, "⋯", height = 43) {
            mode = "tools"
            refreshKeyboard()
        }

        root.addView(toolbar)

        when (mode) {

            "letters" -> {
                if (isArabic) {
                    addRow(listOf(
                        "ض","ص","ث","ق","ف","غ",
                        "ع","ه","خ","ح","ج"
                    ))

                    addRow(listOf(
                        "ش","س","ي","ب","ل","ا",
                        "ت","ن","م","ك","ط"
                    ))

                    addRow(listOf(
                        "ذ","ع","ؤ","ر","ى","ة",
                        "و","ز","ظ","د","⌫"
                    ))
                } else {
                    addRow(listOf(
                        "q","w","e","r","t",
                        "y","u","i","o","p"
                    ))

                    addRow(listOf(
                        "a","s","d","f","g","h","j","k","l"
                    ))

                    addRow(listOf(
                        "z","x","c","v","b","n","m","⌫"
                    ))
                }
            }

            "emoji" -> {
                addRow(listOf("😀","😂","🥰","😍","😘","😎"))
                addRow(listOf("😭","😡","🤔","👍","👎","❤️"))
                addRow(listOf("💔","💕","🔥","🌹","👏","🙏"))
                addRow(listOf("🎉","⭐","🌙","☀️","💯","🤣"))
                addRow(listOf("🐱","🐶","🦁","🌺","🍀","⚽"))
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

            "numbers" -> {
                addRow(listOf("1","2","3","4","5","6"))
                addRow(listOf("7","8","9","0","@","#"))
                addRow(listOf("!","؟","،","؛","%","&"))
                addRow(listOf("+","-","=","/","*","("))
            }

            "tools" -> {
                addRow(listOf("😀","التشكيل","الزخارف"))
                addRow(listOf("123","الحروف","رجوع"))
                addRow(listOf("📷","🎬","📁","🎙"))
            }

            "settings" -> {
                addRow(listOf("ارتفاع +","ارتفاع -"))
                addRow(listOf("حجم +","حجم -"))
                addRow(listOf("الصوت","رجوع"))
                addRow(listOf("حفظ"))
            }
        }

        // الشريط السفلي
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addButton(bottom, "123", height = 48) {
            mode = if (mode == "numbers") "letters" else "numbers"
            refreshKeyboard()
        }

        addButton(bottom, "😀", height = 48) {
            mode = if (mode == "emoji") "letters" else "emoji"
            refreshKeyboard()
        }

        addButton(bottom, "🌐", height = 48) {
            isArabic = !isArabic
            mode = "letters"
            refreshKeyboard()
        }

        addButton(bottom, "مسافة", 2.5f, 48) {
            currentInputConnection?.commitText(" ", 1)
        }

        addButton(bottom, "⌫", height = 48) {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }

        addButton(bottom, "↵", height = 48) {
            currentInputConnection?.commitText("\n", 1)
        }

        root.addView(bottom)

        return root
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return

        when (key) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "مسافة" -> ic.commitText(" ", 1)
            "↵" -> ic.commitText("\n", 1)

            "😀" -> {
                mode = "emoji"
                refreshKeyboard()
            }

            "التشكيل" -> {
                mode = "diacritics"
                refreshKeyboard()
            }

            "الزخارف" -> {
                mode = "decorations"
                refreshKeyboard()
            }

            "123" -> {
                mode = "numbers"
                refreshKeyboard()
            }

            "الحروف" -> {
                mode = "letters"
                refreshKeyboard()
            }

            "رجوع" -> {
                mode = "letters"
                refreshKeyboard()
            }

            "ارتفاع +" -> changeSetting("height", 4)
            "ارتفاع -" -> changeSetting("height", -4)
            "حجم +" -> changeSetting("size", 1)
            "حجم -" -> changeSetting("size", -1)

            "الصوت" -> {
                soundEnabled = !soundEnabled
                Toast.makeText(
                    this,
                    if (soundEnabled) "الصوت مفعل"
                    else "الصوت متوقف",
                    Toast.LENGTH_SHORT
                ).show()
            }

            "حفظ" -> {
                prefs.edit()
                    .putInt("height", keyHeight)
                    .putInt("size", keySize)
                    .putBoolean("sound", soundEnabled)
                    .apply()

                mode = "letters"
                refreshKeyboard()
            }

            "📷", "🎬", "📁", "🎙" -> {
                Toast.makeText(
                    this,
                    "هذه الميزة تحتاج تكامل Android إضافياً",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> ic.commitText(key, 1)
        }
    }

    private fun changeSetting(setting: String, amount: Int) {
        if (setting == "height") {
            keyHeight = (keyHeight + amount).coerceIn(35, 70)
        } else {
            keySize = (keySize + amount).coerceIn(12, 32)
        }
        refreshKeyboard()
    }

    private fun pasteClipboard() {
        try {
            val clipboard = getSystemService(
                Context.CLIPBOARD_SERVICE
            ) as ClipboardManager

            val clip = clipboard.primaryClip

            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0)
                    .coerceToText(this)

                currentInputConnection?.commitText(text, 1)
            } else {
                Toast.makeText(
                    this,
                    "الحافظة فارغة",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "تعذر الوصول إلى الحافظة",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
