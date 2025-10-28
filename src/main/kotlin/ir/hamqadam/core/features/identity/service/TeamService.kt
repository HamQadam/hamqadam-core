package ir.hamqadam.core.features.identity.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.dto.TeamCreationRequestDTO
import ir.hamqadam.core.features.identity.dto.TeamMemberDTO
import ir.hamqadam.core.features.identity.dto.TeamResponseDTO
import ir.hamqadam.core.features.identity.dto.TeamUpdateRequestDTO
import ir.hamqadam.core.features.identity.model.MemberStatus
import ir.hamqadam.core.features.identity.model.Team
import ir.hamqadam.core.features.identity.model.TeamMember
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.TeamMemberRepository
import ir.hamqadam.core.features.identity.repository.TeamRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.mapper.toSummaryDTO
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*
import kotlin.text.get

/**
 * Service layer for managing teams.
 * Handles business logic related to team creation, updates, and member management.
 */
@Service
@Transactional
class TeamService(
    private val teamRepository: TeamRepository,
    private val userRepository: UserRepository,
    private val teamMemberRepository: TeamMemberRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService,
) {
    private val logger: Logger = LoggerFactory.getLogger(TeamService::class.java)

    /**
     * Creates a new team and assigns the creator as the initial admin.
     *
     * @param creationRequest DTO containing details for the new team.
     * @param actingUser The user performing the creation action.
     * @return The newly created Team entity.
     * @throws BadRequestException if the team handle already exists.
     */
    @Transactional
    fun createTeam(
        creationRequest: TeamCreationRequestDTO,
        actingUser: User,
    ): Team {
        if (teamRepository.existsByHandle(creationRequest.handle)) {
            throw BadRequestException("team.handle.alreadyExists")
        }

        val savedTeam =
            teamRepository.save(
                Team(
                    handle = creationRequest.handle,
                    name = creationRequest.name,
                    logoUrl = null,
                ),
            )

        val savedMember =
            teamMemberRepository.save(
                TeamMember(
                    user = actingUser,
                    team = savedTeam,
                    roles = mutableSetOf("ADMIN", "MEMBER"),
                    joinDate = Instant.now(),
                    statusInTeam = MemberStatus.ACTIVE,
                ),
            )
        return savedTeam
            .apply {
                members.add(savedMember)
            }.also {
                logger.info("Team '${savedTeam.handle}' created by user '${actingUser.email}'.")
            }
    }

    /**
     * [NEW] Updates an existing team's information.
     *
     * @param teamId The ID of the team to update.
     * @param request DTO containing the new information.
     * @return The updated Team entity.
     */
    @Transactional
    fun updateTeam(
        teamId: UUID,
        request: TeamUpdateRequestDTO,
    ): Team =
        findById(teamId)
            .apply {
                request.name?.takeIf { it.toString().isNotBlank() }?.let { name = it }
                request.logoUrl?.let { logoUrl = it }
                updatedAt = Instant.now()
            }.also {
                logger.info("Team '{}' updated with name '{}' and logo '{}'.", it.handle, it.name, it.logoUrl)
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
    @Transactional
    fun inviteUserToTeam(
        teamId: UUID,
        userIdToInvite: UUID,
        roles: List<String>, // TODO(Make this enum)
        actingUser: User,
    ): Team =
        findById(teamId)
            .apply {
                val userToInvite =
                    userRepository
                        .findById(userIdToInvite)
                        .orElseThrow { ResourceNotFoundException("User", "id", userIdToInvite) }
                if (members.none { it.user.id == userToInvite.id }) throw BadRequestException("team.member.alreadyExists")
                members.add(
                    TeamMember(
                        user = userToInvite,
                        team = this,
                        roles = roles.ifEmpty { listOf("MEMBER") }.toMutableSet(),
                        joinDate = Instant.now(),
                        statusInTeam = MemberStatus.INVITED,
                    ),
                )

                notificationManager.notifyUser(
                    userToInvite,
                    localeService.getI18nMessage(
                        "notification.team.invitation",
                        this.name, // arg {0}
                        actingUser.fullName, // arg {1}
                    ),
                    "/teams/${this.id}/invitations",
                )
            }.also {
                logger.info(
                    "User '{}' invited to team '{}' by '{}'.",
                    it.members
                        .last()
                        .user.email,
                    it.handle,
                    actingUser.email,
                )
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
        val users =
            userRepository.findAllById(team.members.map { it.user.id }).associateBy { it.id }

        val memberDTOs =
            team.members.mapNotNull { member ->
                users[member.user.id]?.let { user ->
                    TeamMemberDTO(
                        user = user.toSummaryDTO(),
                        roles = member.roles.toList(),
                        joinDate = member.joinDate,
                        statusInTeam = member.statusInTeam,
                    )
                }
            }

        return team.toResponseDTO(memberDTOs)
    }
}
