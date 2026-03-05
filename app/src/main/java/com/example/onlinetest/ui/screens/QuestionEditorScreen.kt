package com.example.onlinetest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.onlinetest.data.models.Subject
import com.example.onlinetest.ui.TeacherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionEditorScreen(
    viewModel: TeacherViewModel,
    questionId: String?,
    userId: String,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val existingQuestion = state.questions.find { it.id == questionId }

    var text by remember { mutableStateOf(existingQuestion?.text ?: "") }
    var options by remember { mutableStateOf(existingQuestion?.options ?: listOf("", "", "", "")) }
    var correctIndex by remember { mutableIntStateOf(existingQuestion?.correctAnswerIndex ?: 0) }
    var subject by remember { mutableStateOf(existingQuestion?.subject ?: Subject.HISTORY) }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (questionId == null) "Новый вопрос" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = subject.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Предмет") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    Subject.entries.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.displayName) },
                            onClick = {
                                subject = s
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Текст вопроса") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Text("Варианты ответов:", style = MaterialTheme.typography.titleMedium)
            options.forEachIndexed { index, option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = correctIndex == index,
                        onClick = { correctIndex = index }
                    )
                    OutlinedTextField(
                        value = option,
                        onValueChange = { newValue ->
                            val newOptions = options.toMutableList()
                            newOptions[index] = newValue
                            options = newOptions
                        },
                        label = { Text("Вариант ${index + 1}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.saveQuestion(text, options, correctIndex, subject, userId, questionId ?: "")
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = text.isNotBlank() && options.all { it.isNotBlank() }
            ) {
                Text("Сохранить")
            }
        }
    }
}
