package ir.hamqadam.core.features.rbac.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ForbiddenException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.model.MemberStatus
import ir.hamqadam.core.features.identity.model.TeamMember
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.TeamMemberRepository
import ir.hamqadam.core.features.identity.repository.TeamRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.rbac.dto.InvitationCreateRequest
import ir.hamqadam.core.features.rbac.dto.JoinRequestCreateRequest
import ir.hamqadam.core.features.rbac.dto.RequestResolutionRequest
import ir.hamqadam.core.features.rbac.model.*
import ir.hamqadam.core.features.rbac.repository.MembershipRequestRepository
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/**
 * Central service for handling invitations and join requests across the entire platform.
 * Supports polymorphic targets (Team, Project, Organization, etc.).
 */
@Service
@Transactional
class MembershipRequestService(
    private val requestRepository: MembershipRequestRepository,
    private val validator: PolymorphicTargetValidator,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService,
    // Inject repositories needed to finalize memberships
    private val teamRepository: TeamRepository,
    private val teamMemberRepository: TeamMemberRepository,
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository
) {

    // --- 1. Creation Logic ---

    /**
     * Creates an invitation sent FROM a user (admin) TO another user.
     */
    fun createInvitation(request: InvitationCreateRequest, inviter: User): MembershipRequest {
        // 1. Validate target entity exists
        validator.validate(request.targetEntityType, request.targetEntityId)

        // 2. Validate invitee exists
        val invitee = userRepository.findById(request.userIdToInvite)
            .orElseThrow { ResourceNotFoundException("User", "id", request.userIdToInvite) }

        // 3. Check for duplicates (Pending requests)
        checkForDuplicateRequest(request.targetEntityId, request.targetEntityType, invitee.id)

        // 4. Create Request
        val membershipRequest = MembershipRequest(
            targetEntityId = request.targetEntityId,
            targetEntityType = request.targetEntityType.uppercase(),
            requester = inviter, // The admin sending the invite
            invitee = invitee,   // The user receiving the invite
            type = RequestType.INVITATION,
            status = RequestStatus.PENDING,
            message = request.message,
            resolvedBy = null,
            resolvedAt = null
        )

        val savedRequest = requestRepository.save(membershipRequest)

        // 5. Notify Invitee
        val entityName = getEntityName(request.targetEntityType, request.targetEntityId)
        notificationManager.notifyUser(
            invitee,
            localeService.getI18nMessage("notification.request.invitation", inviter.fullName, entityName),
            "/requests/${savedRequest.id}"
        )

        return savedRequest
    }

    /**
     * Creates a request FROM a user TO join an entity.
     */
    fun createJoinRequest(request: JoinRequestCreateRequest, requester: User): MembershipRequest {
        validator.validate(request.targetEntityType, request.targetEntityId)
        checkForDuplicateRequest(request.targetEntityId, request.targetEntityType, requester.id)

        val membershipRequest = MembershipRequest(
            targetEntityId = request.targetEntityId,
            targetEntityType = request.targetEntityType.uppercase(),
            requester = requester, // The user asking to join
            invitee = null,        // No specific invitee
            type = RequestType.JOIN_REQUEST,
            status = RequestStatus.PENDING,
            message = request.message,
            resolvedBy = null,
            resolvedAt = null
        )

        val savedRequest = requestRepository.save(membershipRequest)

        // TODO: Notify Entity Admins (Requires finding admins based on RBAC)
        // notificationManager.notifyAdmins(...)

        return savedRequest
    }

    // --- 2. Resolution Logic (Accept/Reject) ---

    fun resolveRequest(requestDto: RequestResolutionRequest, actor: User): MembershipRequest {
        val request = requestRepository.findById(requestDto.requestId)
            .orElseThrow { ResourceNotFoundException("MembershipRequest", "id", requestDto.requestId) }

        if (request.status != RequestStatus.PENDING) {
            throw BadRequestException("request.status.alreadyResolved")
        }

        // Validate permissions:
        // - If INVITATION: Only the 'invitee' can accept/reject.
        // - If JOIN_REQUEST: Only an Admin of the target entity can accept/reject.
        validateResolutionPermissions(request, actor)

        request.status = requestDto.status
        request.resolvedBy = actor
        request.resolvedAt = Instant.now()

        val savedRequest = requestRepository.save(request)

        // If ACCEPTED, execute the logic to actually add the member
        if (requestDto.status == RequestStatus.ACCEPTED) {
            executeMembershipAddition(request)
        }

        // Notify the counterpart
        val recipient = if (request.type == RequestType.INVITATION) request.requester!! else request.requester!!
        val statusMsg = if (requestDto.status == RequestStatus.ACCEPTED) "accepted" else "rejected"
        notificationManager.notifyUser(
            recipient,
            localeService.getI18nMessage("notification.request.resolved", statusMsg),
            "/requests"
        )

        return savedRequest
    }

    // --- 3. Helper Methods ---

    private fun validateResolutionPermissions(request: MembershipRequest, actor: User) {
        if (request.type == RequestType.INVITATION) {
            // For invitations, the actor must be the invitee
            if (request.invitee?.id != actor.id) {
                throw ForbiddenException("You are not the recipient of this invitation.")
            }
        } else {
            // For join requests, the actor must be an admin of the target entity
            // This requires a check via RbacService or RoleAssignmentRepository
            // simplified here:
            val isAdmin = roleAssignmentRepository.existsByUserAndScopeAndScopeIdAndRoleNameIn(
                actor,
                AssignmentScope.valueOf(request.targetEntityType), // Assuming Enum match
                request.targetEntityId,
                listOf("ADMIN", "PROJECT_ADMIN", "TEAM_ADMIN", "ORG_ADMIN")
            )
            if (!isAdmin) {
                throw ForbiddenException("You do not have permission to approve join requests for this entity.")
            }
        }
    }

    private fun executeMembershipAddition(request: MembershipRequest) {
        val userToAdd = if (request.type == RequestType.INVITATION) request.invitee!! else request.requester!!

        when (request.targetEntityType) {
            "TEAM" -> addToTeam(userToAdd, request.targetEntityId)
            "PROJECT" -> addToProject(userToAdd, request.targetEntityId)
            "ORGANIZATION" -> addToOrganization(userToAdd, request.targetEntityId)
            else -> throw BadRequestException("Unsupported entity type for auto-joining: ${request.targetEntityType}")
        }
    }

    private fun addToTeam(user: User, teamId: UUID) {
        val team = teamRepository.findById(teamId).orElseThrow()
        // Check if already member
        if (team.members.any { it.user.id == user.id }) return

        val member = TeamMember(
            user = user,
            team = team,
            statusInTeam = MemberStatus.ACTIVE,
            joinDate = Instant.now(),
            roles = mutableSetOf("MEMBER")
        )
        teamMemberRepository.save(member)

        // Also assign RBAC role
        val role = roleRepository.findByName("TEAM_MEMBER").orElse(null)
        if(role != null) {
            roleAssignmentRepository.save(RoleAssignment(user = user, role = role, scope = AssignmentScope.TEAM, scopeId = teamId))
        }
    }

    private fun addToProject(user: User, projectId: UUID) {
        // Assign PROJECT_MEMBER role
        val role = roleRepository.findByName("PROJECT_MEMBER").orElseThrow { ResourceNotFoundException("Role", "name", "PROJECT_MEMBER") }
        roleAssignmentRepository.save(RoleAssignment(user = user, role = role, scope = AssignmentScope.PROJECT, scopeId = projectId))
    }

    private fun addToOrganization(user: User, orgId: UUID) {
        // Logic to add to Organization (e.g., ORG_MEMBER role)
        // Assuming AssignmentScope.ORGANIZATION exists or mapping to SYSTEM
        // Implementation depends on Organization member structure
    }

    private fun checkForDuplicateRequest(entityId: UUID, entityType: String, userId: UUID) {
        // Logic to check repository for existing PENDING request
        // if (requestRepository.existsBy...) throw ConflictException
    }

    private fun getEntityName(type: String, id: UUID): String {
        return "$type $id" // Simplified. Ideally fetch entity and get name.
    }
}