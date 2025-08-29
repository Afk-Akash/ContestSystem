package interfaceImpl

import enums.DifficultyLevel
import interfaces.ScoringStrategy
import request.ScoringContext
import kotlin.math.max
import kotlin.math.min

class TimeBasedScoringStrategy  : ScoringStrategy {

    override fun scoreFor(context: ScoringContext): Int {
        val base = context.problem.baseScore
        val difficultyBonus = when (context.problem.difficultyLevel) {
            DifficultyLevel.EASY -> 0
            DifficultyLevel.MEDIUM -> 10
            DifficultyLevel.HARD -> 20
        }
        val penalty = (context.timeTakenSeconds / 60).toInt()

        return max((base + difficultyBonus - penalty), 0)
    }
}