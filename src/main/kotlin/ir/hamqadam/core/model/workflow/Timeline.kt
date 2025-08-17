package ir.hamqadam.core.model.workflow

import ir.hamqadam.core.model.workflow.TimelineVisibility
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * [NEW] Represents a timeline, which is a container for a sequence of events or items.
 * A timeline can be owned by a User, Team, or Project.
 */
@Entity
@Table(name = "timelines")
class Timeline(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false) var name: String,
    var description: String?,

    // Polymorphic owner of the timeline
    @Column(nullable = false) val ownerId: UUID,
    @Column(nullable = false, length = 50) val ownerType: String, // "USER", "PROJECT", "TEAM"

    @Enumerated(EnumType.STRING) @Column(nullable = false) var visibility: TimelineVisibility = TimelineVisibility.PRIVATE,
    val createdAt: Instant = Instant.now()
)