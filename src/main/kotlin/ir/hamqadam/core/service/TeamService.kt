package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.team.TeamCreationRequestDTO
import ir.hamqadam.core.controller.dto.team.TeamMemberDTO
import ir.hamqadam.core.controller.dto.team.TeamResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.mapper.toResponseDTO // FIXED: Import was missing
import ir.hamqadam.core.mapper.toSummaryDTO // FIXED: Import was missing
import ir.hamqadam.core.model.identity.MemberStatus
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.TeamMember
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.TeamRepository
import ir.hamqadam.core.repository.UserRepository
import jakarta.validation.ValidationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
@Transactional
class TeamService(
    private val teamRepository: TeamRepository,
    private val userRepository: UserRepository,
) {
    companion object {
        private val logger: Logger = LoggerFactory.getLogger(TeamService::class.java)
    }

    fun createTeam(
        creationRequest: TeamCreationRequestDTO,
        actingUser: User,
    ): Team {
        if (teamRepository.existsByHandle(creationRequest.handle)) {
            throw ValidationException("Team handle already exists.")
        }

        val newTeam =
            Team(
                handle = creationRequest.handle,
                name = creationRequest.name,
                logoUrl = null,
            )

        val creatorAsMember =
            TeamMember(
                user = actingUser,
                team = newTeam,
                roles = mutableSetOf("ADMIN", "MEMBER"),
                joinDate = Instant.now(),
                statusInTeam = MemberStatus.ACTIVE
            )

        newTeam.members.add(creatorAsMember)
        val savedTeam = teamRepository.save(newTeam)
        logger.info("Team '{}' created by user '{}'.", savedTeam.handle, actingUser.email)
        return savedTeam
    }

    fun inviteUserToTeam(
        teamId: UUID,
        userIdToInvite: UUID,
        roles: List<String>,
        actingUser: User,
    ): Team {
        val team = teamRepository.findById(teamId).orElseThrow { ResourceNotFoundException("Team", "id", teamId) }
        val userToInvite =
            userRepository
                .findById(userIdToInvite)
                .orElseThrow { ResourceNotFoundException("User", "id", userIdToInvite) }

        if (team.members.any { it.user.id == userToInvite.id }) {
            throw BadRequestException("User is already a member or has a pending invitation.")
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
        logger.info("User '{}' invited to team '{}' with roles: {}.", userToInvite.email, team.handle, roles)
        return teamRepository.save(team)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Team =
        teamRepository.findById(id).orElseThrow {
            ResourceNotFoundException("Team", "id", id)
        }

    @Transactional(readOnly = true)
    fun convertTeamToResponseDTO(team: Team): TeamResponseDTO {
        val userIds = team.members.map { it.user.id }
        // Ensure we don't query with an empty list if there are no members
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