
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
import android.widget.Toast
import android.app.AlertDialog
import android.media.AudioManager
import android.media.ToneGenerator

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var isNumbers = false
    private var soundEnabled = true
    private var vibrationEnabled = true

    private val gold = Color.rgb(220, 180, 65)
    private val keyboardBackground = Color.rgb(12, 12, 15)
    private val keyColor = Color.rgb(34, 34, 40)

    private var tone: ToneGenerator? = null

    override fun onCreate() {
        super.onCreate()
        tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 65)
    }

    override fun onCreateInputView(): View {
        return createKeyboard()
    }

    private fun createKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(7), dp(5), dp(7))
            setBackgroundColor(keyboardBackground)
        }

        // شريط الأدوات
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf("😀", "🇸🇾", "🇵🇸", "🇧🇬", "🎙️", "🖼️", "📁").forEach {
            toolbar.addView(
                makeButton(it, 15f),
                LinearLayout.LayoutParams(0, dp(42), 1f)
            )
        }

        root.addView(toolbar)

        // الرموز
        addRow(root, listOf("★", "♡", "✓", "→", "←", "∞", "♛"))

        if (isNumbers) {
            addRow(root, listOf("1","2","3","4","5","6","7","8","9","0"))
            addRow(root, listOf("@","#","$","%","&","-","+","(",")"))
            addRow(root, listOf("*","\"","'",";",":","!","?","⌫"))
        } else if (isArabic) {
            addRow(root, listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"))
            addRow(root, listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"))
            addRow(root, listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"))
        } else {
            addRow(root, listOf("q","w","e","r","t","y","u","i","o","p"))
            addRow(root, listOf("a","s","d","f","g","h","j","k","l"))
            addRow(root, listOf("⇧","z","x","c","v","b","n","m","⌫"))
        }

        // الصف السفلي
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        listOf("🌐", "?123", ",", "مسافة", ".", "↵").forEach { key ->
            val weight = if (key == "مسافة") 3f else 1f
            val button = makeButton(key, 14f)

            bottom.addView(
                button,
                LinearLayout.LayoutParams(0, dp(48), weight).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
            )

            button.setOnClickListener {
                tap(button)
                handleKey(key)
            }
        }

        root.addView(bottom)
        return root
    }

    private fun addRow(root: LinearLayout, keys: List<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        keys.forEach { key ->
            val button = makeButton(key, 17f)

            row.addView(
                button,
                LinearLayout.LayoutParams(0, dp(49), 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
            )

            button.setOnClickListener {
                tap(button)
                handleKey(key)
            }

            button.setOnLongClickListener {
                tap(button)
                showAlternatives(key)
                true
            }
        }

        root.addView(row)
    }

    // إنشاء المفتاح وإصلاح تعارض background
    private fun makeButton(text: String, size: Float): Button {
        return Button(this).apply {
            this.text = text
            textSize = size
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            stateListAnimator = null

            this.background = GradientDrawable().apply {
                setColor(keyColor)
                cornerRadius = dp(9).toFloat()
                setStroke(dp(1), Color.rgb(75, 65, 43))
            }

            setPadding(dp(1), dp(1), dp(1), dp(1))
        }
    }

    private fun tap(view: View) {
        if (soundEnabled) {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
        }

        if (vibrationEnabled) {
            view.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP
            )
        }
    }

    private fun handleKey(key: String) {
        val connection: InputConnection =
            currentInputConnection ?: return

        when (key) {
            "🌐" -> {
                isArabic = !isArabic
                isNumbers = false
                setInputView(createKeyboard())
            }

            "?123" -> {
                isNumbers = !isNumbers
                setInputView(createKeyboard())
            }

            "مسافة" -> connection.commitText(" ", 1)
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "↵" -> connection.commitText("\n", 1)
            "⇧" -> Toast.makeText(
                this,
                "وضع الأحرف الكبيرة",
                Toast.LENGTH_SHORT
            ).show()

            "," -> connection.commitText(",", 1)
            "." -> connection.commitText(".", 1)

            else -> connection.commitText(key, 1)
        }
    }

    private fun showAlternatives(key: String) {
        val alternatives = when (key) {
            "ا" -> listOf("أ", "إ", "آ", "ٱ")
            "ي" -> listOf("ى", "ئ", "ي")
            "ه" -> listOf("ة", "ه")
            "و" -> listOf("ؤ", "و")
            "ض" -> listOf("ض", "ظ")
            "س" -> listOf("س", "ش")
            "a" -> listOf("á", "à", "â", "ä")
            "e" -> listOf("é", "è", "ê", "ë")
            "i" -> listOf("í", "ì", "î", "ï")
            "o" -> listOf("ó", "ò", "ô", "ö")
            "u" -> listOf("ú", "ù", "û", "ü")
            else -> listOf(key)
        }

        AlertDialog.Builder(this)
            .setTitle("اختر الرمز")
            .setItems(alternatives.toTypedArray()) { _, which ->
                currentInputConnection?.commitText(
                    alternatives[which], 1
                )
            }
            .show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        tone?.release()
        tone = null
        super.onDestroy()
    }
}
