package com.example.notas.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.data.AppRepository
import com.example.notas.data.local.entity.NoteEntity
import com.example.notas.reminders.AndroidAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    app: Application,
    private val id: Long
) : AndroidViewModel(app) {

    private val repo = AppRepository(app)
    private val alarmScheduler = AndroidAlarmScheduler(app)
    private val _note = MutableStateFlow<NoteEntity?>(null)
    val note = _note.asStateFlow()

    init {
        viewModelScope.launch {
            _note.value = repo.getById(id)
        }
    }

    fun completeTask() {
        viewModelScope.launch {
            repo.setDone(id, true)
            _note.value?.let { alarmScheduler.cancel(it) } // Cancelar la alarma
            _note.value = repo.getById(id)
        }
    }

    fun deleteNote(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _note.value?.let { alarmScheduler.cancel(it) } // Cancelar la alarma
            repo.delete(id)
            onDeleted()
        }
    }
}
