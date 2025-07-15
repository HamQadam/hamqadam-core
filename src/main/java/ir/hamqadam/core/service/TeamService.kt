package ir.hamqadam.core.service

import ir.hamqadam.core.model.Team
import ir.hamqadam.core.model.Team.TeamStatus
import ir.hamqadam.core.model.Team.TeamVisibility
import ir.hamqadam.core.model.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.*

interface TeamService {
    /**
     * Creates a new team.
     * The introductory post should be created separately and its ID provided.
     * The actingUser will be the creator and initial admin of the team.
     *
     * @param teamName             i18n map of the team name.
     * @param teamHandle           Unique handle for the team.
     * @param introductoryPostId   ID of the introductory post.
     * @param description          i18n map of the team description.
     * @param visibility           Visibility of the team.
     * @param membershipApprovalRequired Whether membership requires approval for public teams.
     * @param actingUser           The user creating the team.
     * @return The created Team object.
     * @throws ir.hamqadam.core.exception.ValidationException if teamHandle already exists or data is invalid.
     */
    fun createTeam(
        teamName: MutableMap<String?, String?>?,
        teamHandle: String?,
        introductoryPostId: String?,
        description: MutableMap<String?, String?>?,
        visibility: TeamVisibility?,
        membershipApprovalRequired: Boolean,
        actingUser: User?
    ): Team?

    /**
     * Finds a team by its ID.
     *
     * @param teamId The ID of the team.
     * @return An Optional containing the team if found.
     */
    fun findTeamById(teamId: String?): Optional<Team?>?

    /**
     * Finds a team by its unique handle.
     *
     * @param teamHandle The handle of the team.
     * @return An Optional containing the team if found.
     */
    fun findTeamByHandle(teamHandle: String?): Optional<Team?>?

    /**
     * Updates an existing team's information.
     *
     * @param teamId            The ID of the team to update.
     * @param updatedTeamFields A Team object or DTO with fields to update.
     * (For this example, individual updatable fields are listed)
     * @param actingUserId      ID of the user performing the update (for permission checks).
     * @return The updated Team object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     */
    fun updateTeamInfo(
        teamId: String?,
        teamName: MutableMap<String?, String?>?,  // i18n
        description: MutableMap<String?, String?>?,  // i18n
        profilePictureUrl: String?,
        coverPictureUrl: String?,
        visibility: TeamVisibility?,
        membershipApprovalRequired: Boolean,
        actingUserId: String?
    ): Team?

    /**
     * Invites a user to join a team.
     *
     * @param teamId          The ID of the team.
     * @param userIdToInvite  The ID of the user to invite.
     * @param rolesForUser    List of roles (strings for Phase 1) to assign initially.
     * @param actingUserId    ID of the user performing the invitation.
     * @return The updated Team object or a confirmation message.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or userToInvite not found.
     * @throws ir.hamqadam.core.exception.ValidationException if user is already a member or invited.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     */
    fun inviteUserToTeam(
        teamId: String?,
        userIdToInvite: String?,
        rolesForUser: MutableList<String?>?,
        actingUserId: String?
    ): Team?

    /**
     * Allows a user to respond to a team invitation.
     *
     * @param teamId       The ID of the team.
     * @param invitedUserId The ID of the user who was invited.
     * @param accept       True to accept, false to decline.
     * @return The updated Team object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or invitation not found.
     * @throws ir.hamqadam.core.exception.ValidationException if user was not invited or already responded.
     */
    fun respondToTeamInvitation(teamId: String?, invitedUserId: String?, accept: Boolean): Team?

    /**
     * Allows a user to request membership in a public team.
     *
     * @param teamId        The ID of the public team.
     * @param requestingUserId The ID of the user requesting to join.
     * @return The updated Team object or a confirmation.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team not found.
     * @throws ir.hamqadam.core.exception.ValidationException if team is not public, or user is already member/requested.
     */
    fun requestToJoinTeam(teamId: String?, requestingUserId: String?): Team?

    /**
     * Allows a team admin to approve or reject a membership request.
     *
     * @param teamId          The ID of the team.
     * @param userIdToProcess The ID of the user whose request is being processed.
     * @param approve         True to approve, false to reject.
     * @param actingUserId    ID of the admin performing the action.
     * @return The updated Team object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or request not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     */
    fun processMembershipRequest(
        teamId: String?,
        userIdToProcess: String?,
        approve: Boolean,
        actingUserId: String?
    ): Team?

    /**
     * Updates a member's roles within a team.
     *
     * @param teamId         The ID of the team.
     * @param memberUserId   The ID of the member whose roles are to be updated.
     * @param newRoles       The new list of roles for the member.
     * @param actingUserId   ID of the admin performing the action.
     * @return The updated Team object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or member not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     */
    fun updateTeamMemberRoles(
        teamId: String?,
        memberUserId: String?,
        newRoles: MutableList<String?>?,
        actingUserId: String?
    ): Team?

    /**
     * Removes a member from a team.
     *
     * @param teamId       The ID of the team.
     * @param memberUserId The ID of the member to remove.
     * @param actingUserId ID of the admin performing the action.
     * @return The updated Team object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or member not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     * @throws ir.hamqadam.core.exception.ValidationException if trying to remove the last admin etc.
     */
    fun removeTeamMember(teamId: String?, memberUserId: String?, actingUserId: String?): Team?

    /**
     * Allows a user to leave a team.
     *
     * @param teamId      The ID of the team.
     * @param memberUserId The ID of the user leaving the team.
     * @return The updated Team object or confirmation.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if team or member not found.
     * @throws ir.hamqadam.core.exception.ValidationException if user is last admin and cannot leave.
     */
    fun leaveTeam(teamId: String?, memberUserId: String?): Team?

    /**
     * Changes the status of a team (e.g., archive, disband).
     *
     * @param teamId The ID of the team.
     * @param newStatus The new status for the team.
     * @param actingUserId ID of the user performing the action (must be admin).
     * @return The updated Team object.
     */
    fun changeTeamStatus(teamId: String?, newStatus: TeamStatus?, actingUserId: String?): Team?

    /**
     * Finds all teams with pagination.
     * For admins or public listings.
     *
     * @param pageable Pagination information.
     * @return A Page of Teams.
     */
    fun findAllTeams(pageable: Pageable?): Page<Team?>?

    /**
     * Finds teams where a user is a member.
     * @param userId The ID of the user.
     * @param pageable Pagination information.
     * @return A Page of Teams.
     */
    fun findTeamsByMemberUserId(userId: String?, pageable: Pageable?): Page<Team?>?

    /**
     * Searches for public teams based on a query (e.g., name, description).
     * @param query The search query.
     * @param pageable Pagination information.
     * @return A Page of matching public Teams.
     */
    fun searchPublicTeams(
        query: String?,
        pageable: Pageable?
    ): Page<Team?>? // Sub-team creation could be a separate service or part of more advanced features.
    // For Phase 1, creating a team and manually linking its parent_team_id might suffice if needed.
}