package com.he.ffnhetam

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class CrosshairView(context: Context) : View(context) {

    @Volatile var isCrosshairEnabled: Boolean = true
    @Volatile var style: Int = STYLE_DOT_RING
    @Volatile var color: Int = Color.argb(230, 0, 255, 128)
    @Volatile var size: Float = 28f
    @Volatile var thickness: Float = 3.5f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = Color.argb(230, 0, 255, 128)
        this.style = Paint.Style.STROKE
        this.strokeWidth = thickness
    }

    override fun onDraw(canvas: Canvas) {
        if (!isCrosshairEnabled) return
        paint.color = color
        paint.strokeWidth = thickness
        val cx = width / 2f
        val cy = height / 2f
        val r = size / 2f
        val gap = thickness * 2.5f

        when (style) {
            STYLE_DOT -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, thickness, paint)
            }
            STYLE_RING -> {
                paint.style = Paint.Style.STROKE
                canvas.drawCircle(cx, cy, r, paint)
            }
            STYLE_CROSS -> {
                paint.style = Paint.Style.STROKE
                canvas.drawLine(cx - r, cy, cx - gap, cy, paint)
                canvas.drawLine(cx + gap, cy, cx + r, cy, paint)
                canvas.drawLine(cx, cy - r, cx, cy - gap, paint)
                canvas.drawLine(cx, cy + gap, cx, cy + r, paint)
            }
            STYLE_DOT_RING -> {
                paint.style = Paint.Style.STROKE
                canvas.drawCircle(cx, cy, r, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, thickness, paint)
            }
        }
    }

    companion object {
        const val STYLE_DOT = 0
        const val STYLE_RING = 1
        const val STYLE_CROSS = 2
        const val STYLE_DOT_RING = 3
    }
}
