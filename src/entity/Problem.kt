package entity

import enums.DifficultyLevel
import java.util.UUID

data class Problem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val tags: Set<String>,
    val difficultyLevel: DifficultyLevel,
    val baseScore: Int
)