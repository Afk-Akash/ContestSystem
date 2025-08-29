package request

import enums.DifficultyLevel
import enums.SortBy

data class FetchProblemsRequest(
    val difficulty: DifficultyLevel? = null,
    val tagsAnyOf: Set<String>? = null,
    val minScore: Int? = null,
    val maxScore: Int? = null,
    val sortBy: SortBy = SortBy.SCORE_DESC
)