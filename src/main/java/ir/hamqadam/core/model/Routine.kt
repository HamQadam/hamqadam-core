package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "routines")
data class Routine(
    @Id
    val routineId: String? = null,
    // --- Basic Information ---
    @Field("title")
    val title: Map<String, String>, // i18n
    @Field("descriptive_post_id") // Mandatory Post describing the routine
    val descriptivePostId: String,
    @Field("creator_info")
    val creatorInfo: CreatorInfo,
    @Field("status")
    val status: RoutineStatus, // Enum: ACTIVE, PAUSED, COMPLETED, ARCHIVED, CANCELLED
    @Field("visibility")
    val visibility: RoutineVisibility,
    // --- Scheduling & Recurrence ---
    @Field("schedule_type")
    val scheduleType: ScheduleType, // Enum: RECURRING, SINGLE_OCCURRENCE
    @Field("start_datetime")
    val startDatetime: LocalDateTime, // Start of first or single occurrence
    @Field("end_datetime")
    val endDatetime: LocalDateTime? = null, // Optional: End of last or single occurrence
    @Field("recurrence_rule") // e.g., iCalendar RRULE string for RECURRING type
    val recurrenceRule: String? = null,
    @Field("duration") // e.g., "PT1H30M" for 1 hour 30 mins (ISO 8601 duration) or simple minutes
    val duration: String? = null,
    @Field("timezone") // e.g., "Asia/Tehran"
    val timezone: String? = null,
    @Field("next_occurrence_datetime") // Calculated by system
    val nextOccurrenceDatetime: LocalDateTime? = null,
    // --- Content & Execution Details ---
    @Field("purpose_or_goal")
    val purposeOrGoal: Map<String, String> = emptyMap(), // i18n
    @Field("agenda_template")
    val agendaTemplate: Map<String, String> = emptyMap(), // i18n
    @Field("location_or_platform_details")
    val locationOrPlatformDetails: LocationOrPlatformDetails? = null,
    @Field("external_link")
    val externalLink: String? = null, // Optional link to external resource
    // --- Participants & Roles ---
    @Field("participants")
    val participants: List<RoutineParticipant> = emptyList(),
    @Field("max_participants")
    val maxParticipants: Int? = null, // Optional
    @Field("rsvp_required")
    val rsvpRequired: Boolean = false,
    // --- Tasks/Responsibilities/Action Items within the Routine ---
    @Field("routine_tasks_or_actions")
    val routineTasksOrActions: List<RoutineTaskOrAction> = emptyList(),
    // --- Links to Other Entities ---
    @Field("linked_project_id")
    val linkedProjectId: String? = null, // Optional
    @Field("linked_team_id")
    val linkedTeamId: String? = null, // Optional
    // --- Notification & Reminder Settings ---
    @Field("reminder_rules") // List of rules for sending reminders
    val reminderRules: List<ReminderRule> = emptyList(),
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
        val creatorType: CreatorType,
        @Field("creator_id")
        val creatorId: String,
        @Field("acting_user_id")
        val actingUserId: String,
    )

    data class LocationOrPlatformDetails(
        val type: LocationType, // Enum: PHYSICAL, ONLINE_LINK, OTHER_PLATFORM
        val details: Map<String, String>, // i18n (e.g., room name, or persistent meeting link)
    )

    data class RoutineParticipant(
        @Field("participant_type")
        val participantType: ParticipantType, // Enum: USER, TEAM_REPRESENTATIVE
        @Field("participant_id")
        val participantId: String, // UserId or TeamId
        @Field("role_in_routine")
        val roleInRoutine: String, // e.g., "Organizer", "Attendee"
        @Field("invitation_status")
        val invitationStatus: InvitationStatus, // Enum: INVITED, ACCEPTED, DECLINED
        @Field("is_optional")
        val optional: Boolean = false,
    )

    data class RoutineTaskOrAction(
        @Field("task_title")
        val taskTitle: Map<String, String>, // i18n
        @Field("task_description")
        val taskDescription: Map<String, String>, // i18n
        @Field("assigned_to_role_in_routine")
        val assignedToRoleInRoutine: String, // Role name
        @Field("assigned_to_user_id")
        val assignedToUserId: String? = null, // Optional specific user
        @Field("due_condition")
        val dueCondition: String, // e.g., "before_each_occurrence", "after_each_occurrence"
        @Field("tracking_post_id_template")
        val trackingPostIdTemplate: String? = null, // Optional template for updates
    )

    data class ReminderRule(
        val offset: String, // e.g., "PT-1H" (1 hour before), "PT-1D" (1 day before) ISO 8601 duration
        @Field("message_template_key")
        val messageTemplateKey: String, // Key for a localized message template
    )

    // --- Enums ---
    enum class CreatorType { USER, TEAM }

    enum class RoutineStatus { ACTIVE, PAUSED, COMPLETED, ARCHIVED, CANCELLED }

    enum class RoutineVisibility { PUBLIC, UNLISTED, PRIVATE_TO_PARTICIPANTS, TEAM_ONLY, PROJECT_MEMBERS_ONLY }

    enum class ScheduleType { RECURRING, SINGLE_OCCURRENCE }

    enum class LocationType { PHYSICAL_LOCATION, ONLINE_MEETING_LINK, OTHER_PLATFORM }

    enum class ParticipantType { USER, TEAM_REPRESENTATIVE }

    enum class InvitationStatus { INVITED, ACCEPTED, DECLINED, TENTATIVE }
}
