package com.example

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object AlarmScheduler {
    @SuppressLint("ScheduleExactAlarm")
    fun scheduleVoteAlarm(context: Context, server: MinecraftServer) {
        if (!server.isNotificationEnabled) return

        val lastVoted = server.lastVotedTimestamp ?: return
        val delayMillis = server.resetIntervalHours * 60 * 60 * 1000L
        val triggerTime = lastVoted + delayMillis

        // If trigger time has elapsed, no need to schedule an alarm
        if (triggerTime <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, VoteReminderReceiver::class.java).apply {
            putExtra("server_id", server.id)
            putExtra("server_name", server.name)
            putExtra("server_url", server.voteUrl)
        }

        // Use the db record 'id' as the request code to manage multiple distinct server timers
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            server.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Set the alarm to execute even if the system is in low-power idle (Doze) mode
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelVoteAlarm(context: Context, serverId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, VoteReminderReceiver::class.java)
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            serverId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
