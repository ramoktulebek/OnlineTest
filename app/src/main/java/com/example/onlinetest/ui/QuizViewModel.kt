package com.example.onlinetest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinetest.data.QuestionRepository
import com.example.onlinetest.data.ResultRepository
import com.example.onlinetest.data.models.Question
import com.example.onlinetest.data.models.QuizResult
import com.example.onlinetest.data.models.Subject
import com.example.onlinetest.data.models.User
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val userAnswers: List<Int?> = emptyList(),
    val score: Int = 0,
    val isQuizFinished: Boolean = false,
    val selectedSubject: Subject? = null,
    val isLoading: Boolean = false
)

class QuizViewModel(
    private val resultRepository: ResultRepository = ResultRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun startQuiz(subject: Subject) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedSubject = subject) }
            val questions = QuestionRepository.getQuestions(subject)
            _uiState.update {
                it.copy(
                    questions = questions,
                    userAnswers = List(questions.size) { null },
                    currentQuestionIndex = 0,
                    selectedOptionIndex = null,
                    score = 0,
                    isQuizFinished = false,
                    isLoading = false
                )
            }
        }
    }

    fun selectOption(index: Int) {
        _uiState.update { currentState ->
            val updatedAnswers = currentState.userAnswers.toMutableList()
            updatedAnswers[currentState.currentQuestionIndex] = index
            currentState.copy(
                selectedOptionIndex = index,
                userAnswers = updatedAnswers
            )
        }
    }

    fun nextQuestion(user: User?) {
        val currentState = _uiState.value
        val isLastQuestion = currentState.currentQuestionIndex == currentState.questions.size - 1
        
        if (isLastQuestion) {
            var finalScore = 0
            currentState.questions.forEachIndexed { index, question ->
                if (currentState.userAnswers[index] == question.correctAnswerIndex) {
                    finalScore++
                }
            }
            _uiState.update { it.copy(score = finalScore, isQuizFinished = true) }
            
            // Save result if user is logged in
            if (user != null) {
                saveResult(user, finalScore, currentState.questions.size, currentState.selectedSubject?.displayName ?: "")
            }
        } else {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = currentState.currentQuestionIndex + 1,
                    selectedOptionIndex = null
                )
            }
        }
    }

    private fun saveResult(user: User, score: Int, total: Int, subject: String) {
        viewModelScope.launch {
            val result = QuizResult(
                userId = user.uid,
                userName = user.name,
                userEmail = user.email,
                subject = subject,
                score = score,
                total = total,
                createdAt = Timestamp.now()
            )
            resultRepository.saveResult(result)
        }
    }

    fun resetQuiz() {
        _uiState.value.selectedSubject?.let { startQuiz(it) }
    }

    fun clearSubject() {
        _uiState.update { QuizUiState() }
    }
}
