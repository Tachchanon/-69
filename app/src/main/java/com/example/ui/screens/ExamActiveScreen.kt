package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ExamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamActiveScreen(
    viewModel: ExamViewModel,
    onExamSubmitted: () -> Unit,
    onBackHome: () -> Unit
) {
    val questions = viewModel.questions
    val currentIndex = viewModel.currentQuestionIndex
    val userAnswers = viewModel.userAnswers
    val timeRemaining = viewModel.timeRemainingSeconds

    var showSubmitDialog by remember { mutableStateOf(false) }
    var showGridModal by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        onBackHome()
        return
    }

    val currentQ = questions[currentIndex]

    val hours = timeRemaining / 3600
    val minutes = (timeRemaining % 3600) / 60
    val seconds = timeRemaining % 60
    val timeFormatted = if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }

    val answeredCount = userAnswers.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentQ.category.title,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "ข้อที่ ${currentIndex + 1} จาก ${questions.size}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "ออก", tint = Color.White)
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (timeRemaining < 300) ErrorRed else PoliceGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = if (timeRemaining < 300) Color.White else PoliceNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timeFormatted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (timeRemaining < 300) Color.White else PoliceNavy
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.prevQuestion() },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "ก่อนหน้า")
                    }

                    Button(
                        onClick = { showGridModal = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PoliceNavyLight)
                    ) {
                        Icon(imageVector = Icons.Default.GridView, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "ตอบแล้ว $answeredCount/${questions.size}", color = Color.White)
                    }

                    if (currentIndex < questions.size - 1) {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "ถัดไป")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                        }
                    } else {
                        Button(
                            onClick = { showSubmitDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "ส่งข้อสอบ")
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Badge(containerColor = PoliceGold.copy(alpha = 0.2f)) {
                                Text(
                                    text = currentQ.category.title,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = PoliceNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "ข้อ ${currentIndex + 1}/${questions.size}",
                                color = PoliceTextSecondary,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = currentQ.questionText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 24.sp
                        )
                    }
                }
            }

            val optionLetters = listOf("ก", "ข", "ค", "ง")
            items(currentQ.options.size) { optIndex ->
                val isSelected = userAnswers[currentIndex] == optIndex
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectAnswer(currentIndex, optIndex) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) PoliceNavy.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) PoliceNavy else Color.LightGray.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) PoliceNavy else Color.LightGray.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLetters.getOrElse(optIndex) { "${optIndex + 1}" },
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else PoliceTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = currentQ.options[optIndex],
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.selectAnswer(currentIndex, optIndex) }
                        )
                    }
                }
            }
        }
    }

    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text(text = "ยืนยันการส่งข้อสอบ?") },
            text = {
                Column {
                    Text(text = "คุณทำข้อสอบไปแล้ว $answeredCount จาก ${questions.size} ข้อ")
                    if (answeredCount < questions.size) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ ยังมีข้อที่ไม่ได้ตอบอีก ${questions.size - answeredCount} ข้อ คุณต้องการส่งเลยหรือไม่?",
                            color = ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        viewModel.submitExam()
                        onExamSubmitted()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text(text = "ยืนยันส่งข้อสอบ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text(text = "ตรวจสอบต่อ")
                }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(text = "ต้องการออกจากหน้าสอบ?") },
            text = { Text(text = "ข้อมูลการทำข้อสอบปัจจุบันจะไม่ถูกบันทึกหากยังไม่กดส่งข้อสอบ") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onBackHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text(text = "ออกจากสอบ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(text = "ทำต่อ")
                }
            }
        )
    }

    if (showGridModal) {
        AlertDialog(
            onDismissRequest = { showGridModal = false },
            title = { Text(text = "รายการข้อสอบทั้งหมด (${questions.size} ข้อ)") },
            text = {
                Box(modifier = Modifier.height(350.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(questions) { index, _ ->
                            val isAnswered = userAnswers.containsKey(index)
                            val isCurrent = index == currentIndex
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isCurrent -> PoliceGold
                                            isAnswered -> SuccessGreen.copy(alpha = 0.2f)
                                            else -> Color.LightGray.copy(alpha = 0.3f)
                                        }
                                    )
                                    .border(
                                        width = if (isCurrent) 2.dp else 0.dp,
                                        color = PoliceNavy,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        viewModel.jumpToQuestion(index)
                                        showGridModal = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isCurrent) PoliceNavy else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showGridModal = false }) {
                    Text(text = "ปิดหน้าต่าง")
                }
            }
        )
    }
}
