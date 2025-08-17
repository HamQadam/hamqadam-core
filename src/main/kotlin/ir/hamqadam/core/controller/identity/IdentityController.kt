package ir.hamqadam.core.controller.identity

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.identity.TeamCreationRequestDTO
import ir.hamqadam.core.dto.identity.TeamInviteRequestDTO
import ir.hamqadam.core.dto.identity.TeamResponseDTO
import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.service.identity.TeamService
import ir.hamqadam.core.service.auth.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1/identity")
class IdentityController (
    private val teamService: TeamService,
    private val userService: UserService
) {

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    fun getCurrentUser(principal: Principal): ResponseEntity<UserResponseDTO> {
        val user = userService.findByEmail(principal.name)
        if (user == null) {
            throw BadRequestException("Username not found!")
        }
        return ResponseEntity.ok(user.toResponseDTO())
    }
    // ... other endpoints like GET /{userId}, PUT /me, etc.

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    fun createTeam(
        @Valid @RequestBody creationRequest: TeamCreationRequestDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<TeamResponseDTO>> {
        val actingUser = userService.findByEmail(userDetails.username)
            ?: throw BadRequestException("Acting user not found.")

        val newTeam = teamService.createTeam(creationRequest, actingUser)
        val responseDto = teamService.convertTeamToResponseDTO(newTeam) // Use service method for conversion

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.Companion.success(responseDto))
    }

    @PostMapping("/{teamId}/invitations")
    @PreAuthorize("@teamSecurityService.canInviteToTeam(#teamId, principal.username)")
    fun inviteUser(
        @PathVariable teamId: UUID,
        @Valid @RequestBody inviteRequest: TeamInviteRequestDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<TeamResponseDTO>> {
        val actingUser = userService.findByEmail(userDetails.username)
            ?: throw BadRequestException("Acting user not found.")

        val updatedTeam = teamService.inviteUserToTeam(teamId, inviteRequest.userIdToInvite, inviteRequest.roles, actingUser)
        val responseDto = teamService.convertTeamToResponseDTO(updatedTeam)

        return ResponseEntity.ok(ApiResponse.Companion.success(responseDto))
    }

    // Other endpoints like GET /{teamId}, etc. would follow the same pattern
}