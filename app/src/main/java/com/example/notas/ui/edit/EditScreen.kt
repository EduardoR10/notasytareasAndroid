package com.example.notas.ui.edit

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.notas.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class EditAttachment(val uri: Uri, val mime: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    vm: EditViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val state = vm.uiState.collectAsState().value

    if (state.showAlarmPermissionDialog) {
        AlertDialog(
            onDismissRequest = { vm.onPermissionDialogDismissed() },
            title = { Text("Permiso Requerido") },
            text = { Text("Para poder establecer recordatorios, la aplicación necesita permiso para programar alarmas. Por favor, actívalo en los ajustes.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.onPermissionDialogDismissed()
                        // Abrir los ajustes de la app para el permiso de alarmas
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Ir a Ajustes")
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.onPermissionDialogDismissed() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val pickFiles = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            val mime = context.contentResolver.getType(uri) ?: "*/*"
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flags)
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
            vm.addAttachment(uri, mime)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (state.isNewNote) "Nueva Nota/Tarea" else "Editar Nota/Tarea") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = { vm.save(onSaved) },
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF99D6FF),
                    contentColor = Color.White
                )
            ) {
                Text(
                    stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxSize()
        ) {
            Text(stringResource(R.string.title_), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.title,
                onValueChange = { vm.updateTitle(it) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            Text(stringResource(R.string.description), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.description,
                onValueChange = { vm.updateDescription(it) },
                minLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.date), style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = state.date?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            ?: stringResource(R.string.date_placeholder),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { vm.toggleDatePicker(true) }) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = stringResource(R.string.pick_date)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.time), style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = state.time?.let { "%02d:%02d".format(it.hour, it.minute) }
                            ?: stringResource(R.string.time_placeholder),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { vm.toggleTimePicker(true) }) {
                                Icon(
                                    Icons.Rounded.AccessTime,
                                    contentDescription = stringResource(R.string.pick_time)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(stringResource(R.string.attachments), style = MaterialTheme.typography.titleMedium)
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
                items(state.attachments, key = { it.uri }) { att ->
                    AttachmentTile(att) { vm.removeAttachment(att) }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { pickFiles.launch(arrayOf("image/*", "video/*", "audio/*")) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.attach_files)) }

            Spacer(Modifier.height(80.dp))
        }
    }

    if (state.showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { vm.toggleDatePicker(false) },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        vm.updateDate(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
                    }
                    vm.toggleDatePicker(false)
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { vm.toggleDatePicker(false) }) { Text(stringResource(R.string.cancel)) }
            }
        ) { DatePicker(state = pickerState) }
    }

    if (state.showTimePicker) {
        TimePickerDialog(
            onDismissRequest = { vm.toggleTimePicker(false) },
            onConfirm = { h, m ->
                vm.updateTime(LocalTime.of(h, m))
                vm.toggleTimePicker(false)
            }
        )
    }
}

@Composable
private fun AttachmentTile(att: EditAttachment, onRemove: () -> Unit) {
    val isImage = att.mime.startsWith("image")
    val isVideo = att.mime.startsWith("video")
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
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
        IconButton(onClick = onRemove, modifier = Modifier.align(Alignment.TopEnd)) {
            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val state = rememberTimePickerState(is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.select_time)) },
        text = { TimePicker(state = state, modifier = Modifier.padding(top = 8.dp)) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text(stringResource(R.string.cancel)) }
        }
    )
}
