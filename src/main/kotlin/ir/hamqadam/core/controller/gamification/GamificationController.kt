package ir.hamqadam.core.controller.gamification

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.gamification.KudosCreationRequest
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.service.gamification.KudosService
import ir.hamqadam.core.service.auth.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/gamification")
class GamificationController (
    private val kudosService: KudosService,
    private val userService: UserService
) {
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    fun giveKudos(
        @Valid @RequestBody request: KudosCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<*>> {
        val giver = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("User not found.")

        val kudos = kudosService.giveKudos(request, giver)
        // In a real app, you'd return a KudosResponseDTO
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.Companion.success(kudos))
    }
}