package entity

import java.time.LocalDateTime

data class SolvedQuestions(
    val userId: String,
    val problemId: String,
    val solvedAt: LocalDateTime,
    val timeTakenSeconds: Long
)