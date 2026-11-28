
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
import android.widget.SeekBar
import android.net.Uri

class MainActivity : Activity() {

    private val gold = Color.rgb(220, 180, 65)

    private val prefs by lazy {
        getSharedPreferences("aboud_settings", Context.MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout

    private val themes = listOf(
        "black_gold" to "الأسود الذهبي",
        "royal_blue" to "الأزرق الملكي",
        "purple" to "البنفسجي الفاخر",
        "green" to "الأخضر الملكي"
    )

    private var selectedTheme = ""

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

        addActionButton(vibrationLabel()) {
            val enabled = !prefs.getBoolean("vibration", true)
            prefs.edit().putBoolean("vibration", enabled).apply()
            refreshScreen()
        }

        addSpace(15)
        addSection("خلفيات الثيمات")

        themes.forEach { (key, name) ->
            addThemeControls(key, name)
        }

        addSpace(20)
        addSection("حول التطبيق")
        addText("كيبورد أبو خلف الشرابي")
        addText("Premium Android Keyboard")
        addText("الإصدار التجريبي 1.0")

        setContentView(root)
    }

    private fun addThemeControls(key: String, name: String) {

        addText(name)

        addActionButton("اختيار صورة خلفية - $name") {
            selectedTheme = key

            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }

            startActivityForResult(intent, 100)
        }

        val currentAlpha = prefs.getInt("alpha_$key", 100)

        val label = TextView(this).apply {
            text = "شفافية الصورة: $currentAlpha%"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            tag = "alpha_label_$key"
        }

        root.addView(label)

        val seekBar = SeekBar(this).apply {
            max = 100
            progress = currentAlpha
            setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    label.text = "شفافية الصورة: $progress%"
                    if (fromUser) {
                        prefs.edit()
                            .putInt("alpha_$key", progress)
                            .apply()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        root.addView(
            seekBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(45)
            )
        )
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return

            try {
                val flags = data.flags and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or
                     Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

                contentResolver.takePersistableUriPermission(
                    uri,
                    flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                prefs.edit()
                    .putString("image_$selectedTheme", uri.toString())
                    .apply()

                Toast.makeText(
                    this,
                    "تم حفظ صورة الخلفية",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "تعذر حفظ الصورة: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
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
