package ir.hamqadam.core.features.admin.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.features.admin.dto.SendTelegramMessageRequest
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationService
import ir.hamqadam.core.mapper.toResponseDTO
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Endpoints for system administration.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('admin:access')") // A single permission for the entire controller
class AdminController(
    private val userRepository: UserRepository,
    private val notificationService: NotificationService
) {

    @GetMapping("/users")
    @Operation(summary = "List all users (paginated)")
    fun getAllUsers(pageable: Pageable): ResponseEntity<ApiResponse<Page<UserResponseDTO>>> {
        val usersPage = userRepository.findAll(pageable).map { it.toResponseDTO() }
        return ResponseEntity.ok(ApiResponse.success(usersPage))
    }

    @GetMapping("/users/telegram-linked")
    @Operation(summary = "Lists all users who are linked to a Telegram account.")
    fun getTelegramUsers(): ResponseEntity<ApiResponse<List<UserResponseDTO>>> {
        val users = userRepository.findAllByTelegramIdIsNotNull()
        val userDTOs = users.map { it.toResponseDTO() }
        return ResponseEntity.ok(ApiResponse.success(userDTOs))
    }

    @PostMapping("/notify/telegram")
    @Operation(summary = "Send a message to a user via Telegram")
    fun sendMessageToUser(@Valid @RequestBody request: SendTelegramMessageRequest): ResponseEntity<ApiResponse<String>> {
        notificationService.sendMessage(request.chatId, request.message, null, null)
        return ResponseEntity.ok(ApiResponse.success("Message sent successfully."))
    }
}