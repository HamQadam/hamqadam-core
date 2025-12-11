package ir.hamqadam.core.features.rbac.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.rbac.model.RequestStatus
import ir.hamqadam.core.features.rbac.model.RequestType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.Instant
import java.util.UUID

/**
 * Payload to invite a user to ANY entity (Project, Team, Organization).
 */
data class InvitationCreateRequest(
    @field:NotNull val userIdToInvite: UUID,
    @field:NotNull val targetEntityId: UUID,
    @field:NotBlank val targetEntityType: String, // PROJECT, TEAM, ORGANIZATION
    val message: String? = null,
    val roleToAssign: String? = "MEMBER" // Optional generic role suggestion
)

/**
 * Payload to request to join ANY entity.
 */
data class JoinRequestCreateRequest(
    @field:NotNull val targetEntityId: UUID,
    @field:NotBlank val targetEntityType: String,
    val message: String? = null
)

/**
 * Payload to respond to a request (Accept/Reject).
 */
data class RequestResolutionRequest(
    @field:NotNull val requestId: UUID,
    @field:NotNull val status: RequestStatus, // ACCEPTED, REJECTED
    val resolutionNote: String? = null
)

data class MembershipRequestResponseDTO(
    val id: UUID,
    val type: RequestType,
    val status: RequestStatus,
    val requester: UserSummaryDTO?, // Null if it's an invitation
    val invitee: UserSummaryDTO?,   // Null if it's a join request
    val targetEntityId: UUID,
    val targetEntityType: String,
    val message: String?,
    val createdAt: Instant,
    val resolvedAt: Instant?
)