package com.abusegpt.duraklord

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var overlay: OverlayView
    private lateinit var params: WindowManager.LayoutParams

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1, buildNotification())

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        overlay = OverlayView(this)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 32; y = 200
        }

        overlay.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { v.tag = Pair(e.rawX - params.x, e.rawY - params.y); false }
                MotionEvent.ACTION_MOVE -> {
                    val t = v.tag as? Pair<Float, Float> ?: return@setOnTouchListener false
                    params.x = (e.rawX - t.first).toInt()
                    params.y = (e.rawY - t.second).toInt()
                    wm.updateViewLayout(v, params)
                    true
                }
                else -> false
            }
        }

        wm.addView(overlay, params)
    }

    private fun buildNotification(): Notification {
        val ch = NotificationChannel(
            "dl_overlay", "DurakLord", NotificationManager.IMPORTANCE_LOW
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(ch)

        return NotificationCompat.Builder(this, "dl_overlay")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("DurakLord")
            .setContentText("Оверлей активен")
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::wm.isInitialized && ::overlay.isInitialized) {
            try { wm.removeView(overlay) } catch (_: Exception) {}
        }
    }
}
