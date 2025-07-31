package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.team.TeamCreationRequestDTO
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.User
import java.util.UUID

interface TeamService {
    fun createTeam(creationRequest: TeamCreationRequestDTO, actingUser: User): Team

    /**
     * Finds a team by its ID.
     * @param id The UUID of the team.
     * @return The found Team entity.
     * @throws ResourceNotFoundException if no team with the given id is found.
     */
    fun findById(id: UUID): Team

    /**
     * Invites a user to join a team with a specific set of roles.
     * This action is restricted to team administrators.
     *
     * @param teamId The ID of the team to invite the user to.
     * @param userIdToInvite The ID of the user being invited.
     * @param roles The list of roles to assign to the user within the team (e.g., "MEMBER", "MODERATOR").
     * @param actingUser The administrator performing the invitation.
     * @return The updated Team entity with the new invited member.
     */
    fun inviteUserToTeam(teamId: UUID, userIdToInvite: UUID, roles: List<String>, actingUser: User): Team
}