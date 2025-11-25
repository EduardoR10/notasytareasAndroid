package com.example.notas.ui.edit

import android.app.AlarmManager
import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.data.AppRepository
import com.example.notas.data.local.entity.NoteEntity
import com.example.notas.reminders.AndroidAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class EditUiState(
    val title: String = "",
    val description: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val attachments: List<EditAttachment> = emptyList(),
    val isNewNote: Boolean = true,
    val showAlarmPermissionDialog: Boolean = false // Nuevo estado para el diálogo
)

class EditViewModel(app: Application, private val noteId: Long) : AndroidViewModel(app) {
    private val repo = AppRepository(app)
    private val alarmScheduler = AndroidAlarmScheduler(app)
    private val alarmManager = app.getSystemService(AlarmManager::class.java)

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState

    init {
        if (noteId != -1L) {
            viewModelScope.launch {
                repo.getById(noteId)?.let { note ->
                    _uiState.value = EditUiState(
                        title = note.title,
                        description = note.description,
                        date = note.dueAt?.atZone(ZoneId.systemDefault())?.toLocalDate(),
                        time = note.dueAt?.atZone(ZoneId.systemDefault())?.toLocalTime(),
                        attachments = note.attachments.map { uriString ->
                            val uri = Uri.parse(uriString)
                            val mime = app.contentResolver.getType(uri) ?: "*/*"
                            EditAttachment(uri, mime)
                        },
                        isNewNote = false
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) {
        _uiState.value = _uiState.value.copy(title = value)
    }

    fun updateDescription(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun updateDate(value: LocalDate) {
        _uiState.value = _uiState.value.copy(date = value)
    }

    fun updateTime(value: LocalTime) {
        _uiState.value = _uiState.value.copy(time = value)
    }

    fun toggleDatePicker(show: Boolean) {
        _uiState.value = _uiState.value.copy(showDatePicker = show)
    }

    fun toggleTimePicker(show: Boolean) {
        _uiState.value = _uiState.value.copy(showTimePicker = show)
    }

    fun addAttachment(uri: Uri, mime: String) {
        val current = _uiState.value.attachments.toMutableList()
        current.add(EditAttachment(uri, mime))
        _uiState.value = _uiState.value.copy(attachments = current)
    }

    fun removeAttachment(att: EditAttachment) {
        val current = _uiState.value.attachments.toMutableList()
        current.remove(att)
        _uiState.value = _uiState.value.copy(attachments = current)
    }
    
    fun onPermissionDialogDismissed() {
        _uiState.value = _uiState.value.copy(showAlarmPermissionDialog = false)
    }

    // La función pública de guardar ahora comprueba los permisos primero
    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val isTaskWithTime = state.date != null && state.time != null

        // Si es una tarea, comprobar permisos en Android 12+
        if (isTaskWithTime && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Si no hay permiso, mostrar el diálogo y detenerse
                _uiState.value = state.copy(showAlarmPermissionDialog = true)
                return
            }
        }
        // Si no es una tarea o si el permiso está concedido, proceder a guardar
        executeSave(onSaved)
    }

    private fun executeSave(onSaved: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val isTask = state.date != null && state.time != null
            val dueAt = if (isTask) {
                state.date!!.atTime(state.time!!).atZone(ZoneId.systemDefault()).toInstant()
            } else null
            val attachments = state.attachments.map { it.uri.toString() }

            val note = if (state.isNewNote) {
                val newId = repo.add(state.title, state.description, isTask, dueAt, attachments)
                repo.getById(newId)!!
            } else {
                val originalNote = repo.getById(noteId)!!
                originalNote.copy(
                    title = state.title,
                    description = state.description,
                    isTask = isTask,
                    dueAt = dueAt,
                    attachments = attachments
                ).also { repo.update(it) }
            }

            if (note.isTask && note.dueAt != null) {
                alarmScheduler.schedule(note)
            } else {
                alarmScheduler.cancel(note)
            }

            onSaved()
        }
    }
}
