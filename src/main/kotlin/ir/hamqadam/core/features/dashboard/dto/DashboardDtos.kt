package ir.hamqadam.core.features.dashboard.dto

import ir.hamqadam.core.features.content.dto.PostResponseDTO
import ir.hamqadam.core.features.workflow.dto.TaskResponseDTO
import java.time.Instant

data class UserDashboardResponseDTO(
    val greeting: String,
    val focusTasks: List<TaskResponseDTO>, // [NEW] لیست کارهای متمرکز امروز
    val pendingTasks: List<TaskResponseDTO>,
    val upcomingEvents: List<EventSummaryDTO>,
    val recentActivityFeed: List<PostResponseDTO>,
    val stats: DashboardStatsDTO
)

data class EventSummaryDTO(
    val id: String,
    val title: String,
    val startTime: Instant
)

data class DashboardStatsDTO(
    val totalProjects: Int,
    val completedTasksThisWeek: Int,
    val karmaPoints: Long
)