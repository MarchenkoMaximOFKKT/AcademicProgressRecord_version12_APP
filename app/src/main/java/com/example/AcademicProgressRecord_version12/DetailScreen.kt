package com.example.AcademicProgressRecord_version12

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val subject = state.subject
    when {
        subject != null -> DetailContent(
            subject = subject,
            subjectComponents = state.components,
            onBack = onBack,
            onSaveComponent = viewModel::saveComponent,
            onDeleteComponent = viewModel::deleteComponent,
            message = state.message,
            onMessageShown = viewModel::onMessageShown
        )
        state.isLoaded -> Text("Предмет не знайдено")
        else -> CircularProgressIndicator()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailContent(
    subject: Subject,
    subjectComponents: List<GradeComponent>,
    onBack: () -> Unit,
    onSaveComponent: (GradeComponent) -> Unit = {},
    onDeleteComponent: (GradeComponent) -> Unit = {},
    message: String? = null,
    onMessageShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by remember { mutableStateOf(false) }
    var componentToEdit by remember { mutableStateOf<GradeComponent?>(null) }
    var componentToDelete by remember { mutableStateOf<GradeComponent?>(null) }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subject.name) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Додати оцінку")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { SummaryCard(subject, subjectComponents) }
            item { Text("Компоненти оцінювання", style = MaterialTheme.typography.titleMedium) }
            if (subjectComponents.isEmpty()) {
                item { Text("Компоненти ще не додані. Натисни «+»") }
            } else {
                items(subjectComponents, key = { it.id }) { component ->
                    ComponentCard(
                        component = component,
                        onEdit = { componentToEdit = component },
                        onDelete = { componentToDelete = component }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        ComponentEditorDialog(
            initial = null,
            subjectId = subject.id,
            onDismiss = { showAddDialog = false },
            onConfirm = { onSaveComponent(it); showAddDialog = false }
        )
    }
    componentToEdit?.let { component ->
        ComponentEditorDialog(
            initial = component,
            subjectId = subject.id,
            onDismiss = { componentToEdit = null },
            onConfirm = { onSaveComponent(it); componentToEdit = null }
        )
    }
    componentToDelete?.let { component ->
        ConfirmDeleteDialog(
            title = "Видалити оцінку?",
            text = "Компонент «${component.name}» буде видалено.",
            onConfirm = { onDeleteComponent(component); componentToDelete = null },
            onDismiss = { componentToDelete = null }
        )
    }
}

@Composable
fun SummaryCard(subject: Subject, components: List<GradeComponent>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Статус: ${statusLabel(subject.status)}", style = MaterialTheme.typography.titleMedium)
            Text("Бал: ${"%.1f".format(subject.currentScore)} / ціль ${subject.targetScore}")
            if (components.isNotEmpty()) {
                val maxPossible = subject.currentScore + components.filter { it.score == null }.sumOf { it.weight }
                Text("Максимум можливий: ${"%.1f".format(maxPossible)}")
            }
            Text("Відвідуваність: ${subject.attendancePercent}% (мінімум ${subject.minAttendancePercent}%)")
        }
    }
}

@Composable
fun ComponentCard(
    component: GradeComponent,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(component.name, style = MaterialTheme.typography.titleSmall)
                Text("Вага: ${"%.0f".format(component.weight)}%")
            }
            Text(component.score?.let { "%.0f / %.0f".format(it, component.maxScore) } ?: "ще не здано")
            ItemMenu(onEdit = onEdit, onDelete = onDelete)
        }
    }
}