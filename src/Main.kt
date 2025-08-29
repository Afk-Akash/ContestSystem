import enums.DifficultyLevel
import enums.SortBy
import enums.StrategyType
import factory.ScoringStrategyFactory
import interfaceImpl.DefaultScoringStrategy
import interfaceImpl.InMemoryProblemRepository
import interfaceImpl.InMemorySolvedProblemRepositoryImpl
import interfaceImpl.InMemoryUserRepositoryImpl
import request.FetchProblemsRequest
import response.ProblemView
import service.ContestService
import service.ProblemService
import service.UserService
import kotlin.math.roundToLong

fun readLineNotNull(prompt: String): String {
    while (true) {
        print(prompt)
        val s = readLine()
        if (!s.isNullOrBlank()) return s.trim()
        println("Please enter a value.")
    }
}

fun readLineAllowBlank(prompt: String): String {
    print(prompt)
    return readLine()?.trim().orEmpty()
}


fun readLong(prompt: String): Long {
    while (true) {
        print(prompt)
        val s = readLine()?.trim()
        try { return s!!.toLong() } catch (_: Exception) { println("Enter a valid number.") }
    }
}

fun readInt(prompt: String): Int = readLong(prompt).toInt()

fun readDifficulty(prompt: String = "Difficulty (EASY/MEDIUM/HARD): "): DifficultyLevel {
    while (true) {
        val s = readLineNotNull(prompt).uppercase()
        try { return DifficultyLevel.valueOf(s) } catch (_: Exception) { println("Choose EASY, MEDIUM or HARD.") }
    }
}

fun pickFromList(title: String, rows: List<String>): Int? {
    if (rows.isEmpty()) { println("No items."); return null }
    println(title)
    rows.forEachIndexed { idx, s -> println("${idx + 1}. $s") }
    println("0. Cancel")
    while (true) {
        val choice = readInt("Choose [0-${rows.size}]: ")
        if (choice == 0) return null
        if (choice in 1..rows.size) return choice - 1
        println("Invalid choice.")
    }
}

fun printProblemView(v: ProblemView) {
    val avg = (v.metrics.averageTimeSeconds * 10).roundToLong() / 10.0
    println("${v.name} [${v.difficulty}]  base=${v.baseScore} " +
            " tags=${v.tags.joinToString()}  | solvers=${v.metrics.solverCount}," +
            " avg=${avg}s  | id=${v.id}")
}



fun main() {
    val problemRepo = InMemoryProblemRepository()
    val userRepo = InMemoryUserRepositoryImpl()
    val solveRepo = InMemorySolvedProblemRepositoryImpl()

    val problemService = ProblemService(problemRepo, solveRepo)
    val userService = UserService(userRepo)
    val scoringStrategyFactory = ScoringStrategyFactory()
    val contestService = ContestService(
        userRepo,
        problemRepo,
        solveRepo,
        StrategyType.DEFAULT,
        problemService,
        scoringStrategyFactory
        )

    val u1 = userService.addUser("Alice", "CSE")
    val u2 = userService.addUser("Bob", "ECE")
    problemService.addProblem(
        "Two Sum",
        "Find two numbers that add to target",
        setOf("array", "hashmap"),
        DifficultyLevel.EASY,
        50
    )
    problemService.addProblem(
        "LRU Cache",
        "Design an LRU cache",
        setOf("design", "linkedlist", "hashmap"),
        DifficultyLevel.MEDIUM,
        100
    )
    problemService.addProblem(
        "Max Flow",
        "Edmonds–Karp",
        setOf("graph"),
        DifficultyLevel.HARD,
        150)

    while (true) {
        println(
            """
            
            ===== Contest System =====
            1) Add contestant
            2) Add problem
            3) List problems (with filters + stats)
            4) Solve a problem
            5) View a user's solved problems
            6) View problem stats (extension)
            7) View current leader
            8) List users
            9) Exit
            """.trimIndent()
        )
        when (readInt("Select option: ")) {
            1 -> {
                val name = readLineNotNull("User name: ")
                val dept = readLineNotNull("Department: ")
                val u = userService.addUser(name, dept)

                println("User created: ${u.name} (${u.department}) id=${u.id}")
            }

            2 -> {
                val name = readLineNotNull("Problem name: ")
                val desc = readLineNotNull("Description: ")
                val tags = readLineNotNull("Tags (comma-separated): ")
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()

                val diff = readDifficulty()
                val score = readInt("Base score: ")
                val p = problemService.addProblem(name, desc, tags, diff, score)
                println("Problem created: ${p.name} id=${p.id}")
            }

            3 -> {
                val wantFilters = readLineNotNull("Apply filters? (y/N): ").lowercase().startsWith("y")
                var req = FetchProblemsRequest()
                if (wantFilters) {
                    val diffAns = readLineNotNull("Filter by difficulty? (E/M/H/skip): ").trim().lowercase()
                    val difficulty = when (diffAns) {
                        "e" -> DifficultyLevel.EASY
                        "m" -> DifficultyLevel.MEDIUM
                        "h" -> DifficultyLevel.HARD
                        else -> null
                    }
                    val tagStr = readLineAllowBlank("Tags comma separated or blank to skip this filter: ")
                    val tags = tagStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet().ifEmpty { null }
                    val minS = readLineAllowBlank("Min score (blank to skip): ").ifBlank { null }?.toInt()
                    val maxS = readLineAllowBlank("Max score (blank to skip): ").ifBlank { null }?.toInt()
                    val sort =
                        when (readLineAllowBlank("Sort by [scoreDesc/scoreAsc/diff/name] (default scoreDesc): ").lowercase()) {
                            "scoreasc" -> SortBy.SCORE_ASC
                            "diff" -> SortBy.DIFFICULTY_ASC
                            "name" -> SortBy.NAME_ASC
                            else -> SortBy.SCORE_DESC
                        }
                    req = FetchProblemsRequest(difficulty, tags, minS, maxS, sort)
                }
                val list = problemService.fetchProblems(req)
                if (list.isEmpty()) println("No matching problems.")
                list.forEach { printProblemView(it) }
            }

            4 -> {
                val users = userService.listUsers()
                val ui = pickFromList("Users:", users.map { "${it.name} (${it.department})  id=${it.id}" }) ?: continue
                val user = users[ui]
                val problemList = problemService.fetchProblems(FetchProblemsRequest(sortBy = SortBy.NAME_ASC))
                val pi =
                    pickFromList("Problems:", problemList.map { "${it.name} [${it.difficulty}] id=${it.id}" }) ?: continue
                val problem = problemService.get(problemList[pi].id)

                val timeTaken = readLong("Time taken in seconds: ")
                contestService.solve(user.id, problem.id, timeTaken)
                println("Recorded: ${user.name} solved ${problem.name} in ${timeTaken}s.")
            }

            5 -> {
                val users = userService.listUsers()
                val ui = pickFromList("Users:", users.map { "${it.name} (${it.department})  id=${it.id}" }) ?: continue

                val solvedProblems = contestService.fetchSolvedProblems(users[ui].id)

                if (solvedProblems.isEmpty()) println("No solved problems.")
                solvedProblems.forEach { println("${it.name} [${it.difficultyLevel}]  id=${it.id}") }
            }

            6 -> {
                val problemsList = problemService.fetchProblems(FetchProblemsRequest(sortBy = SortBy.NAME_ASC))
                val problem = pickFromList("Problems:", problemsList.map { "${it.name} [${it.difficulty}]" }) ?: continue

                val problemMetric = contestService.averageSolveTimeForAProblem(problemsList[problem].id)

                val avg = (problemMetric.averageTimeSeconds * 10).roundToLong() / 10.0

                println("Stats -> solvers=${problemMetric.solverCount}, average time=${avg}s")
            }

            7 -> {
                val l = contestService.contestLeader()
                if (l == null) println("No users yet solved the any of the problem.")
                else println("Leader: ${l.user.name} (${l.user.department}) with score ${l.score}")
            }

            8 -> {
                val users = userService.listUsers()
                if (users.isEmpty()) println("No users found.")
                users.forEach { println("${it.name} (${it.department})  id=${it.id}") }
            }

            9 -> break
            else -> println("Invalid option.")
        }
    }

    println("Goodbye!")
}