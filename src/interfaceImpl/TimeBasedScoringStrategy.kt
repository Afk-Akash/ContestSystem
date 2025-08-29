package interfaceImpl

import entity.Problem
import enums.DifficultyLevel
import interfaces.ScoringStrategy

class TimeBasedScoringStrategy  : ScoringStrategy {

    override fun scoreFor(problem: Problem): Int {
        val bonus = when (problem.difficultyLevel) {
            DifficultyLevel.EASY -> 0
            DifficultyLevel.MEDIUM -> 10
            DifficultyLevel.HARD -> 20
        }

        return problem.baseScore + bonus
    }
}