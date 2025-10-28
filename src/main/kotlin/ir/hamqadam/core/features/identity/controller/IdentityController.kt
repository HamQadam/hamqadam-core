package ir.hamqadam.core.features.identity.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.identity.dto.TeamCreationRequestDTO
import ir.hamqadam.core.features.identity.dto.TeamInviteRequestDTO
import ir.hamqadam.core.features.identity.dto.TeamResponseDTO
import ir.hamqadam.core.features.identity.dto.TeamUpdateRequestDTO
import ir.hamqadam.core.features.identity.dto.UserProfileUpdateRequestDTO
import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.identity.service.IdentityService
import ir.hamqadam.core.features.identity.service.TeamService
import ir.hamqadam.core.mapper.toResponseDTO
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1/identity")
@Tag(name = "Identity", description = "Endpoints for managing users and teams.")
@SecurityRequirement(name = "bearerAuth")
class IdentityController (
    private val teamService: TeamService,
    private val userService: UserService,
    private val userRepository: UserRepository,
    private val identityService: IdentityService // Inject new service
) {

    @GetMapping("/users")
    @Operation(summary = "List all users (paginated)")
    @PreAuthorize("hasAuthority('admin:access')") // Secure this endpoint
    fun getAllUsers(pageable: Pageable): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<Page<UserResponseDTO>>> {
        val usersPage = userRepository.findAll(pageable).map { it.toResponseDTO() }
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(usersPage))
    }

    @Operation(summary = "Get current user profile", description = "Fetches the profile information of the currently authenticated user.")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Successful retrieval"),
        ApiResponse(responseCode = "401", description = "Unauthorized")
    ])
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    fun getCurrentUser(principal: Principal): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<UserResponseDTO>> {
        val user = userService.findByEmail(principal.name)
            ?: throw BadRequestException("auth.user.notFound")
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(user.toResponseDTO()))
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update current user's profile")
    fun updateCurrentUser(
        principal: Principal,
        @Valid @RequestBody request: UserProfileUpdateRequestDTO
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<UserResponseDTO>> {
        val user = userService.findByEmail(principal.name) ?: throw UnauthorizedException("auth.user.notFound")
        val updatedUser = identityService.updateUserProfile(user, request)
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(updatedUser.toResponseDTO()))
    }

    @Operation(summary = "Create a new team", description = "Creates a new team and sets the creator as the admin.")
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Team created successfully"),
        ApiResponse(responseCode = "400", description = "Invalid input, e.g., handle already exists"),
        ApiResponse(responseCode = "401", description = "Unauthorized")
    ])
    @PostMapping("/teams")
    @PreAuthorize("isAuthenticated()") // Or a more specific permission like "team:create"
    fun createTeam(
        @Valid @RequestBody creationRequest: TeamCreationRequestDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<TeamResponseDTO>> {
        val actingUser = userService.findByEmail(userDetails.username)
            ?: throw BadRequestException("auth.user.notFound")

        val newTeam = teamService.createTeam(creationRequest, actingUser)
        val responseDto = teamService.convertTeamToResponseDTO(newTeam)

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ir.hamqadam.core.features.common.dto.ApiResponse.success(responseDto))
    }

    @Operation(summary = "Update a team", description = "Updates a team's information. Requires 'TEAM_ADMIN' role.")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Team updated successfully"),
        ApiResponse(responseCode = "403", description = "Forbidden, user is not a team admin"),
        ApiResponse(responseCode = "404", description = "Team not found")
    ])
    @PutMapping("/teams/{teamId}")
    @PreAuthorize("@teamSecurityService.isTeamAdmin(#teamId, principal.username)")
    fun updateTeam(
        @PathVariable teamId: UUID,
        @Valid @RequestBody updateRequest: TeamUpdateRequestDTO
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<TeamResponseDTO>> {
        val updatedTeam = teamService.updateTeam(teamId, updateRequest)
        val responseDto = teamService.convertTeamToResponseDTO(updatedTeam)
        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(responseDto))
    }

    @Operation(summary = "Invite a user to a team", description = "Sends an invitation to a user to join a team. Requires 'TEAM_ADMIN' role.")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Invitation sent successfully"),
        ApiResponse(responseCode = "400", description = "User is already a member"),
        ApiResponse(responseCode = "403", description = "Forbidden, user is not a team admin"),
        ApiResponse(responseCode = "404", description = "Team or user not found")
    ])
    @PostMapping("/teams/{teamId}/invitations")
    @PreAuthorize("@teamSecurityService.isTeamAdmin(#teamId, principal.username)")
    fun inviteUser(
        @PathVariable teamId: UUID,
        @Valid @RequestBody inviteRequest: TeamInviteRequestDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ir.hamqadam.core.features.common.dto.ApiResponse<TeamResponseDTO>> {
        val actingUser = userService.findByEmail(userDetails.username)
            ?: throw BadRequestException("auth.user.notFound")

        val updatedTeam = teamService.inviteUserToTeam(teamId, inviteRequest.userIdToInvite, inviteRequest.roles, actingUser)
        val responseDto = teamService.convertTeamToResponseDTO(updatedTeam)

        return ResponseEntity.ok(ir.hamqadam.core.features.common.dto.ApiResponse.success(responseDto))
    }
}