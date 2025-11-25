package com.example.notas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val isTask: Boolean,          // true = Tarea, false = Nota
    val createdAt: Instant = Instant.now(),
    val dueAt: Instant? = null,   // solo si es tarea
    val done: Boolean = false,
    val attachments: List<String> = emptyList()
)
