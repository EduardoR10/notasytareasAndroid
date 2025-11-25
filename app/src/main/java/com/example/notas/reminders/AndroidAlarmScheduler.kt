package com.example.notas.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.notas.data.local.entity.NoteEntity
import java.time.ZoneId

/**
 * Implementación de [AlarmScheduler] que utiliza el [AlarmManager] de Android.
 */
class AndroidAlarmScheduler(private val context: Context) : AlarmScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(note: NoteEntity) {
        val dueAt = note.dueAt ?: return

        // En Android 12 (S) y superior, necesitamos verificar si la app puede programar alarmas exactas.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // No tenemos permiso. En una app de producción, aquí deberíamos guiar al usuario
                // a los ajustes para que conceda el permiso. Por ahora, evitamos el crash.
                return
            }
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_NOTE_ID, note.id)
            putExtra(EXTRA_NOTE_TITLE, note.title)
            putExtra(EXTRA_NOTE_DESCRIPTION, note.description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            note.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            dueAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            pendingIntent
        )
    }

    override fun cancel(note: NoteEntity) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            note.id.toInt(),
            Intent(context, AlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    companion object {
        const val EXTRA_NOTE_ID = "EXTRA_NOTE_ID"
        const val EXTRA_NOTE_TITLE = "EXTRA_NOTE_TITLE"
        const val EXTRA_NOTE_DESCRIPTION = "EXTRA_NOTE_DESCRIPTION"
    }
}
