package factory

import enums.StrategyType
import interfaceImpl.DefaultScoringStrategy
import interfaceImpl.TimeBasedScoringStrategy
import interfaces.ScoringStrategy

class ScoringStrategyFactory {
    fun getStrategy(type: StrategyType): ScoringStrategy {
        return when (type) {
            StrategyType.DEFAULT -> DefaultScoringStrategy()
            StrategyType.TIME_BASED -> TimeBasedScoringStrategy()
        }
    }
}