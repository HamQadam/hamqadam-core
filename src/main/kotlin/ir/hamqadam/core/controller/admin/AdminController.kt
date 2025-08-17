package ir.hamqadam.core.controller.admin

import ir.hamqadam.core.dto.telegram.ForwardMessageRequest
import ir.hamqadam.core.dto.telegram.SendUserMessageRequest
import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.notification.NotificationService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin")
// @PreAuthorize("hasAuthority('admin:access')") // Example of a security annotation
class AdminController(
    private val userRepository: UserRepository,
    private val notificationService: NotificationService
) {

    /**
     * Lists all users who are linked to a Telegram account.
     * This endpoint should be secured for admin use.
     * @return A list of UserResponseDTOs containing their Telegram chat IDs.
     */
    @GetMapping("/users/telegram-linked")
    fun getTelegramUsers(): ResponseEntity<List<UserResponseDTO>> {
        val users = userRepository.findAllByTelegramIdIsNotNull()
        val userDTOs = users.map { UserResponseDTO(it) }
        return ResponseEntity.ok(userDTOs)
    }

    /**
     * Sends a text message to a specific Telegram chat (user, group, or channel).
     * @param request The SendUserMessageRequest DTO.
     * @return A success message or an error.
     */
    @PostMapping("/messages/send")
    fun sendMessageToUser(@Valid @RequestBody request: SendUserMessageRequest): ResponseEntity<String> {
        notificationService.sendMessage(request.chatId, request.messageText, request.replyToMessageId, request.parseMode)
        return ResponseEntity.ok("Message sent successfully.")
    }

    /**
     * Forwards a message from one chat to another.
     * @param request The ForwardMessageRequest DTO.
     * @return A success message or an error.
     */
    @PostMapping("/messages/forward")
    fun forwardMessage(@Valid @RequestBody request: ForwardMessageRequest): ResponseEntity<String> {
        notificationService.forwardMessage(request.fromChatId, request.messageId, request.toChatId)
        return ResponseEntity.ok("Message forwarded successfully.")
    }
}