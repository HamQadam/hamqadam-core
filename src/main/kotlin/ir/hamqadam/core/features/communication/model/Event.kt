package ir.hamqadam.core.features.communication.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a scheduled event like a meeting or a deadline.
 */
@Entity
@Table(name = "events")
class Event(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var title: String,
    var description: String?,
    var startTime: Instant,
    var endTime: Instant,
    var location: String?, // Physical address or virtual meeting link

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    val creator: User
)