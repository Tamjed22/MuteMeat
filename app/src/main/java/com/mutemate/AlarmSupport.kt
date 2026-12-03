package com.mutemate.smartsilence

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

object AlarmNotifications {
    const val CHANNEL_ID = "mutemate_alarm_channel"
    const val NOTIFICATION_ID = 7401

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            val channel = NotificationChannel(CHANNEL_ID, "MuteMate alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Daily alarm notifications"
                setSound(sound, attributes)
                enableVibration(true)
            }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    fun show(context: Context) {
        createChannel(context)
        val stopIntent = Intent(context, AlarmDismissReceiver::class.java)
        val stopPending = PendingIntent.getBroadcast(context, 7402, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val language = context.getSharedPreferences("mutemate_ui", Context.MODE_PRIVATE).getString("language", "English") ?: "English"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("MuteMate")
            .setContentText(tr(language, "ringing"))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .setVibrate(longArrayOf(0, 500, 300, 500))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_media_pause, tr(language, "stopAlarm"), stopPending)
            .build()
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, notification)
    }
}

object AlarmScheduler {
    private const val REQUEST_CODE = 7400

    private fun pending(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun schedule(context: Context, minutes: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= 23) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending(context))
            else alarm.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending(context))
        } catch (_: SecurityException) { }
    }

    fun cancel(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(pending(context))
        pending(context).cancel()
    }

    fun restore(context: Context) {
        val prefs = context.getSharedPreferences("mutemate_alarm", Context.MODE_PRIVATE)
        if (prefs.getBoolean("enabled", false)) schedule(context, prefs.getInt("minutes", 420))
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("mutemate_alarm", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return
        AlarmNotifications.show(context)
        AlarmScheduler.schedule(context, prefs.getInt("minutes", 420))
    }
}

class AlarmDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(AlarmNotifications.NOTIFICATION_ID)
    }
}
