package com.picoc

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(28, 29, 48)
    private val panel = Color.rgb(40, 42, 66)
    private val ink = Color.rgb(245, 239, 220)
    private val pink = Color.rgb(255, 119, 168)
    private lateinit var body: LinearLayout
    private lateinit var editor: EditText
    private lateinit var status: TextView
    private var current = "CODE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
    }

    private fun label(text: String, size: Float = 14f, color: Int = ink): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(10, 8, 10, 8)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(label("▦ PICO-8", 18f, pink), LinearLayout.LayoutParams(0, 42, 1f))
            addView(label("PicoC_  v0.1", 12f, ink))
        }
        root.addView(header)
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(panel)
        }
        listOf("CODE", "SPRITE", "MAP", "SFX", "MUSIC", "PLAYER").forEach { tab ->
            val t = label(tab, 11f, if (tab == current) pink else ink).apply {
                gravity = Gravity.CENTER
                setPadding(7, 12, 7, 12)
                setOnClickListener { current = tab; showTab(tab); refreshTabs(tabs) }
            }
            tabs.addView(t, LinearLayout.LayoutParams(0, 42, 1f))
        }
        root.addView(tabs)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 8)
        }
        root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))
        status = label("PICO-8 CONSOLE  > ready", 11f, pink)
        root.addView(status, LinearLayout.LayoutParams(-1, 38))
        setContentView(root)
        showTab(current)
    }

    private fun refreshTabs(tabs: LinearLayout) {
        for (i in 0 until tabs.childCount) {
            val v = tabs.getChildAt(i) as TextView
            v.setTextColor(if (v.text.toString() == current) pink else ink)
        }
    }

    private fun showTab(tab: String) {
        body.removeAllViews()
        when (tab) {
            "CODE" -> {
                editor = EditText(this).apply {
                    setText("-- PicoC_\nfunction _init()\nend\n\nfunction _update()\nend\n\nfunction _draw()\n  cls()\n  print(\"hello pico!\", 40, 60)\nend")
                    setTextColor(ink)
                    setHintTextColor(Color.GRAY)
                    textSize = 14f
                    typeface = Typeface.MONOSPACE
                    gravity = Gravity.TOP or Gravity.START
                    setPadding(12, 12, 12, 12)
                    setBackgroundColor(Color.rgb(20, 21, 37))
                    isSingleLine = false
                    showSoftInputOnFocus = true
                }
                body.addView(editor, LinearLayout.LayoutParams(-1, 0, 1f))
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                val keyboard = Button(this).apply {
                    text = "KEYBOARD"
                    setOnClickListener {
                        editor.requestFocus()
                        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                            .showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT)
                    }
                }
                val run = Button(this).apply {
                    text = "RUN"
                    setOnClickListener { status.text = "PICO-8 CONSOLE  > runtime not connected yet" }
                }
                row.addView(keyboard, LinearLayout.LayoutParams(0, 48, 1f))
                row.addView(run, LinearLayout.LayoutParams(0, 48, 1f))
                body.addView(row)
            }
            "PLAYER" -> {
                val screen = TextView(this).apply {
                    text = "PICO-8 PLAYER\n\n\n      ░░░░░░░░\n      ░  🙂  ░\n      ░░░░░░░░\n\n  Player runtime is not connected."
                    gravity = Gravity.CENTER
                    textSize = 15f
                    typeface = Typeface.MONOSPACE
                    setTextColor(ink)
                    setBackgroundColor(Color.rgb(20, 21, 37))
                }
                body.addView(screen, LinearLayout.LayoutParams(-1, -1))
            }
            else -> {
                body.addView(label("$tab workspace\n\nThis editor panel is a UI placeholder in v0.1.", 14f),
                    LinearLayout.LayoutParams(-1, -1))
            }
        }
    }
}
