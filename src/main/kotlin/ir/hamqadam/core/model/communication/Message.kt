package ir.hamqadam.core.model.communication

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Lob
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Represents a single message within a Conversation.
 */
@Entity
@Table(name = "messages")
class Message(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    val conversation: Conversation,

//    @Column(nullable = false)
//    val senderId: UUID, // ID of the User who sent the message.

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    val sender: User,

    // --- Polymorphic "Reply To" Relationship ---
    /**
     * The ID of the entity this message is a reply to.
     * This is extremely powerful, as it allows replying not just to another MESSAGE,
     * but to any entity, like an EXPENSE, FILE, or TASK, creating a rich, contextual link.
     */
    val replyToEntityId: UUID? = null,

    /** The type of the entity being replied to. Example: "MESSAGE", "EXPENSE", "FILE". */
    @Column(length = 50)
    val replyToEntityType: String? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
)