package service

import entity.LeaderInfo
import entity.Problem
import entity.SolvedQuestions
import entity.User
import interfaceImpl.DefaultScoringStrategy
import interfaces.ProblemRepository
import interfaces.ScoringStrategy
import interfaces.SolveRepository
import interfaces.UserRepository
import response.ProblemMetrics
import java.time.LocalDateTime

class ContestService(
    private val users: UserRepository,
    private val problems: ProblemRepository,
    private val solves: SolveRepository,
    private val scoring: ScoringStrategy = DefaultScoringStrategy(),
    private val problemService: ProblemService
) {
    fun solve(userId: String, problemId: String, timeTakenSeconds: Long) {
        users.get(userId)

        problems.get(problemId)
        if (solves.hasSolved(userId, problemId)) throw RuntimeException("User $userId already solved problem $problemId")
        val now = LocalDateTime.now()
        solves.add(SolvedQuestions(userId = userId,problemId = problemId, solvedAt = now, timeTakenSeconds = timeTakenSeconds))
    }

    fun fetchSolvedProblems(userId: String): List<Problem> {
        users.get(userId)
        val ids = solves.forUser(userId).map { it.problemId }.toSet()
        return problems.listAll().filter { it.id in ids }
    }

    fun scoreOf(userId: String): Int {
        users.get(userId)
        return solves.forUser(userId).sumOf { scoring.scoreFor(problems.get(it.problemId)) }
    }

    fun contestLeader(): LeaderInfo? {
        val users = users.listAll()
        if (users.isEmpty()) return null
        var maxi = 0
        var leaderUser: User = users[0]

        users.forEach { user ->
            val score = scoreOf(user.id)
            if(score > maxi){
                maxi = score
                leaderUser = user
            }

        }
        if(maxi == 0) return null
        return LeaderInfo(leaderUser, maxi)
    }

    fun averageSolveTimeForAProblem(problemId: String): ProblemMetrics {
        return problemService.averageSolveTimeForAProblem(problemId)
    }
}