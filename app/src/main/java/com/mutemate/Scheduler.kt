package com.mutemate.smartsilence

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.app.NotificationManager
import java.time.ZonedDateTime

object Scheduler {
    fun hasDndAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return Build.VERSION.SDK_INT < 23 || nm.isNotificationPolicyAccessGranted
    }

    fun hasExactAlarmAccess(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarm.canScheduleExactAlarms()
    }

    fun refresh(context: Context, schedule: SilentSchedule) {
        cancel(context, schedule.id, true)
        cancel(context, schedule.id, false)
        if (!schedule.enabled || schedule.days.isEmpty()) return
        scheduleEvent(context, schedule, true)
        scheduleEvent(context, schedule, false)
    }

    fun cancel(context: Context, id: Long, start: Boolean) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(context, id, start)
        am.cancel(pi)
        pi.cancel()
    }

    private fun pending(context: Context, id: Long, start: Boolean): PendingIntent {
        val intent = Intent(context, ScheduleReceiver::class.java).putExtra("schedule_id", id).putExtra("is_start", start)
        val request = ((id % 100000).toInt() * 2) + if (start) 1 else 0
        return PendingIntent.getBroadcast(context, request, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun scheduleEvent(context: Context, s: SilentSchedule, start: Boolean) {
        val minute = if (start) s.startMinutes else s.endMinutes
        val now = ZonedDateTime.now()
        var best: ZonedDateTime? = null
        for (offset in 0..8) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val weekday = date.dayOfWeek.value
            if (weekday !in s.days) continue
            var candidate = date.atStartOfDay(now.zone).plusMinutes(minute.toLong())
            if (!start && s.endMinutes <= s.startMinutes) candidate = candidate.plusDays(1)
            if (candidate.isAfter(now) && (best == null || candidate.isBefore(best))) best = candidate
        }
        best?.let {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = pending(context, s.id, start)
            try {
                if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, it.toInstant().toEpochMilli(), pi)
                else am.setExact(AlarmManager.RTC_WAKEUP, it.toInstant().toEpochMilli(), pi)
            } catch (_: SecurityException) { }
        }
    }

    fun applyCurrentMode(context: Context, restoreNormalWhenNone: Boolean = false) {
        val now = ZonedDateTime.now()
        val minute = now.hour * 60 + now.minute
        val today = now.dayOfWeek.value
        val yesterday = if (today == 1) 7 else today - 1
        val active = ScheduleStore.load(context).filter { s ->
            if (!s.enabled || s.days.isEmpty()) false
            else if (s.endMinutes > s.startMinutes) today in s.days && minute >= s.startMinutes && minute < s.endMinutes
            else (today in s.days && minute >= s.startMinutes) || (yesterday in s.days && minute < s.endMinutes)
        }.lastOrNull()
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        try {
            if (active != null) {
                audio.ringerMode = if (active.mode == "VIBRATE") AudioManager.RINGER_MODE_VIBRATE else AudioManager.RINGER_MODE_SILENT
            } else if (restoreNormalWhenNone) {
                audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
            }
        } catch (_: SecurityException) { }
    }
}
