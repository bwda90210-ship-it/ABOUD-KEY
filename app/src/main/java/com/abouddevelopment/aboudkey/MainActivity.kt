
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
import android.widget.SeekBar

class MainActivity : Activity() {

    private val gold = Color.rgb(220, 180, 65)

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout

    private val tones = listOf(
        "classic" to "النغمة الكلاسيكية",
        "soft" to "النغمة الناعمة",
        "mechanical" to "النغمة الميكانيكية",
        "digital" to "النغمة الرقمية",
        "bell" to "نغمة الجرس"
    )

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
            text = "كيبورد أبو خلف الشرابي 👑"
            textSize = 25f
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

        addSpace(20)

        addActionButton("تفعيل لوحة المفاتيح") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        addActionButton("اختيار لوحة المفاتيح") {
            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager
            manager.showInputMethodPicker()
        }

        addSpace(15)
        addSection("إعدادات الكتابة")

        addActionButton(soundLabel()) {
            val enabled = !prefs.getBoolean("sound", true)
            prefs.edit().putBoolean("sound", enabled).apply()
            refreshScreen()
        }

        addText("مستوى صوت المفاتيح")

        val currentVolume = prefs.getInt("sound_volume", 70)

        val volumeLabel = TextView(this).apply {
            text = "$currentVolume%"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(volumeLabel)

        val volumeBar = SeekBar(this).apply {
            max = 100
            progress = currentVolume

            setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    volumeLabel.text = "$progress%"
                    if (fromUser) {
                        prefs.edit()
                            .putInt("sound_volume", progress)
                            .apply()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        root.addView(
            volumeBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        addSpace(10)

        addText("نوع نغمة المفاتيح")

        addActionButton(toneLabel()) {
            val current = prefs.getString("sound_tone", "classic")
            val currentIndex = tones.indexOfFirst { it.first == current }
                .let { if (it < 0) 0 else it }

            val nextIndex = (currentIndex + 1) % tones.size

            prefs.edit()
                .putString("sound_tone", tones[nextIndex].first)
                .apply()

            refreshScreen()
        }

        addSpace(10)

        addActionButton(vibrationLabel()) {
            val enabled = !prefs.getBoolean("vibration", true)
            prefs.edit().putBoolean("vibration", enabled).apply()
            refreshScreen()
        }

        addSpace(20)
        addSection("حول التطبيق")
        addText("كيبورد أبو خلف الشرابي")
        addText("Premium Android Keyboard")
        addText("الإصدار التجريبي 1.0")

        setContentView(root)
    }

    private fun soundLabel(): String {
        return if (prefs.getBoolean("sound", true))
            "الصوت: تشغيل 🔊"
        else
            "الصوت: إيقاف 🔇"
    }

    private fun vibrationLabel(): String {
        return if (prefs.getBoolean("vibration", true))
            "الاهتزاز: تشغيل"
        else
            "الاهتزاز: إيقاف"
    }

    private fun toneLabel(): String {
        val selected = prefs.getString("sound_tone", "classic")
        return tones.firstOrNull { it.first == selected }?.second
            ?: "النغمة الكلاسيكية"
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
            textSize = 15f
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
                setMargins(0, dp(6), 0, dp(6))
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
