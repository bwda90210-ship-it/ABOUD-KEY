
package com.abouddevelopment.aboudkey

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.graphics.Color
import android.graphics.Typeface
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val gold = Color.rgb(220, 180, 65)
    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        buildScreen()
    }

    private fun buildScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.rgb(12, 12, 15))
        }

        val title = TextView(this).apply {
            text = "ABOUD KEY 👑"
            textSize = 32f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "كل كلمة لها أناقة"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        addSpace(25)

        addActionButton("تفعيل لوحة المفاتيح") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        addActionButton("اختيار ABOUD KEY") {

            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager

            manager.showInputMethodPicker()
        }

        addSpace(20)

        addSection("إعدادات الكتابة")

        addActionButton(soundLabel()) {
            val enabled = !prefs.getBoolean("sound", true)
            prefs.edit().putBoolean("sound", enabled).apply()
            refreshScreen()
        }

        addActionButton(vibrationLabel()) {
            val enabled = !prefs.getBoolean("vibration", true)
            prefs.edit().putBoolean("vibration", enabled).apply()
            refreshScreen()
        }

        addSpace(20)

        addSection("حول التطبيق")

        addText("ABOUD KEY")
        addText("Premium Android Keyboard")
        addText("الإصدار التجريبي 1.0")

        setContentView(root)
    }

    private fun soundLabel(): String {
        return if (prefs.getBoolean("sound", true)) {
            "الصوت: تشغيل 🔊"
        } else {
            "الصوت: إيقاف 🔇"
        }
    }

    private fun vibrationLabel(): String {
        return if (prefs.getBoolean("vibration", true)) {
            "الاهتزاز: تشغيل"
        } else {
            "الاهتزاز: إيقاف"
        }
    }

    private fun refreshScreen() {
        buildScreen()
    }

    private fun addActionButton(
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 16f
            setTextColor(Color.BLACK)
            setBackgroundColor(gold)
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setOnClickListener { action() }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(55)
            ).apply {
                setMargins(0, dp(7), 0, dp(7))
            }
        )
    }

    private fun addSection(label: String) {

        val text = TextView(this).apply {
            this.text = label
            textSize = 19f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        root.addView(text)
    }

    private fun addText(label: String) {

        val text = TextView(this).apply {
            this.text = label
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        root.addView(text)
    }

    private fun addSpace(value: Int) {

        val space = TextView(this)
        root.addView(space, LinearLayout.LayoutParams(1, dp(value)))
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
