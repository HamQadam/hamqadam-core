package ir.hamqadam.core.features.communication.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Tracks the state of a user within a conversation (e.g., unread count, last read).
 */
@Entity
@Table(name = "conversation_participants", uniqueConstraints = [UniqueConstraint(columnNames = ["conversation_id", "user_id"])])
class ConversationParticipant(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    val conversation: Conversation,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    var lastReadAt: Instant = Instant.now(),

    // To calculate unread badge: count(messages) where createdAt > lastReadAt
    var unreadCount: Int = 0
)