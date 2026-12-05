package com.example.so2esp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

class RadarView(context: Context) : View(context) {
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x665F3B80; style = Paint.Style.STROKE; strokeWidth = 2f }
    private val box = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF75FFB0.toInt(); style = Paint.Style.STROKE; strokeWidth = 4f }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF75FFB0.toInt(); textSize = 25f; typeface = android.graphics.Typeface.DEFAULT_BOLD }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val radius = minOf(w, h) * 0.38f
        canvas.drawCircle(cx, cy, radius, grid)
        canvas.drawCircle(cx, cy, radius * 0.66f, grid)
        canvas.drawCircle(cx, cy, radius * 0.33f, grid)
        canvas.drawLine(cx - radius, cy, cx + radius, cy, grid)
        canvas.drawLine(cx, cy - radius, cx, cy + radius, grid)
        canvas.drawText("SIMULATED TARGETS", 18f, 30f, text)
        val positions = listOf(0.30f to 0.32f, 0.62f to 0.48f, 0.45f to 0.72f)
        positions.forEachIndexed { index, p ->
            val x = w * p.first; val y = h * p.second
            val rect = RectF(x - 34f, y - 58f, x + 34f, y + 58f)
            canvas.drawRect(rect, box)
            canvas.drawText("BOT ${index + 1}", rect.left - 4f, rect.top - 10f, text)
        }
    }
}
