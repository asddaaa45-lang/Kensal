package com.example.system

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

const val CINAR_EXTRA_TARGET_TAB = "cinar_target_tab"
private const val WIDGET_PREFS = "cinar_widget_state"
private const val KEY_WIDGET_TITLE = "widget_title"
private const val KEY_WIDGET_SUBTITLE = "widget_subtitle"
private const val KEY_WIDGET_SAVED_COUNT = "widget_saved_count"
private const val REMINDER_CHANNEL_ID = "cinar_release_reminders"

object CinarWidgetSync {
    fun updateContinueState(
        context: Context,
        title: String,
        subtitle: String,
        savedCount: Int
    ) {
        runCatching {
            context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_WIDGET_TITLE, title)
                .putString(KEY_WIDGET_SUBTITLE, subtitle)
                .putInt(KEY_WIDGET_SAVED_COUNT, savedCount)
                .apply()

            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, CinarContinueWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, CinarContinueWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}

class CinarContinueWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val title = prefs.getString(KEY_WIDGET_TITLE, "CINAR") ?: "CINAR"
        val subtitle = prefs.getString(KEY_WIDGET_SUBTITLE, "اضغط لمتابعة المشاهدة واكتشاف الأعمال") ?: ""
        val savedCount = prefs.getInt(KEY_WIDGET_SAVED_COUNT, 0)

        appWidgetIds.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_cinar_continue)
            views.setTextViewText(R.id.widget_title_text, title)
            views.setTextViewText(R.id.widget_subtitle_text, subtitle)
            views.setTextViewText(
                R.id.widget_badge_text,
                if (savedCount > 0) "CINAR • $savedCount" else "CINAR"
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(CINAR_EXTRA_TARGET_TAB, "home")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root_container, pendingIntent)

            val searchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(CINAR_EXTRA_TARGET_TAB, "search")
            }
            val searchPending = PendingIntent.getActivity(
                context,
                appWidgetId + 1000,
                searchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_search_button, searchPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

object CinarReminderScheduler {
    fun scheduleReminder(
        context: Context,
        reminderId: String,
        title: String,
        triggerAtMs: Long
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CinarReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("id", reminderId)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = triggerAtMs.coerceAtLeast(System.currentTimeMillis() + 60_000L)
        alarmManager.set(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CinarReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(REMINDER_CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    REMINDER_CHANNEL_ID,
                    "مواعيد سينار",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "تنبيهات صدور الحلقات والأفلام المحفوظة في التقويم"
                }
                nm.createNotificationChannel(ch)
            }
        }
    }
}

class CinarReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        CinarReminderScheduler.ensureChannel(context)
        val title = intent.getStringExtra("title").orEmpty().ifBlank { "موعد جديد على سينار" }
        val id = intent.getStringExtra("id").orEmpty().hashCode()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("سينار • موعد العرض")
            .setContentText("حان وقت متابعة: $title")
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(id, notif)
    }
}
