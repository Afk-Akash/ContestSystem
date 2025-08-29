package interfaceImpl

import enums.DifficultyLevel
import interfaces.ScoringStrategy
import request.ScoringContext

class DefaultScoringStrategy : ScoringStrategy {

    override fun scoreFor(context: ScoringContext): Int {
        val problem = context.problem
        val bonus = when (problem.difficultyLevel) {
            DifficultyLevel.EASY -> 0
            DifficultyLevel.MEDIUM -> 10
            DifficultyLevel.HARD -> 20
        }

        return problem.baseScore + bonus
    }
}