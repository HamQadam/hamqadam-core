package ir.hamqadam.core.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "teams")
data class Team(
    @Id
    val teamId: String? = null,

    // --- Basic Information ---
    @Field("team_name")
    val teamName: Map<String, String>, // i18n

    @Field("team_handle")
    @Indexed(unique = true)
    val teamHandle: String, // Unique, short identifier (e.g., @team_alpha)

    @Field("creator_user_id")
    val creatorUserId: String, // User ID of the team founder

    @Field("introductory_post_id")
    val introductoryPostId: String, // ID of the Post that introduces this team

    @Field("description")
    val description: Map<String, String>, // i18n, can be a summary or distinct from intro post

    @Field("profile_picture_url")
    val profilePictureUrl: String? = null,

    @Field("cover_picture_url")
    val coverPictureUrl: String? = null,

    // --- Membership and Roles ---
    @Field("members")
    val members: List<TeamMember> = emptyList(),

    // For Phase 1, defined_team_roles might be simple strings used in TeamMember.roles.
    // For more advanced RBAC, this could link to a global Role entity with a team scope.
    @Field("defined_team_roles") // e.g., ["Lead Developer", "Designer", "QA"] specific to this team context
    val definedTeamRoles: List<Map<String, String>> = emptyList(), // Each map is i18n for role name/description

    // --- Team Content & Associations ---
    @Field("linked_telegram_group_id")
    val linkedTelegramGroupId: String? = null, // Optional

    @Field("associated_project_ids")
    val associatedProjectIds: List<String> = emptyList(), // List of Project IDs

    @Field("associated_routine_ids")
    val associatedRoutineIds: List<String> = emptyList(), // List of Routine IDs

    @Field("authored_content_ids")
    val authoredContentIds: List<String> = emptyList(), // List of Post IDs authored by this team

    @Field("team_portfolio_links")
    val teamPortfolioLinks: List<String> = emptyList(),

    // --- Structure & Relations ---
    @Field("parent_team_id")
    val parentTeamId: String? = null, // If this is a sub-team

    @Field("child_team_ids")
    val childTeamIds: List<String> = emptyList(), // List of sub-team IDs

    @Field("collaboration_agreements_ids") // Could point to a separate collection or be embedded if simple
    val collaborationAgreementIds: List<String> = emptyList(), // IDs of agreements with other teams

    // --- Settings ---
    @Field("visibility")
    val visibility: TeamVisibility, // Enum: PUBLIC, PRIVATE

    @Field("membership_approval_required")
    val membershipApprovalRequired: Boolean = false, // For public teams

    @Field("team_status")
    val teamStatus: TeamStatus, // Enum: ACTIVE, ARCHIVED, DISBANDED

    // --- Timestamps ---
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,

    @LastModifiedDate
    @Field("updated_at")
    val updatedAt: LocalDateTime? = null
) {
    data class TeamMember(
        @Field("user_id")
        val userId: String,
        val roles: List<String> = emptyList(), // Simple role names for Phase 1 (e.g., "ADMIN", "EDITOR", "MEMBER")
        @Field("join_date")
        val joinDate: LocalDateTime? = null,
        @Field("status_in_team")
        val statusInTeam: MemberStatus // Enum: ACTIVE, PENDING_APPROVAL, INVITED
    )

    // --- Enums ---
    enum class TeamVisibility {
        PUBLIC, PRIVATE
    }

    enum class TeamStatus {
        ACTIVE, ARCHIVED, DISBANDED
    }

    enum class MemberStatus {
        ACTIVE, PENDING_APPROVAL, INVITED
    }
}