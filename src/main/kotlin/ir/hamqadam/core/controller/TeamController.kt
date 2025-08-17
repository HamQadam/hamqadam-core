package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.common.ApiResponse
import ir.hamqadam.core.controller.dto.team.TeamCreationRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamInviteRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.service.TeamService
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/teams")
class TeamController(
    private val teamService: TeamService,
    private val userService: UserService
) {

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
            .body(ApiResponse.success(responseDto))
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

        return ResponseEntity.ok(ApiResponse.success(responseDto))
    }

    // Other endpoints like GET /{teamId}, etc. would follow the same pattern
}