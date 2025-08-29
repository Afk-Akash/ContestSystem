package request

import entity.Problem

data class ScoringContext(
    val problem: Problem,
    val timeTakenSeconds: Long
)