package interfaces

import entity.Problem

interface ScoringStrategy {
    fun scoreFor(problem: Problem): Int
}
