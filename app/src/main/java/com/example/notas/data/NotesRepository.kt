package com.example.notas.data

import android.content.Context
import com.example.notas.data.local.DbProvider
import com.example.notas.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

class NotesRepository(context: Context) {
    private val db = DbProvider.get(context)
    private val dao = db.notes()

    fun notesFlow(): Flow<List<NoteEntity>> = dao.getNotes()
    fun tasksFlow(): Flow<List<NoteEntity>> = dao.getTasks()

    suspend fun add(
        title: String,
        description: String,
        isTask: Boolean,
        dueAt: Instant?
    ): Long {
        val entity = NoteEntity(
            title = title,
            description = description,
            isTask = isTask,
            dueAt = dueAt
        )
        return dao.insert(entity)
    }

    suspend fun getById(id: Long) = dao.getById(id)

    suspend fun setDone(id: Long, done: Boolean) {
        val current = dao.getById(id) ?: return
        dao.update(current.copy(done = done))
    }


}

