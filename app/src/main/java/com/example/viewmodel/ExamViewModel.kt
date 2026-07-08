package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExamEntity
import com.example.data.ExamRepository
import com.example.model.ExamCategory
import com.example.model.Question
import com.example.model.QuestionBank
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Timer
import kotlin.concurrent.timerTask

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExamRepository

    init {
        val dao = AppDatabase.getDatabase(application).examDao()
        repository = ExamRepository(dao)
    }

    val allHistory: StateFlow<List<ExamEntity>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var questions: List<Question> = emptyList()
        private set

    var currentQuestionIndex = 0
        private set

    var userAnswers = mutableMapOf<Int, Int>() // questionIndex -> chosenOptionIndex
        private set

    var timeRemainingSeconds: Long = 10800 // 3 hours = 180 mins = 10800 seconds
        private set

    var isExamActive = false
        private set

    var isExamFinished = false
        private set

    var lastResult: ExamResultData? = null
        private set

    private var timer: Timer? = null

    fun startFullExam() {
        questions = QuestionBank.getFullExam150()
        currentQuestionIndex = 0
        userAnswers.clear()
        timeRemainingSeconds = 10800 // 3 hours
        isExamActive = true
        isExamFinished = false
        lastResult = null
        startTimer()
    }

    fun startCategoryPractice(category: ExamCategory) {
        val all = QuestionBank.getFullExam150()
        questions = all.filter { it.category == category }
        currentQuestionIndex = 0
        userAnswers.clear()
        timeRemainingSeconds = (questions.size * 72).toLong()
        isExamActive = true
        isExamFinished = false
        lastResult = null
        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()
        timer = Timer().apply {
            scheduleAtFixedRate(timerTask {
                if (timeRemainingSeconds > 0) {
                    timeRemainingSeconds--
                } else {
                    android.os.Handler(getApplication<Application>().mainLooper).post {
                        submitExam()
                    }
                    cancel()
                }
            }, 1000, 1000)
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        userAnswers[questionIndex] = optionIndex
    }

    fun nextQuestion() {
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
        }
    }

    fun prevQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--
        }
    }

    fun jumpToQuestion(index: Int) {
        if (index in questions.indices) {
            currentQuestionIndex = index
        }
    }

    fun submitExam() {
        timer?.cancel()
        timer = null
        isExamActive = false
        isExamFinished = true

        val totalQ = questions.size
        var score = 0
        var mathCorrect = 0
        var mathTotal = 0
        var thaiCorrect = 0
        var thaiTotal = 0
        var engCorrect = 0
        var engTotal = 0
        var lawCorrect = 0
        var lawTotal = 0
        var itCorrect = 0
        var itTotal = 0
        var socialCorrect = 0
        var socialTotal = 0

        questions.forEachIndexed { index, q ->
            val chosen = userAnswers[index]
            val isCorrect = chosen == q.correctAnswerIndex
            if (isCorrect) score++

            when (q.category) {
                ExamCategory.MATH -> {
                    mathTotal++
                    if (isCorrect) mathCorrect++
                }
                ExamCategory.THAI -> {
                    thaiTotal++
                    if (isCorrect) thaiCorrect++
                }
                ExamCategory.ENGLISH -> {
                    engTotal++
                    if (isCorrect) engCorrect++
                }
                ExamCategory.LAW -> {
                    lawTotal++
                    if (isCorrect) lawCorrect++
                }
                ExamCategory.IT -> {
                    itTotal++
                    if (isCorrect) itCorrect++
                }
                ExamCategory.SOCIAL -> {
                    socialTotal++
                    if (isCorrect) socialCorrect++
                }
            }
        }

        val timeSpent = if (questions.size == 150) (10800 - timeRemainingSeconds) else ((questions.size * 72) - timeRemainingSeconds).coerceAtLeast(0)

        val result = ExamResultData(
            title = if (questions.size == 150) "สอบจำลอง 150 ข้อ (3 ชั่วโมง)" else "ฝึกซ้อมหมวด: ${questions.firstOrNull()?.category?.title ?: ""}",
            score = score,
            totalQuestions = totalQ,
            timeSpentSeconds = timeSpent,
            mathScore = mathCorrect,
            mathTotal = mathTotal,
            thaiScore = thaiCorrect,
            thaiTotal = thaiTotal,
            englishScore = engCorrect,
            englishTotal = engTotal,
            lawScore = lawCorrect,
            lawTotal = lawTotal,
            itScore = itCorrect,
            itTotal = itTotal,
            socialScore = socialCorrect,
            socialTotal = socialTotal
        )
        lastResult = result

        viewModelScope.launch {
            repository.insertRecord(
                ExamEntity(
                    title = result.title,
                    score = score,
                    totalQuestions = totalQ,
                    timeSpentSeconds = timeSpent,
                    mathScore = mathCorrect,
                    thaiScore = thaiCorrect,
                    englishScore = engCorrect,
                    lawScore = lawCorrect,
                    itScore = itCorrect,
                    socialScore = socialCorrect
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }
}

data class ExamResultData(
    val title: String,
    val score: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Long,
    val mathScore: Int,
    val mathTotal: Int,
    val thaiScore: Int,
    val thaiTotal: Int,
    val englishScore: Int,
    val englishTotal: Int,
    val lawScore: Int,
    val lawTotal: Int,
    val itScore: Int,
    val itTotal: Int,
    val socialScore: Int,
    val socialTotal: Int
) {
    val percentage: Float get() = if (totalQuestions > 0) (score.toFloat() / totalQuestions) * 100f else 0f
    val isPassed: Boolean get() = percentage >= 60f
}
