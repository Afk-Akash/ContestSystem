package interfaceImpl

import entity.Problem
import interfaces.ProblemRepository
import kotlin.collections.iterator

class InMemoryProblemRepository : ProblemRepository {
    private val problems = LinkedHashMap<String, Problem>()


    override fun add(problem: Problem) {
        problems[problem.id] = problem
    }

    override fun get(id: String): Problem {
        val problem = problems[id]

        if (problem == null) throw RuntimeException("Problem not found with given id: $id")

        return problem
    }

    override fun listAll(): List<Problem> {
        val problemList = mutableListOf<Problem>()

        for(problem in problems){
            problemList.add(problem.value)
        }
        return problemList
    }
}