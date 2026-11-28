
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
import android.content.Intent

class AboudKeyboardService : InputMethodService() {

    private var isArabic = true
    private var isNumbers = false
    private var isShift = false

    private val gold = Color.rgb(220, 180, 65)
    private val keyboardBackground = Color.rgb(12, 12, 15)
    private val keyColor = Color.rgb(34, 34, 40)

    private var tone: ToneGenerator? = null

    private val emojis = listOf(
        "😀","😂","🥰","😍","😎","😭","😊","😉",
        "❤️","💔","💕","💖","🔥","✨","🌹","👑",
        "👍","👏","🙏","🤝","💪","🎉","⭐","💯",
        "😴","🤔","😢","😡","🤣","🥳","💙","🖤"
    )

    private val flags = listOf(
        "🇸🇾","🇵🇸","🇧🇬","🇸🇦","🇦🇪","🇪🇬",
        "🇯🇴","🇱🇧","🇮🇶","🇰🇼","🇶🇦","🇴🇲",
        "🇧🇭","🇲🇦","🇩🇿","🇹🇳","🇹🇷","🇮🇶",
        "🇫🇷","🇩🇪","🇬🇧","🇺🇸","🇨🇦","🇷🇺",
        "🇮🇹","🇪🇸","🇧🇷","🇯🇵","🇨🇳","🇮🇳"
    )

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

        addTool(toolbar, "😀") { showEmojiPanel() }
        addTool(toolbar, "🌍") { showFlagsPanel() }
        addTool(toolbar, "🎙") { mediaMessage("الإدخال الصوتي يحتاج إلى تكامل إضافي") }
        addTool(toolbar, "🖼") { mediaMessage("اختيار الصور يحتاج إلى تكامل مع التطبيق المضيف") }
        addTool(toolbar, "🎬") { mediaMessage("إرفاق الفيديو يحتاج إلى تكامل مع التطبيق المضيف") }
        addTool(toolbar, "📁") { mediaMessage("إرفاق الملفات يحتاج إلى تكامل مع التطبيق المضيف") }
        addTool(toolbar, "⚙") { openSettings() }

        root.addView(toolbar)

        // الرموز السريعة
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
            addRow(root, listOf("SHIFT","z","x","c","v","b","n","m","⌫"))
        }

        // الصف السفلي
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val bottomKeys = listOf("🌐", "?123", ",", "مسافة", ".", "↵")

        bottomKeys.forEach { key ->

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

    private fun addTool(
        row: LinearLayout,
        label: String,
        action: () -> Unit
    ) {

        val button = makeButton(label, 17f)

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

        val prefs = getSharedPreferences("aboud_settings", MODE_PRIVATE)

        if (prefs.getBoolean("sound", true)) {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
        }

        if (prefs.getBoolean("vibration", true)) {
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
                isShift = false
                setInputView(createKeyboard())
            }

            "?123" -> {
                isNumbers = !isNumbers
                setInputView(createKeyboard())
            }

            "مسافة" -> connection.commitText(" ", 1)

            "⌫" -> connection.deleteSurroundingText(1, 0)

            "↵" -> connection.commitText("\n", 1)

            "SHIFT" -> {
                isShift = !isShift
                setInputView(createKeyboard())
            }

            "," -> connection.commitText(",", 1)

            "." -> connection.commitText(".", 1)

            else -> {
                val output = if (isShift && !isArabic) {
                    key.uppercase()
                } else {
                    key
                }

                connection.commitText(output, 1)
            }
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
            "ت" -> listOf("ة", "ت")
            "ن" -> listOf("ن", "ں")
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

    private fun showEmojiPanel() {

        AlertDialog.Builder(this)
            .setTitle("إيموجي ABOUD KEY")
            .setItems(emojis.toTypedArray()) { _, which ->

                currentInputConnection?.commitText(
                    emojis[which], 1
                )
            }
            .show()
    }

    private fun showFlagsPanel() {

        AlertDialog.Builder(this)
            .setTitle("أعلام الدول")
            .setItems(flags.toTypedArray()) { _, which ->

                currentInputConnection?.commitText(
                    flags[which], 1
                )
            }
            .show()
    }

    private fun openSettings() {

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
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

        super.onDestroy()
    }
}
