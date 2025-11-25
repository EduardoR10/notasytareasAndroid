package com.example.notas.data

import android.content.Context
import com.example.notas.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

class AppRepository(context: Context) {
    private val notes = NoteRepository(context)

    fun notesFlow(): Flow<List<NoteEntity>> = notes.notesFlow()
    fun tasksFlow(): Flow<List<NoteEntity>> = notes.tasksFlow()

    suspend fun add(
        title: String,
        description: String,
        isTask: Boolean,
        dueAt: Instant?,
        attachments: List<String>
    ): Long =
        notes.add(title, description, isTask, dueAt, attachments)

    suspend fun getById(id: Long): NoteEntity? = notes.getById(id)

    suspend fun update(entity: NoteEntity) = notes.update(entity)

    suspend fun delete(id: Long) = notes.delete(id)

    suspend fun setDone(id: Long, done: Boolean) = notes.setDone(id, done)
}
