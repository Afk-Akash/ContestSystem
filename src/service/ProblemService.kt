package service

import entity.Problem
import enums.DifficultyLevel
import enums.SortBy
import interfaces.ProblemRepository
import interfaces.SolveRepository
import request.FetchProblemsRequest
import response.ProblemMetrics
import response.ProblemView

class ProblemService(
    private val repo: ProblemRepository,
    private val solveRepo: SolveRepository
) {
    fun get(id: String) = repo.get(id)

    fun addProblem(
        name: String,
        description: String,
        tags: Set<String>,
        difficulty: DifficultyLevel,
        baseScore: Int
    ): Problem {
        val p = Problem(name = name, description = description, tags = tags, difficultyLevel = difficulty, baseScore = baseScore)
        repo.add(p)
        return p
    }

    // Extension: fetch returns ProblemView including solver count & avg time
    fun fetchProblems(req: FetchProblemsRequest): List<ProblemView> {
        var list = repo.listAll()

        req.difficulty?.let { d -> list = list.filter { it.difficultyLevel == d } }
        req.tagsAnyOf?.let { q -> if (q.isNotEmpty()) list = list.filter { it.tags.intersect(q).isNotEmpty() } }
        req.minScore?.let { min -> list = list.filter { it.baseScore >= min } }
        req.maxScore?.let { max -> list = list.filter { it.baseScore <= max } }

        list = when (req.sortBy) {
            SortBy.SCORE_DESC -> list.sortedByDescending { it.baseScore }
            SortBy.SCORE_ASC -> list.sortedBy { it.baseScore }
            SortBy.DIFFICULTY_ASC -> list.sortedBy { it.difficultyLevel }
            SortBy.NAME_ASC -> list.sortedBy { it.name.lowercase() }
            else -> throw IllegalArgumentException("Illegal sort request")
        }

        return list.map { p ->
            val records = solveRepo.forProblem(p.id)
            val avg = if (records.isEmpty()) 0.0 else records.map { it.timeTakenSeconds }.average()
            ProblemView(
                id = p.id,
                name = p.name,
                description = p.description,
                tags = p.tags,
                difficulty = p.difficultyLevel,
                baseScore = p.baseScore,
                metrics = ProblemMetrics(records.size, avg)
            )
        }
    }

    fun averageSolveTimeForAProblem(problemId: String): ProblemMetrics {
//        repo.get(problemId)
        val rec = solveRepo.forProblem(problemId)
        val avg = if (rec.isEmpty()) 0.0 else rec.map { it.timeTakenSeconds }.average()
        return ProblemMetrics(rec.size, avg)
    }
}