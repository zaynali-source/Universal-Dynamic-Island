package dev.udi.overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.provider.Settings
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.material3.MaterialTheme
import dev.udi.MainActivity
import dev.udi.device.DisplayGeometry
import dev.udi.providers.BatteryProvider
import dev.udi.providers.SystemStateProvider
import dev.udi.ui.IslandSurface

class IslandOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var view: ComposeView? = null
    private var battery: BatteryProvider? = null
    private var systemState: SystemStateProvider? = null
    override fun onCreate() {
        super.onCreate()
        startForeground(71, notification())
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        battery = BatteryProvider(this).also { it.start() }
        systemState = SystemStateProvider(this).also { it.start() }
        val compose = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent { MaterialTheme { IslandSurface(onDismiss = { stopSelf() }) } }
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 0
            if (Build.VERSION.SDK_INT >= 30) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        view = compose
        val applyDeviceGeometry = {
            if (compose.isAttachedToWindow) {
                val geometry = DisplayGeometry.from(compose)
                params.x = geometry.horizontalCenterOffsetPx
                params.y = geometry.topInsetPx
                try { wm.updateViewLayout(compose, params) } catch (_: Exception) { }
            }
        }
        compose.setOnApplyWindowInsetsListener { _, insets ->
            val geometry = DisplayGeometry.from(compose, insets)
            params.x = geometry.horizontalCenterOffsetPx
            params.y = geometry.topInsetPx
            try { wm.updateViewLayout(compose, params) } catch (_: Exception) { }
            compose.post { applyDeviceGeometry() }
            insets
        }
        try {
            wm.addView(compose, params)
            compose.post { applyDeviceGeometry() }
        } catch (_: WindowManager.BadTokenException) {
            view = null
            stopSelf()
        } catch (_: SecurityException) {
            view = null
            stopSelf()
        }
    }
    private fun notification(): Notification {
        val channel = "udi_runtime"
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channel, "UDI runtime", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, channel).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Universal Dynamic Island").setContentText("Island overlay is active").setContentIntent(open).setOngoing(true).build()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        view?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        battery?.stop()
        systemState?.stop()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
