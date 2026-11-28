
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.Gravity
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var emojiMode = false

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(35, 35, 35)

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(4, 5, 4, 5)
        }

        fun addRow(keys: List<String>, height: Int = 43) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = if (key.length > 3) 13f else 17f
                    setTextColor(gold)
                    setTypeface(null, Typeface.BOLD)
                    setBackgroundColor(dark)
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)

                    setOnClickListener {
                        handleKey(key)
                    }
                }

                val params = LinearLayout.LayoutParams(
                    0, dp(height), 1f
                ).apply {
                    setMargins(2, 2, 2, 2)
                }

                row.addView(button, params)
            }

            root.addView(
                row,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        if (emojiMode) {
            addRow(listOf("😀","😂","🥰","😍","😘","😎"))
            addRow(listOf("😭","😡","🤔","👍","👎","❤️"))
            addRow(listOf("💔","💕","🔥","🌹","👏","🙏"))
            addRow(listOf("🎉","⭐","🌙","☀️","💯","🤣"))
            addRow(listOf("🐱","🐶","🦁","🌺","🍀","⚽"))
            addRow(listOf("🔤","⌫","مسافة","↵"))
        } else {

            if (isArabic) {
                addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د","ذ"))
                addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"))
                addRow(listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"))
            } else {
                addRow(listOf("q","w","e","r","t","y","u","i","o","p"))
                addRow(listOf("a","s","d","f","g","h","j","k","l"))
                addRow(listOf("z","x","c","v","b","n","m"))
            }

            if (isArabic) {
                addRow(listOf("َ","ً","ُ","ٌ","ِ","ٍ","ْ","ّ","ٰ"), 38)
            }

            addRow(listOf("ـ","۞","❀","♡","ღ","✦","★"), 38)

            addRow(listOf("🌐","😀","📷","🎬","📁","🎙️","⌫"))
            addRow(listOf("123",",","مسافة",".","↵"))
        }

        return root
    }

    private fun handleKey(key: String) {
        val connection: InputConnection =
            currentInputConnection ?: return

        when (key) {
            "🌐" -> {
                isArabic = !isArabic
                emojiMode = false
                setInputView(createKeyboard())
            }

            "😀" -> {
                emojiMode = true
                setInputView(createKeyboard())
            }

            "🔤" -> {
                emojiMode = false
                setInputView(createKeyboard())
            }

            "⌫" -> {
                connection.deleteSurroundingText(1, 0)
            }

            "مسافة" -> {
                connection.commitText(" ", 1)
            }

            "↵" -> {
                connection.commitText("\n", 1)
            }

            "📷", "🎬", "📁" -> {
                Toast.makeText(
                    this,
                    "إرفاق الوسائط يحتاج إلى دعم التطبيق المضيف",
                    Toast.LENGTH_LONG
                ).show()
            }

            "🎙️" -> {
                Toast.makeText(
                    this,
                    "الإملاء الصوتي يحتاج إلى تكامل مع خدمة التعرف على الصوت",
                    Toast.LENGTH_LONG
                ).show()
            }

            "123" -> {
                connection.commitText("123", 1)
            }

            "," -> connection.commitText(",", 1)
            "." -> connection.commitText(".", 1)

            else -> {
                connection.commitText(key, 1)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
