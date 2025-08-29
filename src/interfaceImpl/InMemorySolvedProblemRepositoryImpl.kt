package interfaceImpl

import entity.SolvedQuestions
import interfaces.SolveRepository

class InMemorySolvedProblemRepositoryImpl : SolveRepository {
    private val solves = mutableListOf<SolvedQuestions>()


    override fun add(record: SolvedQuestions) {
        solves += record
    }

    override fun hasSolved(userId: String, problemId: String): Boolean {
        solves.forEach { solvedQsn ->
            if (solvedQsn.userId == userId && solvedQsn.problemId == problemId) return true
        }
        return false
    }

    override fun forUser(userId: String): List<SolvedQuestions> {
        return solves.filter { it.userId == userId }
    }

    override fun forProblem(problemId: String): List<SolvedQuestions> {
        return solves.filter { it.problemId == problemId }
    }
}