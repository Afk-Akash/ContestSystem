package interfaces

import entity.Problem

interface ProblemRepository {
    fun add(problem: Problem)
    fun get(id: String): Problem
    fun listAll(): List<Problem>
}
