package ir.hamqadam.core.service.impl // **RENAMED for consistency**

// Add necessary imports
import ir.hamqadam.core.controller.dto.team.TeamCreationRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamMemberDTO
import ir.hamqadam.core.controller.dto.team.TeamResponseDTO
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.model.identity.MemberStatus
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.TeamMember
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.repository.RoleAssignmentRepository
import ir.hamqadam.core.repository.RoleRepository
import ir.hamqadam.core.repository.TeamRepository
import ir.hamqadam.core.repository.UserRepository
import ir.hamqadam.core.service.TeamService
import jakarta.validation.ValidationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant // Use java.time.Instant
import java.util.UUID


@Service
@Transactional
class TeamServiceImpl(
    private val teamRepository: TeamRepository,
    private val userRepository: UserRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
    private val roleRepository: RoleRepository // Inject RoleRepository
) : TeamService {

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(TeamServiceImpl::class.java)
    }

    override fun createTeam(creationRequest: TeamCreationRequestDTO, actingUser: User): Team {
//        if (teamRepository.existsByHandle(creationRequest.handle)) {
//            throw ValidationException("Team handle already exists.")
//        }

        // Create the new Team instance first
        val newTeam = Team(
            handle = creationRequest.handle,
            name = creationRequest.name,
            logoUrl = null
        )

        // Create the TeamMember link
        val creatorAsMember = TeamMember(
            user = actingUser,
            team = newTeam, // Link back to the team
            roles = mutableSetOf("ADMIN", "MEMBER"),
            joinDate = Instant.now(),
            statusInTeam = MemberStatus.ACTIVE,
//            userId = TODO()
        )

        // Add the member to the team's list
        newTeam.members.add(creatorAsMember)

        // Save the team. Cascade will save the new TeamMember as well.
        val savedTeam = teamRepository.save(newTeam)

        logger.info("Team '${savedTeam.handle}' created by user '${actingUser.email}'.")
        return savedTeam
    }

    // This is a helper function now inside the service
    private fun Team.toResponseDTO(): TeamResponseDTO {
        // 1. Get all user IDs from the members list
        val userIds = this.members.map { it.user.id }
        // 2. Fetch all required User objects in a single query
        val users = userRepository.findAllById(userIds).associateBy { it.id }

        // 3. Map members to DTOs, using the fetched user data
        val memberDTOs = this.members.mapNotNull { member ->
            users[member.user.id]?.let { user ->
                TeamMemberDTO(
                    user = user.toSummaryDTO(), // Use the global mapper
//                    roles = member.roles,
                    joinDate = member.joinDate,
                    statusInTeam = member.statusInTeam,
                    roles = TODO()
                )
            }
        }
        // Use the global mapper for the final conversion
        return this.toResponseDTO()
    }



    // This method should be added to the TeamService interface as well
    @PreAuthorize("@teamSecurityService.isTeamAdmin(#teamId, principal.username)")
    override fun inviteUserToTeam(teamId: UUID, userIdToInvite: UUID, roles: List<String>, actingUser: User): Team {
        val team = teamRepository.findById(teamId).orElseThrow { ResourceNotFoundException("Team", "id", teamId) }
        val userToInvite = userRepository.findById(userIdToInvite).orElseThrow { ResourceNotFoundException("User", "id", userIdToInvite) }

        if (team.members.any { it.user.id == userToInvite.id }) {
            throw ValidationException("User is already a member or has a pending invitation.")
        }

        val newMember = TeamMember(
//            userId = userToInvite.id,
//            roles = roles.ifEmpty { listOf("MEMBER") },
            joinDate = Instant.now(),
            statusInTeam = MemberStatus.INVITED,
            user = TODO(),
            team = TODO()
        )
        team.members.add(newMember)

        logger.info("User '${userToInvite.email}' invited to team '${team.handle}' with roles: $roles.")
        return teamRepository.save(team)
    }

    override fun findById(id: UUID): Team {
        return teamRepository.findById(id).orElseThrow {
            ResourceNotFoundException("Team", "id", id)
        }
    }
}