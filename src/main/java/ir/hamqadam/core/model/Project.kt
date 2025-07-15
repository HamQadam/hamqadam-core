package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "projects")
data class Project(
    @Id
    val projectId: String? = null,
    // --- Basic Information ---
    @Field("project_name")
    val projectName: Map<String, String>, // i18n
    @Field("project_handle")
    @Indexed(unique = true, sparse = true) // Unique if provided
    val projectHandle: String? = null,
    @Field("descriptive_post_id")
    val descriptivePostId: String? = null, // ID of the Post describing this project
    @Field("creator_info")
    val creatorInfo: CreatorInfo,
    @Field("status")
    val status: ProjectStatus, // Phase 1: Enum for fixed workflow stages
    @Field("visibility")
    val visibility: ProjectVisibility, // Enum: PUBLIC, PRIVATE_TO_MEMBERS
    @Field("start_date")
    val startDate: LocalDateTime? = null,
    @Field("end_date_or_deadline")
    val endDateOrDeadline: LocalDateTime? = null,
    // --- Teams & Contributors ---
    @Field("managing_team_ids") // Teams primarily responsible
    val managingTeamIds: List<String> = emptyList(),
    @Field("contributing_teams") // Other teams involved
    val contributingTeams: List<ContributingTeamInfo> = emptyList(),
    @Field("individual_contributors")
    val individualContributors: List<IndividualContributorInfo> = emptyList(),
    // --- Project Content & Components (mostly links or references for Phase 1) ---
    @Field("project_goals")
    val projectGoals: Map<String, String> = emptyMap(), // i18n
    @Field("project_scope")
    val projectScope: Map<String, String> = emptyMap(), // i18n
    @Field("project_deliverables")
    val projectDeliverables: Map<String, String> = emptyMap(), // i18n
    // For Phase 1, actual task/issue management might be simplified or external
    @Field("tasks_reference_info")
    val tasksReferenceInfo: String? = null, // e.g., "See Trello board: <link>" or simple task list ID
    @Field("project_plan_link_or_data")
    val projectPlanLinkOrData: String? = null, // URL or reference
    @Field("project_resources_links")
    val projectResourcesLinks: List<ResourceLink> = emptyList(),
    @Field("linked_routine_ids")
    val linkedRoutineIds: List<String> = emptyList(), // Routines specific to this project
    @Field("project_updates_post_ids")
    val projectUpdatesPostIds: List<String> = emptyList(), // Posts that are updates for this project
    // --- Settings ---
    @Field("communication_channels")
    val communicationChannels: List<CommunicationChannel> = emptyList(),
    // --- Timestamps ---
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,
    @LastModifiedDate
    @Field("updated_at")
    val updatedAt: LocalDateTime? = null,
) {
    data class CreatorInfo(
        @Field("creator_type")
        val creatorType: CreatorType, // Enum: USER, TEAM
        @Field("creator_id")
        val creatorId: String, // UserId or TeamId
        @Field("acting_user_id")
        val actingUserId: String, // UserId who performed the action
    )

    data class ContributingTeamInfo(
        @Field("team_id")
        val teamId: String,
        @Field("role_in_project")
        val roleInProject: String, // e.g., "Development", "Marketing"
    )

    data class IndividualContributorInfo(
        @Field("user_id")
        val userId: String,
        @Field("role_in_project")
        val roleInProject: String,
        @Field("contribution_description")
        val contributionDescription: Map<String, String>, // i18n
    )

    data class ResourceLink(
        val title: Map<String, String>, // i18n
        val url: String,
        val description: Map<String, String>, // i18n
    )

    data class CommunicationChannel(
        val name: Map<String, String>, // i18n e.g., "Telegram Group", "Slack Channel"
        val link: String,
    )

    // --- Enums ---
    enum class CreatorType {
        USER,
        TEAM,
    }

    enum class ProjectStatus {
        IDEA_PROPOSAL,
        PLANNING,
        IN_PROGRESS,
        ON_HOLD,
        COMPLETED,
        ARCHIVED,
        CANCELLED,
    }

    enum class ProjectVisibility {
        PUBLIC,
        PRIVATE_TO_MEMBERS, // Only members of associated teams/contributors
    }
}
