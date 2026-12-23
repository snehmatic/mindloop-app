package com.snehmatic.mindloop.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.snehmatic.mindloop.MainActivity
import com.snehmatic.mindloop.R
import com.snehmatic.mindloop.core.FocusItem
import com.snehmatic.mindloop.core.MindloopBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Foreground Service keeping the active Focus Timer visible on the lock screen
 * and notification shade with one-tap Pause / Resume / Stop actions.
 */
class FocusTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                val id = intent.getLongExtra(EXTRA_SESSION_ID, 0L)
                if (id > 0L) {
                    scope.launch {
                        MindloopBridge.pauseFocus(id)
                        MindloopBridge.emitToast("Focus paused")
                        syncFromCore()
                    }
                }
            }
            ACTION_RESUME -> {
                val id = intent.getLongExtra(EXTRA_SESSION_ID, 0L)
                if (id > 0L) {
                    scope.launch {
                        MindloopBridge.resumeFocus(id)
                        MindloopBridge.emitToast("Focus resumed")
                        syncFromCore()
                    }
                }
            }
            ACTION_STOP -> {
                val id = intent.getLongExtra(EXTRA_SESSION_ID, 0L)
                if (id > 0L) {
                    scope.launch {
                        MindloopBridge.stopFocus(id)
                        stopTimerForeground()
                    }
                } else {
                    stopTimerForeground()
                }
            }
            else -> syncFromCore()
        }
        return START_STICKY
    }

    private fun syncFromCore() {
        tickJob?.cancel()
        tickJob = scope.launch {
            val session = MindloopBridge.getActiveFocus().getOrNull()
            if (session == null) {
                stopTimerForeground()
                return@launch
            }
            promoteToForeground(buildNotification(session, computeElapsedSec(session)))

            while (session.status == "active") {
                delay(1000L)
                val latest = MindloopBridge.getActiveFocus().getOrNull() ?: run {
                    stopTimerForeground()
                    return@launch
                }
                if (latest.status != "active") {
                    updateNotification(buildNotification(latest, computeElapsedSec(latest)))
                    break
                }
                updateNotification(buildNotification(latest, computeElapsedSec(latest)))
            }
        }
    }

    private fun computeElapsedSec(s: FocusItem): Long {
        val createdMs = runCatching { Instant.parse(s.createdAt).toEpochMilli() }.getOrElse { System.currentTimeMillis() }
        val pausedAtMs = if (s.lastPausedAt.isNotBlank()) runCatching { Instant.parse(s.lastPausedAt).toEpochMilli() }.getOrNull() else null
        val nowMs = System.currentTimeMillis()
        var ms = nowMs - createdMs - (s.pausedDurationSec * 1000L)
        if (s.status == "paused" && pausedAtMs != null) ms -= (nowMs - pausedAtMs)
        return (ms / 1000L).coerceAtLeast(0L)
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun updateNotification(notification: Notification) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, notification)
    }

    private fun stopTimerForeground() {
        tickJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(session: FocusItem, elapsedSec: Long): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("navigate_to", "focus")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val toggleAction = if (session.status == "paused") ACTION_RESUME else ACTION_PAUSE
        val toggleLabel = if (session.status == "paused") "Resume" else "Pause"
        val togglePI = PendingIntent.getService(
            this,
            1,
            Intent(this, FocusTimerService::class.java).apply {
                action = toggleAction
                putExtra(EXTRA_SESSION_ID, session.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopPI = PendingIntent.getService(
            this,
            2,
            Intent(this, FocusTimerService::class.java).apply {
                action = ACTION_STOP
                putExtra(EXTRA_SESSION_ID, session.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val h = elapsedSec / 3600
        val m = (elapsedSec % 3600) / 60
        val s = elapsedSec % 60
        val timeText = if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        val statusLabel = if (session.status == "paused") "Paused" else "Focusing"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$statusLabel · $timeText")
            .setContentText(session.title)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, toggleLabel, togglePI)
            .addAction(0, "Stop", stopPI)
            .build()
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Active Focus Timer",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shows your running Mindloop focus session with Pause/Resume/Stop controls."
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        tickJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "mindloop_focus_timer"
        private const val NOTIF_ID = 1001
        const val ACTION_SYNC = "com.snehmatic.mindloop.focus.SYNC"
        const val ACTION_PAUSE = "com.snehmatic.mindloop.focus.PAUSE"
        const val ACTION_RESUME = "com.snehmatic.mindloop.focus.RESUME"
        const val ACTION_STOP = "com.snehmatic.mindloop.focus.STOP"
        const val EXTRA_SESSION_ID = "session_id"

        fun sync(context: Context) {
            runCatching {
                val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_SYNC }
                context.startForegroundService(intent)
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, FocusTimerService::class.java))
            }
        }
    }
}
