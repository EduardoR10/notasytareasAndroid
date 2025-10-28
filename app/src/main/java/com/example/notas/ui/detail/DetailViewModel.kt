package com.example.notas.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.data.NotesRepository
import com.example.notas.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    app: Application,
    private val id: Long
) : AndroidViewModel(app) {

    private val repo = NotesRepository(app)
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
            _note.value = repo.getById(id)
        }
    }
}
