package ir.hamqadam.core.features.dashboard.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.content.service.FeedService
import ir.hamqadam.core.features.dashboard.dto.DashboardStatsDTO
import ir.hamqadam.core.features.dashboard.dto.UserDashboardResponseDTO
import ir.hamqadam.core.features.workflow.dto.ProjectSummaryDTO
import ir.hamqadam.core.features.workflow.dto.TaskResponseDTO
import ir.hamqadam.core.features.workflow.model.TaskStatus
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import ir.hamqadam.core.mapper.toDto
import ir.hamqadam.core.mapper.toSummaryDTO
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Aggregated data for the user's workspace/desk.")
@SecurityRequirement(name = "bearerAuth")
class DashboardController(
    private val userService: UserService,
    private val taskRepository: TaskRepository,
    private val feedService: FeedService
) {

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's personal dashboard/desk")
    fun getMyDashboard(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<UserDashboardResponseDTO>> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        // 1. Get Focus Tasks (My Day) - کارهایی که برای امروز علامت زده شده‌اند
        // نکته: در یک سیستم واقعی بهتر است کوئری اختصاصی در ریپازیتوری بزنید
        val focusTasks = taskRepository.findAllByAssignee_Id(user.id, Pageable.unpaged())
            .filter { it.isFocusForToday && it.status != TaskStatus.DONE }
            .map { it.toDto() } // استفاده از تابع مپر جدید

        // 2. Get Pending Tasks (Assigned to user, not DONE) - آخرین تسک‌های فعال
        val tasksPage = taskRepository.findAllByAssignee_Id(user.id, PageRequest.of(0, 5, Sort.by("createdAt").descending()))

        // اینجا هم به جای مپ کردن دستی، از تابع toDto استفاده می‌کنیم تا کد تمیز شود
        val pendingTasksDto = tasksPage.content
            .filter { it.status != TaskStatus.DONE } // فیلتر کردن انجام شده‌ها (اگر کوئری دیتابیس فیلتر نکرده باشد)
            .map { it.toDto() }

        // 3. Get Feed
        val feedPage = feedService.getUserFeed(user, PageRequest.of(0, 5))

        // 4. Stats (Mocked or Calculated)
        val stats = DashboardStatsDTO(
            totalProjects = 0,
            completedTasksThisWeek = 0,
            karmaPoints = 0
        )

        val response = UserDashboardResponseDTO(
            greeting = "Welcome back, ${user.fullName.en}",
            focusTasks = focusTasks.toList(),      // [NEW] لیست کارهای امروز
            pendingTasks = pendingTasksDto, // لیست تسک‌های عادی
            upcomingEvents = emptyList(),
            recentActivityFeed = feedPage.content,
            stats = stats
        )

        return ResponseEntity.ok(ApiResponse.success(response))
    }
}