package com.example.notas.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.notas.R
import com.example.notas.ui.edit.EditAttachment
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    vm: DetailViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: () -> Unit // Nuevo parámetro
) {
    val note = vm.note.collectAsState().value
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Nota") },
            text = { Text("¿Estás seguro de que quieres eliminar esta nota? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete() // Llama a la función para eliminar
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (note?.isTask == true) "Detalle de tarea" else "Detalle de nota") },
                actions = {
                    // Icono de eliminar en la barra superior
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar")
                    }
                }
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

                if (note.attachments.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Adjuntos", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(96.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp)
                    ) {
                        items(note.attachments, key = { it }) { attString ->
                            val uri = Uri.parse(attString)
                            val mime = try {
                                context.contentResolver.getType(uri) ?: "*/*"
                            } catch (e: SecurityException) {
                                "*/*"
                            }

                            AttachmentTile(EditAttachment(uri, mime)) {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, mime)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(context, "No hay una app para abrir este archivo.", Toast.LENGTH_SHORT).show()
                                } catch (e: SecurityException) {
                                    Toast.makeText(context, "Error de permisos. Vuelva a adjuntar el archivo.", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachmentTile(att: EditAttachment, onClick: () -> Unit) {
    val isImage = att.mime.startsWith("image")
    val isVideo = att.mime.startsWith("video")
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
    ) {
        when {
            isImage -> {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(att.uri)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            isVideo -> {
                Icon(
                    Icons.Rounded.PlayCircle,
                    contentDescription = stringResource(R.string.video),
                    modifier = Modifier.size(48.dp).align(Alignment.Center)
                )
            }
            else -> {
                Icon(
                    Icons.Rounded.InsertDriveFile,
                    contentDescription = stringResource(R.string.file),
                    modifier = Modifier.size(40.dp).align(Alignment.Center)
                )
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
