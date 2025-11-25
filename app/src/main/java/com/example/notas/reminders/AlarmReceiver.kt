package com.example.notas.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.notas.R

/**
 * BroadcastReceiver que se activa cuando una alarma programada se dispara.
 * Su responsabilidad es construir y mostrar una notificación al usuario.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val noteId = intent.getLongExtra(AndroidAlarmScheduler.EXTRA_NOTE_ID, -1L)
        val title = intent.getStringExtra(AndroidAlarmScheduler.EXTRA_NOTE_TITLE) ?: "Tarea Pendiente"
        val description = intent.getStringExtra(AndroidAlarmScheduler.EXTRA_NOTE_DESCRIPTION) ?: ""

        if (noteId == -1L) return

        showNotification(context, noteId, title, description)
    }

    private fun showNotification(context: Context, noteId: Long, title: String, description: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Tareas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = "Notificaciones para las tareas y notas pendientes"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Acción para posponer
        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra(AndroidAlarmScheduler.EXTRA_NOTE_ID, noteId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, 
            noteId.toInt(), 
            snoozeIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Acción para completar
        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_COMPLETE
            putExtra(AndroidAlarmScheduler.EXTRA_NOTE_ID, noteId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context, 
            noteId.toInt() + 1, // Usar un requestCode diferente para que no se sobreescriban
            completeIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(R.drawable.ic_launcher_foreground, "Posponer 5 min", snoozePendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Completar", completePendingIntent)
            .build()

        notificationManager.notify(noteId.toInt(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "task_reminders_channel"
    }
}
