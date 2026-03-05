package com.example.onlinetest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.onlinetest.ui.AuthViewModel
import com.example.onlinetest.ui.QuizViewModel
import com.example.onlinetest.ui.TeacherViewModel
import com.example.onlinetest.ui.screens.*
import com.example.onlinetest.ui.theme.OnlineTestTheme

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object SubjectSelection : Screen("subject_selection")
    object Quiz : Screen("quiz")
    object Result : Screen("result")
    object MyResults : Screen("my_results")
    object TeacherPanel : Screen("teacher_panel")
    object QuestionEditor : Screen("question_editor/{id}") {
        fun createRoute(id: String) = "question_editor/$id"
    }
    object StudentsResults : Screen("students_results")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            OnlineTestTheme {
                val navController = rememberNavController()

                val authViewModel: AuthViewModel = viewModel()
                val quizViewModel: QuizViewModel = viewModel()
                val teacherViewModel: TeacherViewModel = viewModel()

                val authState by authViewModel.uiState.collectAsState()
                val quizState by quizViewModel.uiState.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = if (authState.isAuthenticated) {
                        if (authState.user?.role == "teacher") Screen.TeacherPanel.route else Screen.SubjectSelection.route
                    } else Screen.Auth.route
                ) {
                    composable(Screen.Auth.route) {
                        AuthScreen(authViewModel) { role ->
                            val destination =
                                if (role == "teacher") Screen.TeacherPanel.route else Screen.SubjectSelection.route
                            navController.navigate(destination) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                            }
                        }
                    }

                    // Student Flow
                    composable(Screen.SubjectSelection.route) {
                        @OptIn(ExperimentalMaterial3Api::class)
                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    title = { Text("Выбор предмета") },
                                    actions = {
                                        IconButton(onClick = { navController.navigate(Screen.MyResults.route) }) {
                                            Icon(Icons.Filled.History, contentDescription = "Мои результаты")
                                        }
                                        IconButton(onClick = {
                                            authViewModel.logout()
                                            navController.navigate(Screen.Auth.route) { popUpTo(0) }
                                        }) {
                                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Выйти")
                                        }
                                    }
                                )
                            }
                        ) { padding ->
                            Surface(modifier = Modifier.padding(padding)) {
                                SubjectScreen(
                                    onSubjectSelected = { subject ->
                                        quizViewModel.startQuiz(subject)
                                        navController.navigate(Screen.Quiz.route)
                                    }
                                )
                            }
                        }
                    }

                    composable(Screen.Quiz.route) {
                        QuizScreen(
                            state = quizState,
                            onOptionSelected = { quizViewModel.selectOption(it) },
                            onNextClicked = {
                                val isLast = quizState.currentQuestionIndex == quizState.questions.size - 1
                                quizViewModel.nextQuestion(authState.user)
                                if (isLast) navController.navigate(Screen.Result.route)
                            },
                            onBackClicked = {
                                quizViewModel.clearSubject()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Screen.Result.route) {
                        ResultScreen(
                            state = quizState,
                            onTryAgain = {
                                quizViewModel.resetQuiz()
                                navController.navigate(Screen.Quiz.route) {
                                    popUpTo(Screen.SubjectSelection.route)
                                }
                            },
                            onChooseSubject = {
                                quizViewModel.clearSubject()
                                navController.navigate(Screen.SubjectSelection.route) {
                                    popUpTo(Screen.SubjectSelection.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.MyResults.route) {
                        MyResultsScreen(userId = authState.user?.uid ?: "") {
                            navController.popBackStack()
                        }
                    }

                    // Teacher Flow
                    composable(Screen.TeacherPanel.route) {
                        TeacherPanelScreen(
                            viewModel = teacherViewModel,
                            onEditQuestion = { id -> navController.navigate(Screen.QuestionEditor.createRoute(id)) },
                            onAddQuestion = { navController.navigate(Screen.QuestionEditor.createRoute("new")) },
                            onViewResults = { navController.navigate(Screen.StudentsResults.route) },
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate(Screen.Auth.route) { popUpTo(0) }
                            }
                        )
                    }

                    composable(
                        route = Screen.QuestionEditor.route,
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id")
                        QuestionEditorScreen(
                            viewModel = teacherViewModel,
                            questionId = if (id == "new") null else id,
                            userId = authState.user?.uid ?: "",
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.StudentsResults.route) {
                        StudentsResultsScreen(teacherViewModel) {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}