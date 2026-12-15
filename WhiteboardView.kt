package com.note3.android

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class WhiteboardView(context: Context) : View(context) {
    enum class Mode { PEN, ERASER, SELECT }
    private data class Stroke(val path: Path, val color: Int, val width: Float, val erase: Boolean = false)
    private data class BoardObject(var x: Float, var y: Float, val label: String)
    private data class Page(val strokes: MutableList<Stroke> = mutableListOf(), val objects: MutableList<BoardObject> = mutableListOf())
    private val pages = mutableListOf(Page())
    private var pageIndex = 0
    private val page get() = pages[pageIndex]
    private val undoStack = ArrayDeque<() -> Unit>()
    private val redoStack = ArrayDeque<() -> Unit>()
    private var mode = Mode.PEN
    private var currentPath: Path? = null
    private var currentColor = Color.RED
    private var strokeWidth = 5f
    private var bgStyle = 0
    private var lastX = 0f
    private var lastY = 0f
    private var selectedObject: BoardObject? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }

    init { isFocusable = true }

    fun setMode(value: Mode) { mode = value; selectedObject = null; invalidate() }
    fun setBackgroundStyle(value: Int) { bgStyle = value; invalidate() }

    fun addObject(label: String) {
        page.objects.add(BoardObject(width * .45f, height * .4f, label))
        invalidate()
    }

    fun addPage() { pages.add(Page()); pageIndex = pages.lastIndex; invalidate() }
    fun nextPage() { if (pageIndex < pages.lastIndex) pageIndex++; invalidate() }
    fun previousPage() { if (pageIndex > 0) pageIndex--; invalidate() }

    fun undo() {
        if (page.strokes.isNotEmpty()) {
            val item = page.strokes.removeAt(page.strokes.lastIndex)
            redoStack.addLast { page.strokes.add(item) }
            invalidate()
        }
    }
    fun redo() {
        if (redoStack.isNotEmpty()) { redoStack.removeLast().invoke(); invalidate() }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(when (bgStyle) { 1 -> Color.WHITE; 2 -> Color.BLACK; else -> Color.rgb(126,220,62) })
        if (bgStyle == 3) drawGrid(canvas)
        page.strokes.forEach { s ->
            paint.color = s.color
            paint.strokeWidth = s.width
            paint.xfermode = if (s.erase) PorterDuffXfermode(PorterDuff.Mode.CLEAR) else null
            canvas.drawPath(s.path, paint)
        }
        paint.xfermode = null
        page.objects.forEach { obj -> drawObject(canvas, obj) }
        currentPath?.let {
            paint.color = currentColor; paint.strokeWidth = strokeWidth; paint.xfermode = null
            canvas.drawPath(it, paint)
        }
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = 13f
        canvas.drawText("Page ${pageIndex + 1}", width - 75f, 22f, paint)
        paint.style = Paint.Style.STROKE
    }

    private fun drawGrid(canvas: Canvas) {
        val p = Paint().apply { color = 0xFFE0E0E0.toInt(); strokeWidth = 1f }
        var x = 0f
        while (x < width) { canvas.drawLine(x, 0f, x, height.toFloat(), p); x += 30f }
        var y = 0f
        while (y < height) { canvas.drawLine(0f, y, width.toFloat(), y, p); y += 30f }
    }

    private fun drawObject(canvas: Canvas, obj: BoardObject) {
        val box = RectF(obj.x, obj.y, obj.x + 120f, obj.y + 62f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF4F4F4.toInt(); style = Paint.Style.FILL }
        canvas.drawRoundRect(box, 8f, 8f, p)
        p.color = Color.DKGRAY; p.style = Paint.Style.STROKE; p.strokeWidth = 2f
        canvas.drawRoundRect(box, 8f, 8f, p)
        p.style = Paint.Style.FILL; p.color = Color.BLACK; p.textSize = 12f
        canvas.drawText(obj.label.take(17), obj.x + 7f, obj.y + 35f, p)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = x; lastY = y
                if (mode == Mode.SELECT) {
                    selectedObject = page.objects.lastOrNull { x in it.x..(it.x + 120f) && y in it.y..(it.y + 62f) }
                } else {
                    currentPath = Path().apply { moveTo(x, y) }
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (mode == Mode.SELECT && selectedObject != null) {
                    selectedObject!!.x += x - lastX; selectedObject!!.y += y - lastY
                } else {
                    currentPath?.quadTo(lastX, lastY, (x + lastX) / 2f, (y + lastY) / 2f)
                }
                lastX = x; lastY = y; invalidate(); return true
            }
            MotionEvent.ACTION_UP -> {
                currentPath?.let { path ->
                    val erase = mode == Mode.ERASER
                    page.strokes.add(Stroke(path, if (erase) Color.TRANSPARENT else currentColor, if (erase) 28f else strokeWidth, erase))
                }
                currentPath = null; selectedObject = null; invalidate(); return true
            }
        }
        return true
    }
}
