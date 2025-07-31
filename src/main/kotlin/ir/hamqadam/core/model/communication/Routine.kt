package ir.hamqadam.core.model.communication

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a recurring task or activity, defined by a recurrence rule.
 * This can be a personal habit, a team's weekly report, or any repeating action.
 */
@Entity
@Table(name = "routines")
class Routine(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var title: String,

    @Lob
    @Column(columnDefinition = "TEXT")
    var description: String?,

    /**
     * The recurrence rule in iCalendar (RFC 5545) format.
     * This is a standard and powerful way to define complex repeat patterns.
     * Example: "FREQ=WEEKLY;BYDAY=MO,WE,FR;UNTIL=20251231T235959Z"
     * The application logic will parse this rule to generate instances of the routine.
     */
    @Column(nullable = false)
    var recurrenceRule: String,

//    @Column(nullable = false)
//    val creatorId: UUID, // The User who created the routine.
//
//    @Column
//    var assigneeId: UUID?, // The User this routine is currently assigned to.

    /**
     * The start date from which the routine's occurrences are active.
     */
    @Column(nullable = false)
    var startDate: Instant,

    /**
     * An optional end date after which the routine no longer generates occurrences.
     */
    var endDate: Instant?,


    // --- Polymorphic Relationship for Context ---
    /**
     * The ID of a parent entity this routine is associated with.
     * For example, a routine can belong to a PROJECT's timeline.
     */
    val parentEntityId: UUID?,

    /** The type of the parent entity. Example: "PROJECT", "TEAM". */
    @Column(length = 50)
    val parentEntityType: String?,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now(),




    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "creator_id", nullable = false) val creator: User,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "assignee_id") var assignee: User? = null,
    var nextOccurrence: Instant? = null,

)