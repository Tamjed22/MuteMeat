package com.mutemate.smartsilence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("schedule_id", -1L)
        val schedule = ScheduleStore.load(context).firstOrNull { it.id == id && it.enabled }
        if (schedule != null) Scheduler.refresh(context, schedule)
        Scheduler.applyCurrentMode(context, restoreNormalWhenNone = !intent.getBooleanExtra("is_start", true))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ScheduleStore.load(context).forEach { Scheduler.refresh(context, it) }
        Scheduler.applyCurrentMode(context)
        AlarmScheduler.restore(context)
    }
}
