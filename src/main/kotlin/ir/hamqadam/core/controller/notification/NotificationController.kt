package ir.hamqadam.core.controller.notification

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.workflow.*
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.service.workflow.ProjectService
import ir.hamqadam.core.service.workflow.TaskService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.repository.workflow.ProjectRepository
import ir.hamqadam.core.service.notification.NotificationManager
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/v1/notification")
@Tag(name = "Notification", description = "Endpoints for managing notifications and motify.")
@SecurityRequirement(name = "bearerAuth")
class NotificationController(
    private val notificationManager: NotificationManager,
    private val userService: UserService,
) {

    @PostMapping("/notify")
    @PreAuthorize("hasAuthority('admin:manage_members')")
    @Operation(summary = "Notify a single user")
    fun notifyUser(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<ApiResponse<String>> {

        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        notificationManager.notifyUser(user, I18nString(
            "Hello ${user.fullName.en}",
            "${user.fullName.fa}سلام ",
            "${user.fullName.fa}سلام "),
            null
        )
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Notification sent."))
    }
}