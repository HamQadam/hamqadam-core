package ir.hamqadam.core.controller
import ir.hamqadam.core.controller.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.service.QuestionService
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/questions")
class QuestionController(
    private val questionService: QuestionService,
    private val userService: UserService
) {
    @PostMapping
    @PreAuthorize("isAuthenticated()") // Or a more specific permission
    fun askQuestion(
        @Valid @RequestBody request: QuestionCreationRequest,
        @AuthenticationPrincipal userDetails: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<*> {
        val asker = userService.findByEmail(userDetails.username)
        if (asker == null) {
            throw BadRequestException("Username not found!")
        }
        val createdQuestion = questionService.askQuestion(request, asker)
        // Convert to DTO before returning
        return ResponseEntity(createdQuestion, HttpStatus.CREATED)
    }
}