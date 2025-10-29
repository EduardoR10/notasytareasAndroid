package com.example.notas.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.data.NotesRepository
import com.example.notas.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val notes: List<NoteEntity> = emptyList(),
    val tasks: List<NoteEntity> = emptyList(),
    val query: String = ""
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = NotesRepository(app)

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    init {
        viewModelScope.launch {
            combine(repo.notesFlow(), repo.tasksFlow()) { n, t -> n to t }
                .collect { (n, t) ->
                    _state.update { it.copy(notes = n, tasks = t) }
                }
        }
    }

    fun setQuery(q: String) {
        _state.update { it.copy(query = q) }
    }

    fun completeTask(id: Long) {
        viewModelScope.launch { repo.setDone(id, true) }
    }
}
