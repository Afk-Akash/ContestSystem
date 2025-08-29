package service

import entity.LeaderInfo
import entity.Problem
import entity.SolvedQuestions
import entity.User
import enums.StrategyType
import factory.ScoringStrategyFactory
import interfaceImpl.DefaultScoringStrategy
import interfaces.ProblemRepository
import interfaces.ScoringStrategy
import interfaces.SolveRepository
import interfaces.UserRepository
import request.ScoringContext
import response.ProblemMetrics
import java.time.LocalDateTime

class ContestService(
    private val userRepository: UserRepository,
    private val problemRepository: ProblemRepository,
    private val solveRepository: SolveRepository,
    private val strategyType: StrategyType = StrategyType.DEFAULT,
    private val problemService: ProblemService,
    private val scoringStrategyFactory: ScoringStrategyFactory
) {
    private val scoringStrategy: ScoringStrategy = scoringStrategyFactory.getStrategy(strategyType)

    fun solve(userId: String, problemId: String, timeTakenSeconds: Long) {
        userRepository.get(userId)

        problemRepository.get(problemId)
        if (solveRepository.hasSolved(
                userId,
                problemId
            )
        ) throw RuntimeException("User $userId already solved problem $problemId")
        val now = LocalDateTime.now()
        solveRepository.add(
            SolvedQuestions(
                userId = userId,
                problemId = problemId,
                solvedAt = now,
                timeTakenSeconds = timeTakenSeconds
            )
        )
    }

    fun fetchSolvedProblems(userId: String): List<Problem> {
        userRepository.get(userId)
        val ids = solveRepository.forUser(userId).map { it.problemId }.toSet()
        return problemRepository.listAll().filter { it.id in ids }
    }

    fun scoreOf(userId: String): Int {
        userRepository.get(userId)
        return solveRepository.forUser(userId).sumOf { solve ->
            val problem = problemRepository.get(solve.problemId)
            scoringStrategy.scoreFor(ScoringContext(problem, solve.timeTakenSeconds))
        }
    }


    fun contestLeader(): LeaderInfo? {
        val users = userRepository.listAll()
        if (users.isEmpty()) return null
        var maxi = 0
        var leaderUser: User = users[0]

        users.forEach { user ->
            val score = scoreOf(user.id)
            if (score > maxi) {
                maxi = score
                leaderUser = user
            }

        }
        if (maxi == 0) return null
        return LeaderInfo(leaderUser, maxi)
    }

    fun averageSolveTimeForAProblem(problemId: String): ProblemMetrics {
        return problemService.averageSolveTimeForAProblem(problemId)
    }
}