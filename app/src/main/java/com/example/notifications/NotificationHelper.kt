package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppointmentEntity
import com.example.util.DateFormatUtils

object NotificationHelper {
    const val CHANNEL_ID = "guauspa_reminders"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendInstantNotification(context: Context, title: String, message: String, id: Int = 9001): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_NOTIFICATION_ID, id)
        }
        ReminderReceiver().onReceive(context, intent)
        return true
    }

    /**
     * Schedules a real local reminder via AlarmManager (non-exact, Play Policy compliant).
     * If the target time already passed, fires an immediate confirmation notification.
     */
    fun scheduleAppointmentReminder(
        context: Context,
        appointment: AppointmentEntity,
        minutesBefore: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val title = "Recordatorio: ${appointment.petName} (${appointment.timeSlot} hs)"
        val message = "Turno de ${appointment.serviceName} para ${appointment.ownerName}. Tocá para gestionar o avisar por WhatsApp."
        val triggerAt = DateFormatUtils.appointmentTriggerMillis(
            appointment.dateKey,
            appointment.timeSlot,
            minutesBefore
        )
        val requestCode = (appointment.id.toInt().takeIf { it != 0 } ?: appointment.hashCode()) and 0x7FFFFFFF

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        val now = System.currentTimeMillis()
        return if (triggerAt > now + 10_000L) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            true
        } else {
            // Upcoming or same-hour slot: deliver immediate reminder notification
            sendInstantNotification(context, title, message, requestCode)
        }
    }
}
