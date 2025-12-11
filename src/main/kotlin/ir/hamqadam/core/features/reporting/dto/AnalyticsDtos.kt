/**
 * @file src/main/kotlin/ir/hamqadam/core/features/reporting/dto/AnalyticsDtos.kt
 */
package ir.hamqadam.core.features.reporting.dto

import java.math.BigDecimal
import java.util.UUID

data class ProjectAnalyticsDTO(
    val projectId: UUID,
    val totalTasks: Int,
    val completedTasks: Int,
    val progressPercentage: Double,
    val totalBudgetSpent: BigDecimal,
    val activeMembersCount: Int
)

data class TeamPerformanceDTO(
    val teamId: UUID,
    val velocity: Double,
    val averageMoodScore: Double,
    val tasksCompletedThisMonth: Int
)