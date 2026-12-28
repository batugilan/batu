package com.example.fransizcagunluk

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class MainActivity : Activity() {
    private val turkish = Locale("tr", "TR")

    private fun daysSinceStart(): Int {
        val start = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, 11, 20, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = Calendar.getInstance()
        val today = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ((today.timeInMillis - start.timeInMillis) / 86_400_000L).toInt().coerceAtLeast(0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val words = FrenchWordWidget.loadWords(this)
        val density = resources.displayMetrics.density
        val pad = (24 * density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#183D31"))
            setPadding(pad, pad, pad, pad)
        }

        val kicker = TextView(this).apply {
            text = "LE MOT DU JOUR"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#B9D8C5"))
        }

        val levelView = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.parseColor("#D7E8DE"))
            setPadding(0, (6 * density).toInt(), 0, 0)
        }

        val wordView = TextView(this).apply {
            textSize = 36f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FFFFFF"))
            setPadding(0, (8 * density).toInt(), 0, 0)
        }

        val meaningView = TextView(this).apply {
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#BCE8C9"))
            setPadding(0, (4 * density).toInt(), 0, 0)
        }

        val exampleView = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#F3F8F5"))
            setPadding(0, (16 * density).toInt(), 0, 0)
        }

        val translationView = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#D8E2DC"))
            setPadding(0, (4 * density).toInt(), 0, (24 * density).toInt())
        }

        fun renderCurrent() {
            if (words.isEmpty()) return
            val offset = FrenchWordWidget.getOffset(this)
            val idx = ((daysSinceStart() + offset) % words.size + words.size) % words.size
            val w = words[idx]
            levelView.text = "${w.level} · ${w.type.uppercase(turkish)} · ${idx + 1} / ${words.size}"
            wordView.text = w.fr
            meaningView.text = w.tr
            exampleView.text = w.example
            translationView.text = w.translation
        }

        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, (16 * density).toInt())
        }

        fun makeNavButton(label: String, onClick: () -> Unit): Button {
            return Button(this).apply {
                text = label
                isAllCaps = false
                setTextColor(Color.parseColor("#F0F7F3"))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#1FFFFFFF"))
                    cornerRadius = 12 * density
                }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins((4 * density).toInt(), 0, (4 * density).toInt(), 0)
                }
                setOnClickListener {
                    onClick()
                    FrenchWordWidget.updateAllWidgets(this@MainActivity)
                    renderCurrent()
                }
            }
        }

        navRow.addView(makeNavButton("Önceki") {
            FrenchWordWidget.setOffset(this, FrenchWordWidget.getOffset(this) - 1)
        })
        navRow.addView(makeNavButton("Bugün") {
            FrenchWordWidget.setOffset(this, 0)
        })
        navRow.addView(makeNavButton("Sonraki") {
            FrenchWordWidget.setOffset(this, FrenchWordWidget.getOffset(this) + 1)
        })

        val pinButton = Button(this).apply {
            text = getString(R.string.btn_add_widget)
            isAllCaps = false
            setTextColor(Color.parseColor("#183D31"))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#BCE8C9"))
                cornerRadius = 14 * density
            }
            setPadding(pad, (12 * density).toInt(), pad, (12 * density).toInt())
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val manager = AppWidgetManager.getInstance(this@MainActivity)
                    val provider = ComponentName(this@MainActivity, FrenchWordWidget::class.java)
                    if (manager.isRequestPinAppWidgetSupported) {
                        manager.requestPinAppWidget(provider, null, null)
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Ana ekrana basılı tutup Widget'lar menüsünden ekleyin.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Ana ekrana basılı tutup Widget'lar menüsünden ekleyin.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        root.addView(kicker)
        root.addView(levelView)
        root.addView(wordView)
        root.addView(meaningView)
        root.addView(exampleView)
        root.addView(translationView)
        root.addView(navRow)
        root.addView(pinButton)

        setContentView(root)
        renderCurrent()
    }
}
