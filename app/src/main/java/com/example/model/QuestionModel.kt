package com.example.model

enum class ExamCategory(val title: String, val code: String) {
    MATH("ความสามารถทั่วไป (คณิตศาสตร์/ตรรกะ)", "MATH"),
    THAI("ภาษาไทย", "THAI"),
    ENGLISH("ภาษาอังกฤษ", "ENGLISH"),
    LAW("กฎหมายที่เกี่ยวข้อง", "LAW"),
    IT("คอมพิวเตอร์และเทคโนโลยีสารสนเทศ", "IT"),
    SOCIAL("สังคม วัฒนธรรม จริยธรรม", "SOCIAL")
}

data class Question(
    val id: Int,
    val category: ExamCategory,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int, // 0 to 3
    val explanation: String
)
