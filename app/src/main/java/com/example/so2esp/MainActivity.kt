package com.example.so2esp

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var enabled = false
    private lateinit var status: TextView
    private lateinit var toggle: Button
    private lateinit var radar: RadarView
    private val purple = Color.rgb(167, 91, 255)
    private val bg = Color.rgb(12, 10, 19)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        createNotificationChannel()
        buildScreen()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 34, 24, 24)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(25, 13, 39), bg, Color.rgb(8, 8, 13)))
        }
        val title = TextView(this).apply {
            text = "SO2  ESP"
            textSize = 32f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "TACTICAL DEMO  •  SAFE SIMULATION"
            textSize = 11f
            setTextColor(purple)
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        status = TextView(this).apply {
            text = "●  ESP DISABLED"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 18)
        }
        radar = RadarView(this).apply { alpha = 0.45f }
        toggle = Button(this).apply {
            text = "ENABLE ESP"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(purple, 18)
            setPadding(20, 14, 20, 14)
            setOnClickListener { setEnabled(!enabled) }
        }
        val note = TextView(this).apply {
            text = "Демонстрационные боксы и радар.\nНе подключается к Standoff 2 и не показывает реальных игроков."
            textSize = 12f
            setTextColor(Color.rgb(166, 158, 179))
            gravity = Gravity.CENTER
            setPadding(12, 20, 12, 0)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        root.addView(radar, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })
        root.addView(note, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun setEnabled(value: Boolean) {
        enabled = value
        status.text = if (enabled) "●  ESP ACTIVATED (DEMO)" else "●  ESP DISABLED"
        status.setTextColor(if (enabled) Color.rgb(105, 255, 160) else Color.LTGRAY)
        toggle.text = if (enabled) "DISABLE ESP" else "ENABLE ESP"
        toggle.background = rounded(if (enabled) Color.rgb(92, 48, 132) else purple, 18)
        radar.alpha = if (enabled) 1f else 0.45f
        radar.invalidate()
        if (enabled) {
            showNotification()
            Toast.makeText(this, "ESP ACTIVATED — DEMO MODE", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("esp_demo", "SO2 ESP demo", NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun showNotification() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            android.app.Notification.Builder(this, "esp_demo")
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SO2 ESP")
            .setContentText("ESP ACTIVATED — демонстрационный режим")
            .setAutoCancel(true)
            .build()
        getSystemService(Context.NOTIFICATION_SERVICE).let { it as NotificationManager }.notify(1, notification)
    }
}
