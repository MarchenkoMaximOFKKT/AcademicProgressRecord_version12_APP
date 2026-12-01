package com.example.AcademicProgressRecord_version12

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

fun statusLabel(status: SubjectStatus): String = when (status) {
    SubjectStatus.SAFE -> "Безпечно"
    SubjectStatus.AT_RISK -> "Під загрозою"
    SubjectStatus.CRITICAL -> "Критично"
}

@Composable
fun SubjectListScreen(
    onSubjectClick: (Int) -> Unit,
    viewModel: ListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SubjectListContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSubjectClick = onSubjectClick,
        onRefresh = viewModel::refresh,
        onMessageShown = viewModel::onMessageShown,
        onSaveSubject = viewModel::saveSubject,
        onDeleteSubject = viewModel::deleteSubject
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListContent(
    uiState: ListUiState,
    onQueryChange: (String) -> Unit,
    onSubjectClick: (Int) -> Unit,
    onRefresh: () -> Unit = {},
    onMessageShown: () -> Unit = {},
    onSaveSubject: (Subject) -> Unit = {},
    onDeleteSubject: (Int) -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<Subject?>(null) }
    var subjectToDelete by remember { mutableStateOf<Subject?>(null) }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Журнал успішності") },
                actions = { TextButton(onClick = onRefresh) { Text("Оновити") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Додати предмет")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                label = { Text("Пошук предмета") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (uiState.subjects.isEmpty() && !uiState.isRefreshing) {
                Text("Предметів поки немає. Натисни «+», щоб додати")
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(uiState.visibleSubjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        onClick = { onSubjectClick(subject.id) },
                        onEdit = { subjectToEdit = subject },
                        onDelete = { subjectToDelete = subject }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        SubjectEditorDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { onSaveSubject(it); showAddDialog = false }
        )
    }
    subjectToEdit?.let { subject ->
        SubjectEditorDialog(
            initial = subject,
            onDismiss = { subjectToEdit = null },
            onConfirm = { onSaveSubject(it); subjectToEdit = null }
        )
    }
    subjectToDelete?.let { subject ->
        ConfirmDeleteDialog(
            title = "Видалити предмет?",
            text = "«${subject.name}» та всі його оцінки будуть видалені.",
            onConfirm = { onDeleteSubject(subject.id); subjectToDelete = null },
            onDismiss = { subjectToDelete = null }
        )
    }
}

@Composable
fun SubjectCard(
    subject: Subject,
    onClick: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium)
                Text("Бал: ${"%.1f".format(subject.currentScore)} / ціль ${subject.targetScore}")
                Text("Відвідуваність: ${subject.attendancePercent}%")
            }
            Text(statusLabel(subject.status), style = MaterialTheme.typography.labelLarge)
            ItemMenu(onEdit = onEdit, onDelete = onDelete)
        }
    }
}