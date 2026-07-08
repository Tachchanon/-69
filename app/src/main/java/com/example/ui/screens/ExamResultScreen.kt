package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.model.ExamCategory
import com.example.ui.theme.*
import com.example.viewmodel.ExamViewModel

data class CatStat(val category: ExamCategory, val correct: Int, val total: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamResultScreen(
    viewModel: ExamViewModel,
    onBackHome: () -> Unit
) {
    val result = viewModel.lastResult
    val questions = viewModel.questions
    val userAnswers = viewModel.userAnswers

    var selectedTab by remember { mutableStateOf(0) }

    if (result == null) {
        onBackHome()
        return
    }

    val minutes = result.timeSpentSeconds / 60
    val seconds = result.timeSpentSeconds % 60

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "ผลการสอบและวิเคราะห์จุดอ่อน", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "กลับหน้าหลัก", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(text = "📊 คะแนนและวิเคราะห์จุดอ่อน", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(text = "📚 เฉลยละเอียด (${questions.size} ข้อ)", fontWeight = FontWeight.Bold) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (result.isPassed) SuccessGreen.copy(alpha = 0.1f) else ErrorRed.copy(alpha = 0.1f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(CircleShape)
                                        .background(if (result.isPassed) SuccessGreen else ErrorRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (result.isPassed) Icons.Default.EmojiEvents else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = if (result.isPassed) "🎉 ผ่านเกณฑ์มาตรฐาน (>= 60%)" else "⚠️ ไม่ผ่านเกณฑ์มาตรฐาน (< 60%)",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (result.isPassed) SuccessGreen else ErrorRed
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "${result.score} / ${result.totalQuestions} คะแนน",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "คิดเป็น %.1f%% • ใช้เวลา ${minutes} นาที ${seconds} วินาที".format(result.percentage),
                                    fontSize = 14.sp,
                                    color = PoliceTextSecondary
                                )
                            }
                        }
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = PoliceNavy)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "การวิเคราะห์จุดอ่อนรายหมวดวิชา",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ระบุหมวดที่ทำคะแนนได้น้อยเพื่อให้คุณนำไปพัฒนาได้อย่างแม่นยำ",
                            fontSize = 13.sp,
                            color = PoliceTextSecondary
                        )
                    }

                    val catStats = listOf(
                        CatStat(ExamCategory.MATH, result.mathScore, result.mathTotal),
                        CatStat(ExamCategory.THAI, result.thaiScore, result.thaiTotal),
                        CatStat(ExamCategory.ENGLISH, result.englishScore, result.englishTotal),
                        CatStat(ExamCategory.LAW, result.lawScore, result.lawTotal),
                        CatStat(ExamCategory.IT, result.itScore, result.itTotal),
                        CatStat(ExamCategory.SOCIAL, result.socialScore, result.socialTotal)
                    ).filter { it.total > 0 }

                    items(catStats) { stat ->
                        val cat = stat.category
                        val correct = stat.correct
                        val total = stat.total
                        val pct = if (total > 0) (correct.toFloat() / total) * 100f else 0f
                        val isWeak = pct < 60f

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cat.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isWeak) ErrorRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "$correct/$total (%.0f%%)".format(pct),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (isWeak) ErrorRed else SuccessGreen
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (isWeak) ErrorRed else SuccessGreen,
                                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                                )

                                if (isWeak) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "💡 จุดอ่อนที่ควรพัฒนา: หมวดนี้ได้คะแนนต่ำกว่า 60% ควรทบทวนเนื้อหาและฝึกทำโจทย์เพิ่มเติมในหมวด ${cat.title}",
                                        fontSize = 12.sp,
                                        color = ErrorRed
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = onBackHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Home, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "กลับสู่หน้าหลัก", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(questions) { index, q ->
                        val chosen = userAnswers[index]
                        val isCorrect = chosen == q.correctAnswerIndex

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isCorrect) SuccessGreen.copy(alpha = 0.5f) else ErrorRed.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Badge(
                                        containerColor = if (isCorrect) SuccessGreen.copy(alpha = 0.2f) else ErrorRed.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = if (isCorrect) "✓ ตอบถูก" else "✗ ตอบผิด",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = if (isCorrect) SuccessGreen else ErrorRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        text = "ข้อที่ ${index + 1}",
                                        fontSize = 13.sp,
                                        color = PoliceTextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = q.questionText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                q.options.forEachIndexed { optIdx, optText ->
                                    val isOptCorrect = optIdx == q.correctAnswerIndex
                                    val isOptChosen = optIdx == chosen

                                    val bg = when {
                                        isOptCorrect -> SuccessGreen.copy(alpha = 0.15f)
                                        isOptChosen && !isOptCorrect -> ErrorRed.copy(alpha = 0.15f)
                                        else -> Color.Transparent
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${listOf("ก", "ข", "ค", "ง")[optIdx]}. ",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOptCorrect) SuccessGreen else if (isOptChosen) ErrorRed else PoliceTextPrimary
                                            )
                                            Text(
                                                text = optText,
                                                modifier = Modifier.weight(1f),
                                                color = if (isOptCorrect) SuccessGreen else if (isOptChosen) ErrorRed else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isOptCorrect) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = SuccessGreen)
                                            } else if (isOptChosen) {
                                                Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = ErrorRed)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PoliceNavy.copy(alpha = 0.05f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "📖 เฉลยละเอียด:",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = PoliceNavy
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = q.explanation,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
