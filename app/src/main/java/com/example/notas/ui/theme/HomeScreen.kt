package com.example.notas.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notas.R
import com.example.notas.data.local.entity.NoteEntity
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

// --------------------------- ROOT SCREEN ---------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onSortClick: (tabIndex: Int) -> Unit = {},
    initialTab: Int = 0,
    onOpen: (Long) -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val ui = vm.state.collectAsState().value
    var selectedTab by remember { mutableStateOf(initialTab) }      // 0 Notas, 1 Tareas
    var query by remember { mutableStateOf(ui.query) }

    // Convertimos datos de Room (NoteEntity) a modelos de UI para pintar
    val notes = remember(ui.notes, query) {
        ui.notes
            .map { it.toNoteItem() }
            .filter { filterNote(it, query) }
            .sortedByDescending { it.createdAt }
    }

    val tasks = remember(ui.tasks, query) {
        ui.tasks
            .map { it.toTaskItem() }
            .filter { filterTask(it, query) }
            .sortedWith(
                compareBy<TaskItem> { it.state != TaskVisualState.PENDING }
                    .thenBy { it.dueAt }
            )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Color(0xFF99D6FF),
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.add)
                )
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize()
        ) {
            // Header + sort
            HeaderWithSort(
                title = if (selectedTab == 0) stringResource(R.string.notes) else stringResource(R.string.tasks),
                onSortClick = { onSortClick(selectedTab) }
            )

            // Search
            SearchBar(
                value = query,
                onValueChange = {
                    query = it
                    vm.setQuery(it)
                },
                placeholder = stringResource(R.string.search_placeholder)
            )

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(text = stringResource(R.string.notes)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(text = stringResource(R.string.tasks)) }
                )
            }

            Spacer(Modifier.height(8.dp))

            if (selectedTab == 0) {
                NotesList(notes = notes, onOpen = onOpen)
            } else {
                TasksList(tasks = tasks, onOpen = onOpen)
            }
        }
    }
}

// --------------------------- MODELOS UI ---------------------------

data class NoteItem(
    val id: Long,
    val title: String,
    val description: String,
    val createdAt: LocalDateTime
)

enum class TaskVisualState { PENDING, DONE, OVERDUE }

data class TaskItem(
    val id: Long,
    val title: String,
    val description: String,
    val dueAt: LocalDateTime,
    val state: TaskVisualState
)

// Mapeos desde Room
private fun NoteEntity.toNoteItem(): NoteItem =
    NoteItem(
        id = id,
        title = title,
        description = description,
        createdAt = LocalDateTime.ofInstant(createdAt, ZoneId.systemDefault())
    )

private fun NoteEntity.toTaskItem(): TaskItem {
    val state = when {
        done -> TaskVisualState.DONE
        dueAt != null && dueAt < Instant.now() -> TaskVisualState.OVERDUE
        else -> TaskVisualState.PENDING
    }
    return TaskItem(
        id = id,
        title = title,
        description = description,
        dueAt = (dueAt ?: Instant.now()).let {
            LocalDateTime.ofInstant(it, ZoneId.systemDefault())
        },
        state = state
    )
}

// --------------------------- COMPONENTS ---------------------------

@Composable
private fun HeaderWithSort(
    title: String,
    onSortClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSortClick) {
            Icon(
                Icons.Rounded.SwapVert,
                contentDescription = stringResource(R.string.order)
            )
        }
    }
    Divider()
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        singleLine = true,
        trailingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
    )
    Spacer(Modifier.height(10.dp))
}

// --------------------------- NOTES ---------------------------

@Composable
private fun NotesList(notes: List<NoteItem>, onOpen: (Long) -> Unit) {
    if (notes.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.no_notes), style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            NoteCard(note = note, onOpen = onOpen)
        }
    }
}

@Composable
private fun NoteCard(note: NoteItem, onOpen: (Long) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(note.id) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                val (line1, line2) = dateTwoLines(note.createdAt)
                Text(line1, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                Text(line2, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
            }
        }
    }
}

// --------------------------- TASKS ---------------------------

@Composable
private fun TasksList(tasks: List<TaskItem>, onOpen: (Long) -> Unit) {
    if (tasks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.no_tasks), style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(tasks, key = { it.id }) { task ->
            TaskCard(task = task, onOpen = onOpen)
        }
    }
}

@Composable
private fun TaskCard(task: TaskItem, onOpen: (Long) -> Unit) {
    val statusColor = when (task.state) {
        TaskVisualState.DONE -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        TaskVisualState.OVERDUE -> Color(0xFFD32F2F)
        TaskVisualState.PENDING -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(task.id) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                when (task.state) {
                    TaskVisualState.DONE -> {
                        Text(
                            stringResource(R.string.done),
                            color = statusColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.End
                        )
                    }
                    TaskVisualState.OVERDUE -> {
                        Text(
                            stringResource(R.string.overdue),
                            color = statusColor,
                            style = MaterialTheme.typography.titleMedium,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.End
                        )
                    }
                    TaskVisualState.PENDING -> {
                        val (line1, line2) = dueTwoLines(task.dueAt)
                        Text(line1, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                        Text(line2, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }
    }
}

// --------------------------- HELPERS ---------------------------

private fun dateTwoLines(dt: LocalDateTime): Pair<String, String> {
    val line1 = dt.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    val line2 = dt.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    return line1 to line2
}

@Composable
private fun dueTwoLines(dt: LocalDateTime): Pair<String, String> {
    val now = LocalDateTime.now()
    val sameDay = dt.toLocalDate() == now.toLocalDate()
    val tomorrow = dt.toLocalDate() == now.toLocalDate().plusDays(1)

    val dayLabel = when {
        sameDay -> stringResource(R.string.today)
        tomorrow -> stringResource(R.string.tomorrow)
        else -> dt.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }
    val hour = dt.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    return dayLabel to hour
}

private fun filterNote(item: NoteItem, query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    return item.title.contains(q, ignoreCase = true) ||
            item.description.contains(q, ignoreCase = true)
}

private fun filterTask(item: TaskItem, query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    return item.title.contains(q, ignoreCase = true) ||
            item.description.contains(q, ignoreCase = true)
}
