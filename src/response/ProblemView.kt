package response

import enums.DifficultyLevel


data class ProblemView(
    val id: String,
    val name: String,
    val description: String,
    val tags: Set<String>,
    val difficulty: DifficultyLevel,
    val baseScore: Int,
    val metrics: ProblemMetrics      // <-- extension data included in fetch list
)