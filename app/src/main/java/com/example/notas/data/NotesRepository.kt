package com.example.notas.data

import android.content.Context
import com.example.notas.data.local.DbProvider
import com.example.notas.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

class NoteRepository(context: Context) {
    private val dao = DbProvider.get(context).notes()

    fun notesFlow(): Flow<List<NoteEntity>> = dao.getNotes()
    fun tasksFlow(): Flow<List<NoteEntity>> = dao.getTasks()

    suspend fun add(
        title: String,
        description: String,
        isTask: Boolean,
        dueAt: Instant?,
        attachments: List<String>
    ): Long {
        val entity = NoteEntity(
            title = title,
            description = description,
            isTask = isTask,
            dueAt = dueAt,
            attachments = attachments
        )
        return dao.insert(entity)
    }

    suspend fun getById(id: Long): NoteEntity? = dao.getById(id)

    suspend fun update(entity: NoteEntity) {
        dao.update(entity)
    }

    suspend fun delete(id: Long) {
        val current = dao.getById(id) ?: return
        dao.delete(current)
    }

    suspend fun setDone(id: Long, done: Boolean) {
        val current = dao.getById(id) ?: return
        dao.update(current.copy(done = done))
    }
}
