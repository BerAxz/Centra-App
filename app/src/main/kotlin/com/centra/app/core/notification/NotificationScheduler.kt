package com.centra.app.core.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.centra.app.domain.model.FixedEvent
import com.centra.app.domain.model.Habit
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object NotificationScheduler {

    private const val CHANNEL_ID = "centra_reminders"
    private const val CHANNEL_NAME = "Recordatorios Centra"

    fun scheduleHabit(habit: Habit, context: Context) {
        if (!habit.notificationEnabled || !habit.isActive) return
        for (schedule in habit.schedules) {
            scheduleOccurrences(habit.id, habit.name, "habit", schedule.dayOfWeek.value,
                schedule.startTime, habit.startDate, habit.endDate,
                habit.notificationMinutesBefore, context)
        }
    }

    fun scheduleEvent(event: FixedEvent, context: Context) {
        if (!event.notificationEnabled || !event.isActive) return
        for (schedule in event.schedules) {
            scheduleOccurrences(event.id, event.name, "event", schedule.dayOfWeek.value,
                schedule.startTime, event.startDate, event.endDate,
                event.notificationMinutesBefore, context)
        }
    }

    fun cancelHabit(habit: Habit, context: Context) {
        for (schedule in habit.schedules) {
            cancelOccurrences(habit.id, "habit", schedule.dayOfWeek.value, context)
        }
    }

    fun cancelEvent(event: FixedEvent, context: Context) {
        for (schedule in event.schedules) {
            cancelOccurrences(event.id, "event", schedule.dayOfWeek.value, context)
        }
    }

    private fun scheduleOccurrences(
        id: Long, name: String, type: String, dayOfWeek: Int,
        startTime: LocalTime, startDate: LocalDate, endDate: LocalDate?,
        minutesBefore: Int, context: Context
    ) {
        val now = LocalDate.now()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val date = findNextOccurrence(now, dayOfWeek)
            ?: findNextOccurrence(now.plusDays(1), dayOfWeek)
            ?: return

        for (week in 0 until 8) {
            val occurrenceDate = date.plusWeeks(week.toLong())
            if (occurrenceDate < startDate) continue
            if (endDate != null && occurrenceDate > endDate) continue

            val notificationDateTime = LocalDateTime.of(occurrenceDate, startTime)
                .minusMinutes(minutesBefore.toLong())
            if (notificationDateTime.isBefore(LocalDateTime.now())) continue

            val millis = notificationDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra(NotificationReceiver.EXTRA_TITLE, name)
                putExtra(NotificationReceiver.EXTRA_TYPE, type)
                data = android.net.Uri.parse("centra://${type}-${id}-${occurrenceDate}")
            }
            val requestCode = (type + id + occurrenceDate.toString()).hashCode()
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    private fun cancelOccurrences(id: Long, type: String, dayOfWeek: Int, context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = LocalDate.now()

        // Cancel 1 week back and 8 forward to cover all scheduled alarms
        val base = findNextOccurrence(now.minusWeeks(1), dayOfWeek) ?: return
        for (week in -1 until 9) {
            val occurrenceDate = base.plusWeeks(week.toLong())
            val requestCode = (type + id + occurrenceDate.toString()).hashCode()
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                data = android.net.Uri.parse("centra://${type}-${id}-${occurrenceDate}")
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }

    private fun findNextOccurrence(from: LocalDate, targetDayOfWeek: Int): LocalDate? {
        val currentDow = from.dayOfWeek.value
        val daysToAdd = (targetDayOfWeek - currentDow + 7) % 7
        return if (daysToAdd == 0) from else from.plusDays(daysToAdd.toLong())
    }

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID, CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Recordatorios de habitos y eventos" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}