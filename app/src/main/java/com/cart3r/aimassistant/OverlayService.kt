package com.cart3r.aimassistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams
    private var sensitivity = 50
    private var timerStart = 0L
    private var timerText: TextView? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(17, buildNotification())
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun buildNotification(): Notification {
        val channelId = "cart3r_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Panneau flottant", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("Cart3r Aim Assistant")
                .setContentText("Le panneau flottant est actif")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setOngoing(true).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("Cart3r Aim Assistant")
                .setContentText("Le panneau flottant est actif")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setOngoing(true).build()
        }
    }

    private fun showPanel() {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(25, 10, 14))
        }
        val header = TextView(this).apply {
            text = "CART3R • ASSISTANT  ⠿"
            textSize = 14f
            setTextColor(Color.rgb(255, 75, 96))
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(header)
        val info = TextView(this).apply {
            text = "Réglage manuel de sensibilité"
            textSize = 12f
            setTextColor(Color.WHITE)
        }
        root.addView(info)
        val value = TextView(this).apply {
            text = "Valeur conseillée : $sensitivity / 100"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }
        root.addView(value)
        val seek = SeekBar(this).apply {
            max = 100
            progress = sensitivity
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    sensitivity = progress
                    value.text = "Valeur conseillée : $sensitivity / 100"
                    getSharedPreferences("settings", MODE_PRIVATE).edit().putInt("sensitivity", sensitivity).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(seek)
        timerText = TextView(this).apply {
            text = "Minuteur de concentration : prêt"
            textSize = 11f
            setTextColor(Color.LTGRAY)
        }
        root.addView(timerText)
        val timer = Button(this).apply {
            text = "Démarrer / arrêter le minuteur"
            setOnClickListener {
                if (timerStart == 0L) {
                    timerStart = System.currentTimeMillis()
                    timerText?.text = "Minuteur lancé • appuie pour terminer"
                } else {
                    val seconds = (System.currentTimeMillis() - timerStart) / 1000
                    timerStart = 0L
                    timerText?.text = "Session : ${seconds}s"
                }
            }
        }
        root.addView(timer)
        val close = Button(this).apply {
            text = "Fermer le panneau"
            setOnClickListener { stopSelf() }
        }
        root.addView(close)

        params = WindowManager.LayoutParams(
            dp(250), WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(100)
        }

        // Déplacement du panneau uniquement via son en-tête : aucune interaction avec le jeu.
        header.setOnTouchListener(object : View.OnTouchListener {
            var initialX = 0
            var initialY = 0
            var touchX = 0f
            var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX - (event.rawX - touchX).toInt()
                        params.y = initialY + (event.rawY - touchY).toInt()
                        windowManager.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })
        panel = root
        windowManager.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        panel = null
        stopForeground(true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
