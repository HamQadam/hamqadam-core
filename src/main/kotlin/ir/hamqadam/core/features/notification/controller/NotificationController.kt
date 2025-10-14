package ir.hamqadam.core.features.notification.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.share.model.I18nString
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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