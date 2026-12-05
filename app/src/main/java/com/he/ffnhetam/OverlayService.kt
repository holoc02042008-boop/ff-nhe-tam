package com.he.ffnhetam

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var crosshair: CrosshairView
    private lateinit var menu: FloatingMenu
    private var crosshairAttached = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1, buildNotification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        crosshair = CrosshairView(this)
        menu = FloatingMenu(
            this,
            crosshair,
            onRaise = { hideCrosshair() },
            onLower = { showCrosshair() }
        )

        attachMenu()
        attachCrosshair()
    }

    private fun crosshairParams(): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun attachCrosshair() {
        if (crosshairAttached) return
        runCatching {
            wm.addView(crosshair, crosshairParams())
            crosshairAttached = true
        }
    }

    private fun hideCrosshair() {
        if (!crosshairAttached) return
        runCatching { wm.removeViewImmediate(crosshair) }
        crosshairAttached = false
    }

    private fun showCrosshair() {
        if (crosshairAttached) return
        attachCrosshair()
    }

    private fun attachMenu() {
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 320
        }
        wm.addView(menu, lp)
    }

    private fun buildNotification(): Notification {
        val ch = "ffnhetam"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(ch, "ff nhe tam", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val icon = android.R.drawable.ic_menu_view
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, ch)
                .setContentTitle("ff nhe tam")
                .setContentText("overlay running")
                .setSmallIcon(icon)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("ff nhe tam")
                .setContentText("overlay running")
                .setSmallIcon(icon)
                .build()
        }
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    override fun onDestroy() {
        super.onDestroy()
        runCatching { if (crosshairAttached) wm.removeView(crosshair) }
        runCatching { wm.removeView(menu) }
    }
}