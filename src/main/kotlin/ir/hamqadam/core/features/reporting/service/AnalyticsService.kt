/**
 * @file src/main/kotlin/ir/hamqadam/core/features/reporting/service/AnalyticsService.kt
 */
package ir.hamqadam.core.features.reporting.service

import ir.hamqadam.core.features.financial.model.ExpenseStatus
import ir.hamqadam.core.features.financial.repository.ExpenseRepository
import ir.hamqadam.core.features.reporting.dto.ProjectAnalyticsDTO
import ir.hamqadam.core.features.reporting.dto.TeamPerformanceDTO
import ir.hamqadam.core.features.reporting.repository.WorklogRepository
import ir.hamqadam.core.features.workflow.model.TaskStatus
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Service
@Transactional(readOnly = true)
class AnalyticsService(
    private val taskRepository: TaskRepository,
    private val worklogRepository: WorklogRepository, // Add this
    private val expenseRepository: ExpenseRepository
    // Inject other repositories like UserScoreRepository for gamification stats
) {

    /**
     * Generates a comprehensive report for a project.
     */
    fun getProjectAnalytics(projectId: UUID): ProjectAnalyticsDTO {
        val tasks = taskRepository.findAllByProject_Id(projectId)

        val totalTasks = tasks.size
        val completedTasks = tasks.count { it.status == TaskStatus.DONE }
        val progressPercentage = if (totalTasks > 0) (completedTasks.toDouble() / totalTasks) * 100 else 0.0

        // Financials (Mock query logic, assumes linking via parentEntity)
        // In real implementation: expenseRepository.findByParentEntityIdAndType(...)
        val expenses = expenseRepository.findAll().filter {
            it.parentEntityId == projectId && it.parentEntityType == "PROJECT"
        }
        val totalSpent = expenses
            .filter { it.status == ExpenseStatus.APPROVED }
            .sumOf { it.amount }

        return ProjectAnalyticsDTO(
            projectId = projectId,
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            progressPercentage = progressPercentage,
            totalBudgetSpent = totalSpent,
            activeMembersCount = tasks.mapNotNull { it.assignee }.distinctBy { it.id }.size
        )
    }

    /**
     * [NEW] Returns daily task completion stats for the last 30 days.
     * Used for "Activity Charts".
     */
    fun getTaskCompletionHistory(userId: UUID): Map<String, Int> {
        val thirtyDaysAgo = LocalDate.now().minusDays(30)

        // This query should ideally be done in Repository with GROUP BY
        // For simplicity in code-first approach:
        val logs = worklogRepository.findAllByUserIdAndLogDateAfter(userId, thirtyDaysAgo)

        // Group by date and count
        return logs.groupingBy { it.logDate.toString() }.eachCount()
    }

    /**
     * Calculates team performance based on task velocity and mood.
     */
    fun getTeamPerformance(teamId: UUID): TeamPerformanceDTO {
        // This requires complex queries on Sprint history and TeamPulse
        // For prototype, we return calculated dummy data or basic aggregations

        return TeamPerformanceDTO(
            teamId = teamId,
            velocity = 45.0, // Story points per sprint (average)
            averageMoodScore = 4.2, // From TeamPulse aggregation
            tasksCompletedThisMonth = 120
        )
    }
}