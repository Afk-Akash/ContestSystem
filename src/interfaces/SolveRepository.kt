package interfaces

import entity.SolvedQuestions

interface SolveRepository {
    fun add(record: SolvedQuestions)
    fun hasSolved(userId: String, problemId: String): Boolean
    fun forUser(userId: String): List<SolvedQuestions>
    fun forProblem(problemId: String): List<SolvedQuestions>
}