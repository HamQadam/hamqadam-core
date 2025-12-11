/**
 * @file src/main/kotlin/ir/hamqadam/core/features/gamification/dto/LeaderboardDtos.kt
 */
package ir.hamqadam.core.features.gamification.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO

data class LeaderboardEntryDTO(
    val user: UserSummaryDTO,
    val points: Long,
    val rank: Int
)