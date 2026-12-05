package com.he.ffnhetam

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class FloatingMenu(
    private val ctx: Context,
    private val crosshair: CrosshairView,
    private val onRaise: () -> Unit = {},
    private val onLower: () -> Unit = {}
) : View(ctx) {

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(230, 20, 20, 26)
        style = Paint.Style.FILL
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 0, 255, 128)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 42f
        textAlign = Paint.Align.CENTER
    }

    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false
    private var raised = false
    private val dragThreshold = 18f
    private var longPress: Runnable? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(150, 150)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = width / 2f - 6f
        canvas.drawCircle(cx, cy, r, circlePaint)
        canvas.drawCircle(cx, cy, r, ringPaint)
        canvas.drawText(if (crosshair.isCrosshairEnabled) "O" else ".", cx, cy + 14f, textPaint)
    }

    private fun screenBounds(): Rect {
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Rect(wm.maximumWindowMetrics.bounds)
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            Rect(0, 0, dm.widthPixels, dm.heightPixels)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val lp = layoutParams as WindowManager.LayoutParams
        val bounds = screenBounds()

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                startX = lp.x
                startY = lp.y
                dragging = false
                longPress = Runnable {
                    crosshair.style = (crosshair.style + 1) % 4
                    crosshair.postInvalidate()
                    performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                }.also { postDelayed(it, 420L) }
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - downX
                val dy = event.rawY - downY
                if (!dragging && dx * dx + dy * dy > dragThreshold * dragThreshold) {
                    dragging = true
                    longPress?.let { removeCallbacks(it) }
                }
                if (dragging) {
                    if (!raised) {
                        raised = true
                        onRaise()
                    }
                    lp.x = (startX + dx.toInt()).coerceIn(0, bounds.width() - width)
                    lp.y = (startY + dy.toInt()).coerceIn(0, bounds.height() - height)
                    (ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
                        .updateViewLayout(this, lp)
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                longPress?.let { removeCallbacks(it) }
                if (dragging) {
                    if (raised) {
                        raised = false
                        onLower()
                    }
                } else {
                    crosshair.isCrosshairEnabled = !crosshair.isCrosshairEnabled
                    crosshair.postInvalidate()
                    performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                    invalidate()
                }
                dragging = false
            }
        }
        return true
    }
}
