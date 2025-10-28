package ir.hamqadam.core.features.journey.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.journey.dto.JourneyCreationRequestDTO
import ir.hamqadam.core.features.journey.dto.JourneyInviteRequestDTO
import ir.hamqadam.core.features.journey.dto.JourneyInviteResponseDTO
import ir.hamqadam.core.features.journey.dto.JourneyReservationRequestDTO
import ir.hamqadam.core.features.journey.dto.JourneyReservationResponseDTO
import ir.hamqadam.core.features.journey.dto.JourneyResponseDTO
import ir.hamqadam.core.features.journey.service.JourneyService
import ir.hamqadam.core.mapper.toResponseDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1/journeys")
@Tag(name = "Journeys", description = "Endpoints for managing user journeys.")
@SecurityRequirement(name = "bearerAuth")
class JourneyController(
    private val journeyService: JourneyService,
    private val userService: UserService,
) {
    //    @PreAuthorize("isAuthenticated()")
    @PostMapping
    @Operation(
        summary = "Create a new journey",
        description = "Creates a new journey for the authenticated user. A user can only create or be part of one journey.",
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Journey created successfully."),
            ApiResponse(responseCode = "409", description = "User is already in a journey or handle is taken."),
        ],
    )
    fun createJourney(
        @Valid @RequestBody request: JourneyCreationRequestDTO,
        principal: Principal,
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyResponseDTO>> {
        val user = userService.findByEmail(principal.name) ?: throw BadRequestException("auth.user.notFound")
        val journey = journeyService.createJourney(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ir.hamqadam.core.features.common.dto.ApiResponse.success(journey.toResponseDTO()))
    }

    //    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    @Operation(
        summary = "Get my current journey",
        description = "Retrieves the journey details for the currently authenticated user.",
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Journey details found."),
            ApiResponse(responseCode = "404", description = "User is not part of any journey."),
        ],
    )
    fun getMyJourney(principal: Principal): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyResponseDTO>> {
        val user = userService.findByEmail(principal.name) ?: throw BadRequestException("auth.user.notFound")
        val journey =
            journeyService.findJourneyByUserId(user.id)
                ?: throw ResourceNotFoundException("journey.user.notInJourney", "Journey", user.id)
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(journey.toResponseDTO()))
    }

    @GetMapping("/{journeyId}")
    @Operation(
        summary = "Get journey by ID",
        description = "Retrieves details of a specific journey. Requires membership.",
    )
    @PreAuthorize("@journeySecurityService.isMember(#journeyId, #principal.name)")
    fun getJourneyById(
        @PathVariable journeyId: UUID,
        principal: Principal,
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyResponseDTO>> {
        val journey = journeyService.findById(journeyId)
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(journey.toResponseDTO()))
    }

    @PostMapping("/{journeyId}/invites")
    @PreAuthorize("@journeySecurityService.isMember(#journeyId, #principal.name)")
    fun createInvite(
        @PathVariable journeyId: UUID,
        principal: Principal,
        @Valid @RequestBody request: JourneyInviteRequestDTO?, // Can be an empty body for general links
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyInviteResponseDTO>> {
        val user =
            userService.findByEmail(principal.name)
                ?: throw UnauthorizedException("auth.user.notFound")
        val invite = journeyService.createInvitation(journeyId, request?.email, user)
        val response =
            JourneyInviteResponseDTO(
                inviteCode = invite.code,
                inviteLink = "https://yourdomain.com/journeys/join/${invite.code}", // Replace with your actual domain
                expiresAt = invite.expiresAt,
            )
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(response))
    }

    //    @PreAuthorize("isAuthenticated()")
    @PostMapping("/join/{inviteCode}")
    @Operation(
        summary = "Join a journey using an invite code",
        description = "Allows an authenticated user to join a journey using a valid invitation code.",
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Successfully joined the journey."),
            ApiResponse(responseCode = "404", description = "Invite code is invalid."),
            ApiResponse(responseCode = "400", description = "Invite code has expired."),
            ApiResponse(responseCode = "409", description = "User is already in another journey."),
        ],
    )
    fun joinJourney(
        @PathVariable inviteCode: String,
        principal: Principal,
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyResponseDTO>> {
        val user = userService.findByEmail(principal.name) ?: throw BadRequestException("auth.user.notFound")
        val journey = journeyService.joinJourneyWithInvite(inviteCode, user)
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(journey.toResponseDTO()))
    }

    // No @PreAuthorize, this is a public endpoint
    @PostMapping("/reserve")
    @Operation(
        summary = "Reserve a journey without an account",
        description = "Allows an anonymous user to reserve a journey. Returns a token to be used during sign-up.",
    )
    fun reserveJourney(
        @Valid @RequestBody request: JourneyReservationRequestDTO,
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<JourneyReservationResponseDTO>> {
        val reservation = journeyService.reserveJourney(request)
        val response =
            JourneyReservationResponseDTO(
                reservationToken = reservation.token,
                expiresAt = reservation.expiresAt,
            )
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(response))
    }
}