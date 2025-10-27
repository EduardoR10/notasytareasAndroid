package com.example.notas.ui.edit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notas.data.NotesRepository
import kotlinx.coroutines.launch
import java.time.Instant

class EditViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = NotesRepository(app)

    fun save(
        title: String,
        description: String,
        isTask: Boolean,
        dueAt: Instant?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repo.add(title, description, isTask, dueAt)
            onSaved()
        }
    }
}
