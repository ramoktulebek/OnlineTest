package com.example.onlinetest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinetest.data.QuestionRepository
import com.example.onlinetest.data.ResultRepository
import com.example.onlinetest.data.models.Question
import com.example.onlinetest.data.models.QuizResult
import com.example.onlinetest.data.models.Subject
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherUiState(
    val questions: List<Question> = emptyList(),
    val results: List<QuizResult> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedSubject: Subject? = null
)

class TeacherViewModel(
    private val questionRepository: QuestionRepository = QuestionRepository,
    private val resultRepository: ResultRepository = ResultRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(TeacherUiState())
    val uiState: StateFlow<TeacherUiState> = _uiState.asStateFlow()

    fun loadQuestions(subject: Subject?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedSubject = subject) }
            val questions = questionRepository.getAllQuestions(subject)
            _uiState.update { it.copy(questions = questions, isLoading = false) }
        }
    }

    fun loadAllResults() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val results = resultRepository.getAllResults()
            _uiState.update { it.copy(results = results, isLoading = false) }
        }
    }

    fun saveQuestion(text: String, options: List<String>, correctIndex: Int, subject: Subject, userId: String, questionId: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val question = Question(
                id = questionId,
                text = text,
                options = options,
                correctAnswerIndex = correctIndex,
                subject = subject,
                createdBy = userId,
                createdAt = Timestamp.now()
            )
            questionRepository.saveQuestion(question)
                .onSuccess { loadQuestions(_uiState.value.selectedSubject) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
        }
    }

    fun deleteQuestion(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            questionRepository.deleteQuestion(id)
                .onSuccess { loadQuestions(_uiState.value.selectedSubject) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
        }
    }
}
