package com.cart3r.standoff

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import kotlin.math.roundToInt

class FloatingPanelService : Service() {
    private lateinit var windowManager: WindowManager
    private var panelView: ComposeView? = null
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 160
        }

        panelView = ComposeView(this).apply {
            setContent { FloatingPanel(onClose = { stopSelf() }) }
        }
        windowManager.addView(panelView, params)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int =
        START_NOT_STICKY

    override fun onDestroy() {
        panelView?.let {
            if (it.isAttachedToWindow) windowManager.removeView(it)
        }
        panelView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Floating companion panel",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CART3R floating panel")
            .setContentText("Companion panel is active")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()

    companion object {
        private const val CHANNEL_ID = "cart3r_overlay"
        private const val NOTIFICATION_ID = 3102
    }

    @Composable
    private fun FloatingPanel(onClose: () -> Unit) {
        var expanded by remember { mutableStateOf(true) }
        val red = Color(0xFFFF3434)
        val dark = Color(0xFF160B0B)

        Column(
            Modifier
                .width(230.dp)
                .background(dark, RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        params.x = (params.x + dragAmount.x).roundToInt()
                        params.y = (params.y + dragAmount.y).roundToInt()
                        panelView?.let { windowManager.updateViewLayout(it, params) }
                    }
                }
                .padding(12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("CART3R PANEL", color = red, style = MaterialTheme.typography.titleSmall)
                Row {
                    TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(4.dp)) {
                        Text(if (expanded) "−" else "+", color = Color.White)
                    }
                    TextButton(onClick = onClose, contentPadding = PaddingValues(4.dp)) {
                        Text("×", color = red)
                    }
                }
            }
            if (expanded) {
                HorizontalDivider(color = Color(0xFF552222))
                Spacer(Modifier.height(8.dp))
                PanelItem("AIM PRACTICE", "Open the standalone practice tool")
                PanelItem("CROSSHAIR", "Reticle preview and customization")
                PanelItem("SENSITIVITY", "Personal settings notes")
                PanelItem("LOADOUTS", "Saved equipment presets")
                Spacer(Modifier.height(6.dp))
                Text(
                    "Companion only • no gameplay automation",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }

    @Composable
    private fun PanelItem(title: String, subtitle: String) {
        Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.labelLarge)
            Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
    }
}
