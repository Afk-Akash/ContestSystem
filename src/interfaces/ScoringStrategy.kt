package interfaces

import entity.Problem
import request.ScoringContext

interface ScoringStrategy {
    fun scoreFor(context: ScoringContext): Int
}
