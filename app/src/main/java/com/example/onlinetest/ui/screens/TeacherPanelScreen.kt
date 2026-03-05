package com.example.onlinetest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.onlinetest.data.models.Subject
import com.example.onlinetest.ui.TeacherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPanelScreen(
    viewModel: TeacherViewModel,
    onEditQuestion: (String) -> Unit,
    onAddQuestion: () -> Unit,
    onViewResults: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }

    LaunchedEffect(selectedSubject) {
        viewModel.loadQuestions(selectedSubject)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Панель учителя") },
                actions = {
                    IconButton(onClick = onViewResults) {
                        Icon(Icons.Default.List, contentDescription = "Результаты")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Выйти")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddQuestion) {
                Icon(Icons.Default.Add, contentDescription = "Добавить вопрос")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = if (selectedSubject == null) 0 else Subject.entries.indexOf(selectedSubject) + 1,
                edgePadding = 16.dp
            ) {
                Tab(
                    selected = selectedSubject == null,
                    onClick = { selectedSubject = null },
                    text = { Text("Все") }
                )
                Subject.entries.forEach { subject ->
                    Tab(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        text = { Text(subject.displayName) }
                    )
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.questions) { question ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = question.text, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = question.subject.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onEditQuestion(question.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                                }
                                IconButton(onClick = { viewModel.deleteQuestion(question.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
