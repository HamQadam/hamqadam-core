package ir.hamqadam.core.model.workflow

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * [NEW] Represents a single entry on a Timeline.
 * This entry is polymorphic and can point to any other entity like a Task, Sprint, Event, or Achievement.
 */
@Entity
@Table(name = "timeline_entries")
class TimelineEntry(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "timeline_id", nullable = false) val timeline: Timeline,

    // The actual entity this timeline entry represents
    @Column(nullable = false) val entryEntityId: UUID,
    @Column(nullable = false, length = 50) val entryEntityType: String, // "TASK", "EVENT", "SPRINT", "ACHIEVEMENT"

    // Optional override for title and dates if you don't want to fetch the original entity
    var titleOverride: String?,
    var startTime: Instant,
    var endTime: Instant?,

    @Column(nullable = false) var displayOrder: Int = 0, // For manual sorting on the timeline
    val createdAt: Instant = Instant.now()
)