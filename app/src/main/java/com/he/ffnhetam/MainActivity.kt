package com.he.ffnhetam

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val statusText = findViewById<TextView>(R.id.statusText)
        val btnOverlay = findViewById<Button>(R.id.btnOverlay)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)

        refreshStatus(statusText)

        btnOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            } else {
                statusText.text = "overlay: granted"
            }
        }

        btnStart.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                statusText.text = "need overlay permission first"
                return@setOnClickListener
            }
            ContextCompat.startForegroundService(
                this,
                Intent(this, OverlayService::class.java)
            )
            statusText.text = "started"
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
            statusText.text = "stopped"
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus(findViewById(R.id.statusText))
    }

    private fun refreshStatus(tv: TextView) {
        val granted = Settings.canDrawOverlays(this)
        tv.text = if (granted) "overlay: granted" else "overlay: not granted"
    }
}