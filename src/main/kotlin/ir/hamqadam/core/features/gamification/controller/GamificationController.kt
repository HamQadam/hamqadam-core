package ir.hamqadam.core.features.gamification.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.gamification.dto.KudosCreationRequest
import ir.hamqadam.core.features.gamification.dto.KudosResponseDTO
import ir.hamqadam.core.features.gamification.model.Kudos
import ir.hamqadam.core.features.gamification.service.KudosService
import ir.hamqadam.core.mapper.toSummaryDTO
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
@Tag(name = "Gamification", description = "Endpoints for gamification features like Kudos.")
@SecurityRequirement(name = "bearerAuth")
class GamificationController(
    private val kudosService: KudosService,
    private val userService: UserService
) {
    @PostMapping("/kudos")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Give kudos to another user")
    fun giveKudos(
        @Valid @RequestBody request: KudosCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<KudosResponseDTO>> {
        val giver = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val kudos = kudosService.giveKudos(request, giver)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(kudos.toDto()))
    }

    // --- Helper DTO Mapper ---
    private fun Kudos.toDto(): KudosResponseDTO {
        return KudosResponseDTO(
            id = this.id,
            giver = this.giver.toSummaryDTO(),
            receiver = this.receiver.toSummaryDTO(),
            message = this.message,
            parentEntityId = this.scopeId,
            parentEntityType = this.scopeType?.name, // This might need refinement based on service logic
            createdAt = this.createdAt
        )
    }
}