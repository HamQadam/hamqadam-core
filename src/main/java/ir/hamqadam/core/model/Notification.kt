package ir.hamqadam.core.model

import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "notifications")
data class Notification(
    @Id
    val notificationId: String? = null,
    @Indexed
    @Field("recipient_user_id")
    val recipientUserId: String, // The user who should receive this notification
    @Field("actor_user_id")
    val actorUserId: String? = null, // Optional: The user who performed the action that triggered the notification
    @Field("notification_type")
    val notificationType: String, // E.g., "TEAM_INVITATION", "NEW_COMMENT", "TASK_ASSIGNED", "ROUTINE_REMINDER"
    @Field("title")
    val title: Map<String, String>, // i18n: e.g., {"en": "New Team Invitation", "fa": "دعوتنامه تیم جدید"}
    @Field("message")
    val message: Map<String, String>, // i18n: The main content of the notification
    @Field("related_entity_type")
    val relatedEntityType: String? = null, // Optional: e.g., "Team", "Post", "Project", "Task"
    @Field("related_entity_id")
    val relatedEntityId: String? = null, // Optional: ID of the related entity
    @Field("is_read")
    val read: Boolean = false, // Default value for whether the notification is read
    @Field("action_url")
    val actionUrl: String? = null, // Optional: A URL for the user to click (e.g., to view the team invitation)
    @CreatedDate
    @Field("created_at")
    val createdAt: LocalDateTime? = null,
    @Field("read_at")
    val readAt: LocalDateTime? = null, // When the notification was marked as read
)
