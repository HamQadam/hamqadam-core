package ir.hamqadam.core.model.communication

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a conversation thread that can be attached to any entity.
 * It acts as a container for a sequence of Message entities.
 */
@Entity
@Table(name = "conversations")
class Conversation(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    // --- Polymorphic Relationship ---
    /** The ID of the entity that is the main topic of this conversation. */
    @Column(nullable = false)
    val topicEntityId: UUID,

    /** The type of the topic entity. Example: "PROJECT", "TASK", "QUESTION". */
    @Column(nullable = false, length = 50)
    val topicEntityType: String,

    @OneToMany(mappedBy = "conversation", cascade = [CascadeType.ALL])
    val messages: MutableList<Message> = mutableListOf(),

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

)
