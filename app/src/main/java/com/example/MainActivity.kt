package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ExamViewModel

class MainActivity : ComponentActivity() {
    private val examViewModel: ExamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                viewModel = examViewModel,
                                onStartExam = {
                                    examViewModel.startFullExam()
                                    navController.navigate("exam_active")
                                },
                                onStartCategory = { cat ->
                                    examViewModel.startCategoryPractice(cat)
                                    navController.navigate("exam_active")
                                },
                                onViewHistory = {
                                    navController.navigate("history")
                                }
                            )
                        }
                        composable("exam_active") {
                            ExamActiveScreen(
                                viewModel = examViewModel,
                                onExamSubmitted = {
                                    navController.navigate("exam_result") {
                                        popUpTo("home") { inclusive = false }
                                    }
                                },
                                onBackHome = {
                                    navController.popBackStack("home", inclusive = false)
                                }
                            )
                        }
                        composable("exam_result") {
                            ExamResultScreen(
                                viewModel = examViewModel,
                                onBackHome = {
                                    navController.popBackStack("home", inclusive = false)
                                }
                            )
                        }
                        composable("history") {
                            HistoryScreen(
                                viewModel = examViewModel,
                                onBackHome = {
                                    navController.popBackStack("home", inclusive = false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
