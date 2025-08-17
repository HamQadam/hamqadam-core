package ir.hamqadam.core.model.rbac

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * A generic entity for handling all types of membership-related requests.
 *
 * This model standardizes the process for:
 * - A user being INVITED to join a target entity (like a Team or Project).
 * - A user sending a JOIN_REQUEST to a target entity.
 *
 * It tracks the lifecycle of the request from PENDING to a resolved state
 * (ACCEPTED, REJECTED, CANCELED).
 */
@Entity
@Table(name = "requests")
class MembershipRequest(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    // The entity this request is targeting (e.g., a Project, Team, Event).
    @Column(nullable = false)
    val targetEntityId: UUID,
    @Column(nullable = false, length = 50)
    val targetEntityType: String, // "PROJECT", "TEAM", "EVENT"

    // The user who initiated the request (e.g., asking to join). Null if it's an invitation.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id")
    val requester: User?,

    // The user who is being invited. Null if it's a join request.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invitee_id")
    val invitee: User?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: RequestStatus = RequestStatus.PENDING,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: RequestType, // INVITATION or JOIN_REQUEST

    val message: String?, // A message from the requester or inviter.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_id")
    var resolvedBy: User?,

    var resolvedAt: Instant?,
    val createdAt: Instant = Instant.now()
)

enum class RequestType { INVITATION, JOIN_REQUEST }
enum class RequestStatus { PENDING, ACCEPTED, REJECTED, CANCELED }