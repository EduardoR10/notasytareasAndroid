package com.example.notas.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.notas.data.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * BroadcastReceiver que se activa cuando el dispositivo termina de arrancar.
 * Su responsabilidad es volver a programar las alarmas para todas las tareas pendientes.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        // Solo nos interesa la acción de reinicio completado.
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        // El acceso a la base de datos no debe hacerse en el hilo principal.
        // Lanzamos una corrutina para hacer el trabajo en segundo plano.
        CoroutineScope(Dispatchers.IO).launch {
            val repository = AppRepository(context)
            val scheduler = AndroidAlarmScheduler(context)

            // Obtenemos la primera lista de tareas (no necesitamos escuchar cambios),
            // filtramos las que están pendientes y tienen fecha futura, y las reprogramamos.
            val pendingTasks = repository.tasksFlow().first()
            pendingTasks
                .filter { task -> task.dueAt?.isAfter(Instant.now()) == true && !task.done }
                .forEach(scheduler::schedule)
        }
    }
}
