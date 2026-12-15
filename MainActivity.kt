package com.note3.android

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.content.pm.ActivityInfo

class MainActivity : Activity() {
    private lateinit var board: WhiteboardView
    private lateinit var palette: LinearLayout
    private lateinit var subjectTabs: LinearLayout
    private lateinit var toolPanel: LinearLayout
    private var activeSubject = "Physics"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
             View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.rgb(126, 220, 62))
        }
        board = WhiteboardView(this)
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(19, 19, 19))
        }
        left.layoutParams = LinearLayout.LayoutParams(dp(205), -1)
        val title = TextView(this).apply {
            text = "Treasure box"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(4, dp(10), 4, dp(10))
            setBackgroundColor(Color.rgb(8,8,8))
        }
        left.addView(title)
        val topActions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(2, dp(8), 2, dp(8))
        }
        listOf("Subject", "Discipline\ntool", "Tools", "More\nresources").forEach { label ->
            topActions.addView(smallAction(label) {
                showMessage(label.replace("\n", ""))
            }, LinearLayout.LayoutParams(0, dp(62), 1f))
        }
        left.addView(topActions)
        subjectTabs = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf("Chemistry", "Physics", "Math", "English").forEach { subject ->
            val tab = TextView(this).apply {
                text = subject
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(dp(8), dp(10), dp(8), dp(10))
                setBackgroundColor(Color.rgb(29,29,29))
                setOnClickListener { activeSubject = subject; refreshPalette() }
            }
            subjectTabs.addView(tab, LinearLayout.LayoutParams(-1, dp(34)))
        }
        left.addView(subjectTabs)
        val scroll = ScrollView(this)
        palette = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        scroll.addView(palette)
        left.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        refreshPalette()

        val work = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        work.addView(board, LinearLayout.LayoutParams(-1, 0, 1f))
        work.addView(buildBottomBar(), LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(left)
        root.addView(work, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
    }

    private fun buildBottomBar(): View {
        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.rgb(226, 226, 226))
        }
        val actions = listOf("☰" to { showMessage("Menu") },
            "▣" to { showBackgroundDialog() },
            "✎" to { board.setMode(WhiteboardView.Mode.PEN) },
            "⌫" to { board.setMode(WhiteboardView.Mode.ERASER) },
            "◉" to { board.setMode(WhiteboardView.Mode.SELECT) },
            "↶" to { board.undo() },
            "↷" to { board.redo() },
            "＋" to { board.addPage() },
            "‹" to { board.previousPage() },
            "›" to { board.nextPage() })
        actions.forEach { (label, action) ->
            val b = Button(this).apply {
                text = label
                textSize = 18f
                setPadding(0, 0, 0, 0)
                setOnClickListener { action() }
            }
            bar.addView(b, LinearLayout.LayoutParams(0, -1, 1f))
        }
        return bar
    }

    private fun refreshPalette() {
        palette.removeAllViews()
        val items = when (activeSubject) {
            "Physics" -> listOf("Ammeter", "Light bulb", "Power supply", "Power switch", "Voltage meter", "Slide rheostat", "Resultant force")
            "Math" -> listOf("Recognize formula", "Draw function", "Compass", "Calculator", "Ruler", "Set square 30°", "Set square 45°", "Protractor")
            "Chemistry" -> listOf("Atom model", "Molecule model", "Periodic table", "Flask", "Beaker", "Bunsen burner")
            else -> listOf("Writing board", "Text card", "Image", "Browser", "Vocabulary card")
        }
        items.chunked(3).forEach { rowItems ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            rowItems.forEach { item ->
                val tile = TextView(this).apply {
                    text = "▧\n$item"
                    gravity = Gravity.CENTER
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    setPadding(2, dp(8), 2, dp(8))
                    setBackgroundColor(Color.rgb(42, 42, 42))
                    setOnClickListener { onPaletteItem(item) }
                }
                val lp = LinearLayout.LayoutParams(0, dp(82), 1f)
                lp.setMargins(dp(2), dp(2), dp(2), dp(4))
                row.addView(tile, lp)
            }
            palette.addView(row)
        }
    }

    private fun onPaletteItem(item: String) {
        when (item) {
            "Calculator" -> showCalculator()
            "Periodic table" -> showPeriodicTable()
            "Recognize formula" -> showMessage("Formula recognition: write a formula on the board, then use the selection tool.")
            "Draw function" -> showFunctionDialog()
            "Browser" -> showMessage("Browser tool will be added with a safe WebView module.")
            else -> board.addObject(item)
        }
    }

    private fun showCalculator() {
        val input = EditText(this).apply { hint = "Example: (12+8)/4"; inputType = android.text.InputType.TYPE_CLASS_TEXT }
        AlertDialog.Builder(this).setTitle("Calculator").setView(input)
            .setPositiveButton("Calculate") { _, _ ->
                val result = runCatching {
                    val expression = input.text.toString().replace(" ", "")
                    SimpleMath.evaluate(expression)
                }.getOrElse { "Invalid expression" }
                showMessage("Result: $result")
            }.setNegativeButton("Close", null).show()
    }

    private fun showPeriodicTable() {
        val symbols = "H He Li Be B C N O F Ne Na Mg Al Si P S Cl Ar K Ca".split(" ")
        AlertDialog.Builder(this).setTitle("Periodic table – starter set")
            .setItems(symbols.toTypedArray()) { _, which -> board.addObject("Element ${symbols[which]}") }
            .setNegativeButton("Close", null).show()
    }

    private fun showFunctionDialog() {
        val input = EditText(this).apply { hint = "Enter y = 2*x + 1" }
        AlertDialog.Builder(this).setTitle("Draw function").setView(input)
            .setPositiveButton("Plot") { _, _ -> board.addObject("Function: ${input.text}") }
            .setNegativeButton("Cancel", null).show()
    }

    private fun showBackgroundDialog() {
        val names = arrayOf("Green", "White", "Black", "Grid")
        AlertDialog.Builder(this).setTitle("Canvas background").setItems(names) { _, which ->
            board.setBackgroundStyle(which)
        }.show()
    }

    private fun smallAction(label: String, action: () -> Unit): View =
        TextView(this).apply {
            text = "◆\n$label"
            gravity = Gravity.CENTER
            textSize = 10f
            setTextColor(Color.WHITE)
            setOnClickListener { action() }
        }

    private fun showMessage(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
