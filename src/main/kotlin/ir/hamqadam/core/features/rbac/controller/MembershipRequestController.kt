package ir.hamqadam.core.features.rbac.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.rbac.dto.InvitationCreateRequest
import ir.hamqadam.core.features.rbac.dto.JoinRequestCreateRequest
import ir.hamqadam.core.features.rbac.dto.MembershipRequestResponseDTO
import ir.hamqadam.core.features.rbac.dto.RequestResolutionRequest
import ir.hamqadam.core.features.rbac.service.MembershipRequestService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/requests")
@Tag(name = "Membership Requests", description = "Manage invitations and join requests for Teams, Projects, etc.")
@SecurityRequirement(name = "bearerAuth")
class MembershipRequestController(
    private val requestService: MembershipRequestService,
    private val userService: UserService
) {

    @PostMapping("/invite")
    @PreAuthorize("isAuthenticated()") // Service checks specific permissions based on entity
    @Operation(summary = "Invite a user to an entity (Team, Project, etc.)")
    fun inviteUser(
        @Valid @RequestBody request: InvitationCreateRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<MembershipRequestResponseDTO>> {
        val inviter = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val result = requestService.createInvitation(request, inviter)

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result.toResponseDTO()))
    }

    @PostMapping("/join")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Request to join an entity")
    fun requestToJoin(
        @Valid @RequestBody request: JoinRequestCreateRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<MembershipRequestResponseDTO>> {
        val requester = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val result = requestService.createJoinRequest(request, requester)

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result.toResponseDTO()))
    }

    @PatchMapping("/resolve")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Accept or Reject a request/invitation")
    fun resolveRequest(
        @Valid @RequestBody request: RequestResolutionRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<MembershipRequestResponseDTO>> {
        val actor = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val result = requestService.resolveRequest(request, actor)

        return ResponseEntity.ok(ApiResponse.success(result.toResponseDTO()))
    }

    // Helper mapper
    private fun ir.hamqadam.core.features.rbac.model.MembershipRequest.toResponseDTO(): MembershipRequestResponseDTO {
        return MembershipRequestResponseDTO(
            id = this.id,
            type = this.type,
            status = this.status,
            requester = this.requester?.toSummaryDTO(),
            invitee = this.invitee?.toSummaryDTO(),
            targetEntityId = this.targetEntityId,
            targetEntityType = this.targetEntityType,
            message = this.message,
            createdAt = this.createdAt,
            resolvedAt = this.resolvedAt
        )
    }
}