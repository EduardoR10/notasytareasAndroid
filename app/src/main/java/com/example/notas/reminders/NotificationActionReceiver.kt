package com.example.notas.reminders

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.notas.data.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val noteId = intent.getLongExtra(AndroidAlarmScheduler.EXTRA_NOTE_ID, -1L)
        if (noteId == -1L) return

        val repository = AppRepository(context)
        val scheduler = AndroidAlarmScheduler(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            ACTION_SNOOZE -> {
                CoroutineScope(Dispatchers.IO).launch {
                    repository.getById(noteId)?.let { note ->
                        val snoozedNote = note.copy(dueAt = Instant.now().plus(5, ChronoUnit.MINUTES))
                        
                        // Actualizamos la nota en la base de datos
                        repository.update(snoozedNote)
                        
                        // Volvemos a programar la alarma con la nueva hora
                        scheduler.schedule(snoozedNote)

                        // Ocultamos la notificación original
                        notificationManager.cancel(noteId.toInt())
                    }
                }
            }
            ACTION_COMPLETE -> {
                CoroutineScope(Dispatchers.IO).launch {
                    repository.setDone(noteId, true)
                    notificationManager.cancel(noteId.toInt())
                }
            }
        }
    }

    companion object {
        const val ACTION_SNOOZE = "com.example.notas.ACTION_SNOOZE"
        const val ACTION_COMPLETE = "com.example.notas.ACTION_COMPLETE"
    }
}
