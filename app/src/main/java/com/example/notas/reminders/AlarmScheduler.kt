package com.example.notas.reminders

import com.example.notas.data.local.entity.NoteEntity

/**
 * Interfaz para programar y cancelar alarmas para las notas/tareas.
 */
interface AlarmScheduler {
    /**
     * Programa una alarma para una nota/tarea específica.
     * Si la nota no tiene fecha de vencimiento, no hace nada.
     */
    fun schedule(note: NoteEntity)

    /**
     * Cancela cualquier alarma previamente programada para una nota/tarea.
     */
    fun cancel(note: NoteEntity)
}
