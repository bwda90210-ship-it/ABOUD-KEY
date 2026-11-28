
package com.abouddevelopment.aboudkey

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.Gravity
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(5, 8, 5, 8)
        }

        val gold = Color.rgb(212, 175, 55)

        fun addRow(keys: List<String>) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = 17f
                    setTextColor(gold)
                    setTypeface(null, Typeface.BOLD)
                    setBackgroundColor(Color.rgb(35, 35, 35))
                    isAllCaps = false
                    setPadding(1, 1, 1, 1)

                    setOnClickListener {
                        handleKey(key)
                        if (key == "🌐") {
                            val newView = createKeyboard()
                            setInputView(newView)
                        }
                    }
                }

                val params = LinearLayout.LayoutParams(
                    0, dp(52), 1f
                ).apply {
                    setMargins(2, 3, 2, 3)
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

        if (isArabic) {
            addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"))
            addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"))
            addRow(listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"))
        } else {
            addRow(listOf("q","w","e","r","t","y","u","i","o","p"))
            addRow(listOf("a","s","d","f","g","h","j","k","l"))
            addRow(listOf("z","x","c","v","b","n","m"))
        }

        addRow(listOf("🌐", "😀", "📎", "🎙️", "⌫"))
        addRow(listOf("123", ",", "مسافة", ".", "↵"))

        return root
    }

    private fun handleKey(key: String) {
        val connection: InputConnection =
            currentInputConnection ?: return

        when (key) {
            "🌐" -> isArabic = !isArabic
            "مسافة" -> connection.commitText(" ", 1)
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "↵" -> connection.commitText("\n", 1)
            "😀", "📎", "🎙️", "123", "," , "." -> {
                if (key == ",") connection.commitText(",", 1)
                if (key == ".") connection.commitText(".", 1)
            }
            else -> connection.commitText(key, 1)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
