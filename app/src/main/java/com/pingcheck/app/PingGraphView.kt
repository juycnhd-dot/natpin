package com.pingcheck.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

class PingGraphView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val values = ArrayList<Long?>()
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E6BFF"); strokeWidth = 5f; style = Paint.Style.STROKE
    }
    private val lost = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF4D4D") }

    fun add(v: Long?) { values.add(v); if (values.size > 60) values.removeAt(0); invalidate() }
    fun clear() { values.clear(); invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return
        val pad = 24f
        val w = width - pad * 2; val h = height - pad * 2
        val max = (values.filterNotNull().maxOrNull() ?: 100L).coerceAtLeast(50L).toFloat()
        val step = w / 59f
        val path = Path(); var started = false
        values.forEachIndexed { i, v ->
            val x = pad + i * step
            if (v == null) { canvas.drawCircle(x, pad + h, 6f, lost); started = false; return@forEachIndexed }
            val y = pad + h - (v / max) * h
            if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
        }
        canvas.drawPath(path, line)
    }
}
