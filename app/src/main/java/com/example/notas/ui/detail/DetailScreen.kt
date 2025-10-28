package com.example.notas.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    vm: DetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val note = vm.note.collectAsState().value

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (note?.isTask == true) "Detalle de tarea" else "Detalle de nota") }
            )
        },
        bottomBar = {
            if (note != null) {
                BottomActionBar(
                    isTask = note.isTask,
                    done = note.done,
                    onComplete = { vm.completeTask() },
                    onEdit = { onEdit(note.id) },
                    onBack = onBack
                )
            }
        }
    ) { inner ->
        if (note == null) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(inner)
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Text(note.title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Text(note.description, style = MaterialTheme.typography.bodyLarge)

                Spacer(Modifier.height(16.dp))
                Divider()
                Spacer(Modifier.height(12.dp))

                val created = note.createdAt.atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.getDefault()))
                Text("Creada: $created", style = MaterialTheme.typography.bodyMedium)

                if (note.isTask) {
                    val dueTxt = note.dueAt?.atZone(ZoneId.systemDefault())
                        ?.format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.getDefault()))
                        ?: "—"
                    Spacer(Modifier.height(8.dp))
                    Text("Vence: $dueTxt", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Estado: ${if (note.done) "Cumplida" else "Pendiente"}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun BottomActionBar(
    isTask: Boolean,
    done: Boolean,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit
) {
    Surface(tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isTask) {
                Button(
                    onClick = onComplete,
                    enabled = !done,
                    modifier = Modifier.weight(1f)
                ) { Text(if (done) "Completada" else "Completar") }
            }
            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Editar") }
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Volver") }
        }
    }
}
