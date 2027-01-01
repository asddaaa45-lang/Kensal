package com.example.torrent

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
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Android 14–16+ compliant Foreground Service (`foregroundServiceType="dataSync"`) keeping
 * active P2P torrent streaming resilient without flooding `startForegroundService` IPCs.
 */
class TorrentForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel(this)
        isForegroundActive.set(true)
    }

    override fun onDestroy() {
        isForegroundActive.set(false)
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                isForegroundActive.set(false)
                TorrentEngine.stopCurrentSessionAsync(deleteFiles = false)
                runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
                runCatching { stopSelf() }
                return START_NOT_STICKY
            }
            ACTION_PAUSE -> {
                TorrentEngine.pauseCurrent()
            }
        }
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "CINAR P2P"
        val subtitle = intent?.getStringExtra(EXTRA_SUBTITLE) ?: "بث التورنت نشط"
        val progress = intent?.getIntExtra(EXTRA_PROGRESS, 0) ?: 0

        runCatching {
            ensureNotificationChannel(this)
            val notification = buildNotification(this, title, subtitle, progress)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            isForegroundActive.set(true)
        }.onFailure {
            isForegroundActive.set(false)
            runCatching { stopSelf() }
        }
        return START_NOT_STICKY
    }

    companion object {
        private const val CHANNEL_ID = "cinar_torrent_fgs"
        private const val NOTIFICATION_ID = 4910
        private const val ACTION_STOP = "com.example.torrent.ACTION_STOP"
        private const val ACTION_PAUSE = "com.example.torrent.ACTION_PAUSE"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_SUBTITLE = "extra_subtitle"
        private const val EXTRA_PROGRESS = "extra_progress"

        private val isForegroundActive = AtomicBoolean(false)
        private val lastUpdateMs = AtomicLong(0L)

        private fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_ID,
                            "CINAR Torrent Streaming",
                            NotificationManager.IMPORTANCE_LOW
                        ).apply {
                            description = "Shows progress and controls while P2P torrent streaming is active."
                            setShowBadge(false)
                        }
                    )
                }
            }
        }

        private fun buildNotification(
            context: Context,
            title: String,
            subtitle: String,
            progress: Int
        ): Notification {
            val openIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val stopIntent = PendingIntent.getService(
                context,
                1,
                Intent(context, TorrentForegroundService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setProgress(100, progress.coerceIn(0, 100), progress <= 0)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setContentIntent(openIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف", stopIntent)
                .build()
        }

        fun startOrUpdate(context: Context, title: String, subtitle: String, progress: Int) {
            val now = System.currentTimeMillis()
            if (isForegroundActive.get()) {
                if (now - lastUpdateMs.get() < 900L && progress in 1..99) return
                lastUpdateMs.set(now)
                runCatching {
                    ensureNotificationChannel(context)
                    val nm = context.getSystemService(NotificationManager::class.java)
                    nm?.notify(NOTIFICATION_ID, buildNotification(context, title, subtitle, progress))
                }
                return
            }

            lastUpdateMs.set(now)
            val intent = Intent(context, TorrentForegroundService::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_SUBTITLE, subtitle)
                putExtra(EXTRA_PROGRESS, progress)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
                isForegroundActive.set(true)
            }.onFailure {
                // On Android 12+ background restriction fallback cleanly to NotificationManager without crash
                runCatching {
                    ensureNotificationChannel(context)
                    val nm = context.getSystemService(NotificationManager::class.java)
                    nm?.notify(NOTIFICATION_ID, buildNotification(context, title, subtitle, progress))
                }
            }
        }

        fun stop(context: Context) {
            isForegroundActive.set(false)
            runCatching {
                val nm = context.getSystemService(NotificationManager::class.java)
                nm?.cancel(NOTIFICATION_ID)
            }
            runCatching { context.stopService(Intent(context, TorrentForegroundService::class.java)) }
        }
    }
}
