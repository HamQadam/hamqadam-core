package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "users")
data class User(
    @Id
    val userId: String? = null, // Can be auto-generated MongoDB ObjectId as String
    // --- Basic Identification ---
    @Field("telegram_id")
    @Indexed(unique = true, sparse = true) // Unique if present, allows nulls
    val telegramId: String? = null,
    @Field("telegram_username")
    val telegramUsername: String? = null,
    @Field("email")
    @Indexed(unique = true, sparse = true) // Unique if present, allows nulls
    val email: String? = null,
    @Field("password_hash")
    val passwordHash: String? = null, // Only if email registration with password
    @Field("full_name")
    val fullName: Map<String?, String?>? = null, // i18n: {"en": "John Doe", "fa": "جان دو"}
    // --- Profile Information ---
    @Field("profile_pictures")
    val profilePictures: List<ProfilePicture?>? = null,
    @Field("bio")
    val bio: Map<String?, String?>? = null, // i18n
    @Field("public_contact_details")
    val publicContactDetails: Map<String?, String?>? = null, // i18n for descriptions, or simple key-value
    @Field("skills")
    val skills: List<String?>? = null, // Could be List<Map<String, String>> if skills themselves are i18n
    @Field("interests")
    val interests: List<String?>? = null, // Similar to skills
    @Field("linked_social_profiles")
    val linkedSocialProfiles: List<SocialProfileLink?>? = null,
    // --- Resume Information ---
    @Field("resume_details_text")
    val resumeDetailsText: Map<String?, String?>? = null, // i18n for textual resume
    @Field("resume_file_url")
    val resumeFileUrl: String? = null, // URL to an uploaded resume file
    @Field("portfolio_links")
    val portfolioLinks: List<String?>? = null,
    // --- Account Status & Auth ---
    @Field("registration_method")
    val registrationMethod: RegistrationMethod? = null, // Enum: TELEGRAM, EMAIL
    @Field("is_email_verified")
    val emailVerified: Boolean = false,
    @Field("is_telegram_verified")
    val telegramVerified: Boolean = false, // Usually true if registered via Telegram
    @Field("account_status")
    val accountStatus: AccountStatus? = null, // Enum: ACTIVE, INACTIVE, SUSPENDED, PENDING_VERIFICATION
    // --- System Activity Links (Storing IDs for relationships) ---
    @Field("team_memberships")
    val teamMemberships: List<TeamMembershipInfo?>? = null,
    @Field("project_contributions")
    val projectContributions: List<ProjectContributionInfo?>? = null,
    @Field("routine_participations")
    val routineParticipations: List<RoutineParticipationInfo?>? = null,
    @Field("authored_post_ids")
    val authoredPostIds: List<String?>? = null, // List of Post IDs
    // --- Settings ---
    @Field("notification_preferences")
    val notificationPreferences: Map<String?, Any?>? = null, // Flexible JSON structure
    @Field("privacy_settings")
    val privacySettings: Map<String?, Any?>? = null, // Flexible JSON structure
    // --- Timestamps ---
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,
    @LastModifiedDate
    @Field("updated_at")
    val updatedAt: LocalDateTime? = null,
    @Field("last_login_at")
    val lastLoginAt: LocalDateTime? = null,
) {
    data class ProfilePicture(
        val url: String? = null,
        val current: Boolean = false,
        @Field("uploaded_at")
        val uploadedAt: LocalDateTime? = null,
    )

    data class SocialProfileLink(
        @Field("platform_name")
        val platformName: String? = null, // e.g., "LinkedIn", "GitHub"
        val url: String? = null,
    )

    data class TeamMembershipInfo(
        @Field("team_id")
        val teamId: String? = null,
        @Field("role_in_team") // For Phase 1, this could be a simple string like "ADMIN" or "MEMBER"
        val roleInTeam: String? = null, // Could be List<String> if multiple roles
        @Field("join_date")
        val joinDate: LocalDateTime? = null,
    )

    data class ProjectContributionInfo(
        @Field("project_id")
        val projectId: String? = null,
        @Field("role_in_project")
        val roleInProject: String? = null, // e.g., "MANAGER", "CONTRIBUTOR"
        @Field("contribution_description")
        val contributionDescription: Map<String?, String?>? = null, // i18n
    )

    data class RoutineParticipationInfo(
        @Field("routine_id")
        val routineId: String? = null,
        @Field("role_in_routine")
        val roleInRoutine: String? = null, // e.g., "ORGANIZER", "ATTENDEE"
    )

    // --- Enums ---
    enum class RegistrationMethod {
        TELEGRAM,
        EMAIL,
    }

    enum class AccountStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        PENDING_VERIFICATION,
        DELETED,
    }
}
