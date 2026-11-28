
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
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView

class MainActivity : Activity() {

    private val red = Color.rgb(115, 10, 25)
    private val redLight = Color.rgb(155, 18, 38)
    private val dark = Color.rgb(25, 16, 20)
    private val black = Color.rgb(8, 8, 10)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("aboud_key_settings", Context.MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout

    private val tones = listOf(
        "نقرة إلكترونية",
        "نبضة ناعمة",
        "صوت تأكيد",
        "نغمة آركيد",
        "نقرة معدنية"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun panelBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setColor(dark)
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), red)
        }
    }

    private fun buildScreen() {

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(black)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }

        val title = TextView(this).apply {
            text = "👑 كيبورد أبوخلف الشرابي"
            textSize = 25f
            setTextColor(redLight)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }

        val subtitle = TextView(this).apply {
            text = "أناقة الكتابة تبدأ من هنا"
            textSize = 17f
            setTextColor(white)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        addSpace(25)

        addSection("إعداد لوحة المفاتيح")

        addActionButton("تفعيل لوحة المفاتيح") {
            startActivity(
                Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            )
        }

        addActionButton("اختيار لوحة المفاتيح") {
            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager

            manager.showInputMethodPicker()
        }

        addSpace(20)

        addSection("إعدادات الصوت")

        addActionButton(soundLabel()) {
            val enabled = !prefs.getBoolean("sound", true)

            prefs.edit()
                .putBoolean("sound", enabled)
                .apply()

            buildScreen()
        }

        addText("نوع نغمة المفاتيح")

        addActionButton(toneLabel()) {
            val current = prefs.getInt("sound_style", 0)
                .coerceIn(0, tones.lastIndex)

            val next = (current + 1) % tones.size

            prefs.edit()
                .putInt("sound_style", next)
                .apply()

            buildScreen()
        }

        addSpace(20)

        addSection("حول التطبيق")

        addText("كيبورد أبوخلف الشرابي")
        addText("Premium Android Keyboard")
        addText("الإصدار التجريبي 1.0")

        addSpace(20)

        val footer = TextView(this).apply {
            text = "صُنع ليكون مختلفاً ❤️"
            textSize = 14f
            setTextColor(redLight)
            gravity = Gravity.CENTER
        }

        root.addView(footer)

        setContentView(scroll)
    }

    private fun soundLabel(): String {
        return if (prefs.getBoolean("sound", true)) {
            "الصوت: تشغيل 🔊"
        } else {
            "الصوت: إيقاف 🔇"
        }
    }

    private fun toneLabel(): String {
        val index = prefs.getInt("sound_style", 0)
            .coerceIn(0, tones.lastIndex)

        return "🎵 النغمة الحالية: ${tones[index]}  ↻"
    }

    private fun addActionButton(
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(white)
            background = panelBackground()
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
                setMargins(0, dp(6), 0, dp(6))
            }
        )
    }

    private fun addSection(label: String) {
        val text = TextView(this).apply {
            this.text = label
            textSize = 19f
            setTextColor(redLight)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }

        root.addView(text)
    }

    private fun addText(label: String) {
        val text = TextView(this).apply {
            this.text = label
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(4))
        }

        root.addView(text)
    }

    private fun addSpace(value: Int) {
        val space = TextView(this)

        root.addView(
            space,
            LinearLayout.LayoutParams(1, dp(value))
        )
    }
}
