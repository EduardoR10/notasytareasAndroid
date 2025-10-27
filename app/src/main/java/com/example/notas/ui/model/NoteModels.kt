package com.example.notas.ui.model

import java.time.Instant

enum class NoteKind { NOTE, TASK }

data class UiNote(
    val id: Long,
    val title: String,
    val description: String,
    val kind: NoteKind,
    val createdAt: Instant = Instant.now(),
    val dueAt: Instant? = null,
    val done: Boolean = false
)

data class UiAttachment(
    val uri: String,
    val mime: String,
    val caption: String? = null
)
