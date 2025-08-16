package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.team.TeamCreationRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamInviteRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.model.identity.Team
// ... other DTO imports
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.service.TeamServiceImpl
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/teams")
class TeamController(
    private val teamService: TeamServiceImpl,
    private val userService: UserService
) {

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    fun createTeam(
        @Valid @RequestBody creationRequest: TeamCreationRequestDTO,
        @AuthenticationPrincipal userDetails: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<TeamResponseDTO> {
        val actingUser = userService.findByEmail(userDetails.username) // User must exist
        if (actingUser == null) {
            throw BadRequestException("Username not found!")
        }
        val newTeam = teamService.createTeam(creationRequest, actingUser)
        return ResponseEntity(newTeam.toResponseDTO(), HttpStatus.CREATED)
    }

    @PostMapping("/{teamId}/invitations")
    @PreAuthorize("@teamSecurityService.canInviteToTeam(#teamId, principal.username)")
    fun inviteUser(
        @PathVariable teamId: UUID,
        @Valid @RequestBody inviteRequest: TeamInviteRequestDTO,
        @AuthenticationPrincipal userDetails: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<TeamResponseDTO> {
        val actingUser = userService.findByEmail(userDetails.username)
        if (actingUser == null) {
            throw BadRequestException("Username not found!")
        }
        val updatedTeam = teamService.inviteUserToTeam(teamId, inviteRequest.userIdToInvite, inviteRequest.roles, actingUser)
        return ResponseEntity.ok(updatedTeam.toResponseDTO())
    }

    // ... Implement all other endpoints from the Java version, such as:
    // GET /{teamIdOrHandle}
    // PUT /{teamId}
    // DELETE /{teamId}/members/{memberId}
    // POST /{teamId}/join
    // ... etc.

    private fun Team.toResponseDTO(): TeamResponseDTO? {
        // Mapper logic to convert Entity to DTO
        // This is where you would enrich the members list with user details
        // for a better response, avoiding N+1 queries.
        return null
    }
}