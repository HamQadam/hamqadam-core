package ir.hamqadam.core.service.identity

import ir.hamqadam.core.dto.identity.TeamCreationRequestDTO
import ir.hamqadam.core.dto.identity.TeamMemberDTO
import ir.hamqadam.core.dto.identity.TeamResponseDTO
import ir.hamqadam.core.dto.identity.TeamUpdateRequestDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.model.identity.MemberStatus
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.TeamMember
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.identity.TeamMemberRepository
import ir.hamqadam.core.repository.identity.TeamRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.common.LocaleService
import ir.hamqadam.core.service.notification.NotificationManager
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/**
 * Service layer for managing teams.
 * Handles business logic related to team creation, updates, and member management.
 */
@Service
@Transactional
class TeamService(
    private val teamRepository: TeamRepository,
    private val userRepository: UserRepository,
    private val teamMemberRepository: TeamMemberRepository, // <-- این ریپازیتوری را اضافه کنید
    private val notificationManager: NotificationManager, // [NEW] For sending notifications
    private val localeService: LocaleService // [NEW] Inject LocaleService
) {
    companion object {
        private val logger: Logger = LoggerFactory.getLogger(TeamService::class.java)
    }

    /**
     * Creates a new team and assigns the creator as the initial admin.
     *
     * @param creationRequest DTO containing details for the new team.
     * @param actingUser The user performing the creation action.
     * @return The newly created Team entity.
     * @throws BadRequestException if the team handle already exists.
     */
    fun createTeam(
        creationRequest: TeamCreationRequestDTO,
        actingUser: User,
    ): Team {
        if (teamRepository.existsByHandle(creationRequest.handle)) {
            throw BadRequestException("team.handle.alreadyExists")
        }

        val newTeam =
            Team(
                handle = creationRequest.handle,
                name = creationRequest.name,
                logoUrl = null,
            )
        val savedTeam = teamRepository.save(newTeam)


        val creatorAsMember =
            TeamMember(
                user = actingUser,
                team = savedTeam,
                roles = mutableSetOf("ADMIN", "MEMBER"),
                joinDate = Instant.now(),
                statusInTeam = MemberStatus.ACTIVE
            )
        val savedMember = teamMemberRepository.save(creatorAsMember)
        savedTeam.members.add(savedMember)
        logger.info("Team '{}' created by user '{}'.", savedTeam.handle, actingUser.email)
        return savedTeam
    }

    /**
     * [NEW] Updates an existing team's information.
     *
     * @param teamId The ID of the team to update.
     * @param request DTO containing the new information.
     * @return The updated Team entity.
     */
    fun updateTeam(teamId: UUID, request: TeamUpdateRequestDTO): Team {
        val team = findById(teamId)
        request.name?.let { team.name = it }
        request.logoUrl?.let { team.logoUrl = it }
        team.updatedAt = Instant.now()
        logger.info("Team '{}' updated.", team.handle)
        return teamRepository.save(team)
    }


    /**
     * Invites a user to a team with specified roles.
     * Sends a notification to the invited user.
     *
     * @param teamId The ID of the team to invite the user to.
     * @param userIdToInvite The ID of the user to invite.
     * @param roles The roles to assign to the user upon joining.
     * @param actingUser The user performing the invitation.
     * @return The updated Team entity with the new pending member.
     * @throws ResourceNotFoundException if the team or user to invite is not found.
     * @throws BadRequestException if the user is already a member.
     */
    fun inviteUserToTeam(
        teamId: UUID,
        userIdToInvite: UUID,
        roles: List<String>,
        actingUser: User,
    ): Team {
        val team = findById(teamId)
        val userToInvite = userRepository.findById(userIdToInvite)
            .orElseThrow { ResourceNotFoundException("User", "id", userIdToInvite) }

        if (team.members.any { it.user.id == userToInvite.id }) {
            throw BadRequestException("team.member.alreadyExists")
        }

        val newMember =
            TeamMember(
                user = userToInvite,
                team = team,
                roles = roles.ifEmpty { listOf("MEMBER") }.toMutableSet(),
                joinDate = Instant.now(),
                statusInTeam = MemberStatus.INVITED
            )
        team.members.add(newMember)

        // [REFACTORED] Use LocaleService to build the notification message
        // [REFACTORED & CLEANED] Pass I18nString objects directly.
        // The service layer is now completely unaware of the localization logic.
        val notificationMessage = localeService.getI18nMessage(
            "notification.team.invitation",
            team.name,   // arg {0}
            actingUser.fullName  // arg {1}
        )
        // A more robust implementation would pass team name and user name I18nString objects to localeService
        // and let it handle which property to use. For now, this is clear and works.

        notificationManager.notifyUser(userToInvite, notificationMessage, "/teams/${team.id}/invitations")


        logger.info("User '{}' invited to team '{}' by '{}'.", userToInvite.email, team.handle, actingUser.email)
        return teamRepository.save(team)
    }

    /**
     * Finds a team by its unique identifier.
     *
     * @param id The UUID of the team.
     * @return The found Team entity.
     * @throws ResourceNotFoundException if no team with the given ID is found.
     */
    @Transactional(readOnly = true)
    fun findById(id: UUID): Team =
        teamRepository.findById(id).orElseThrow {
            ResourceNotFoundException("Team", "id", id)
        }

    /**
     * Converts a Team entity to its corresponding detailed DTO, fetching necessary user details.
     * This method is optimized to reduce database queries.
     *
     * @param team The team entity to convert.
     * @return A TeamResponseDTO containing detailed information.
     */
    @Transactional(readOnly = true)
    fun convertTeamToResponseDTO(team: Team): TeamResponseDTO {
        val userIds = team.members.map { it.user.id }
        val users = if (userIds.isNotEmpty()) {
            userRepository.findAllById(userIds).associateBy { it.id }
        } else {
            emptyMap()
        }

        val memberDTOs =
            team.members.mapNotNull { member ->
                users[member.user.id]?.let { user ->
                    TeamMemberDTO(
                        user = user.toSummaryDTO(),
                        roles = member.roles.toList(),
                        joinDate = member.joinDate,
                        statusInTeam = member.statusInTeam
                    )
                }
            }

        return team.toResponseDTO(memberDTOs)
    }
}