package ir.hamqadam.core.features.journey.repository

import ir.hamqadam.core.features.journey.model.*
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.*

/**
 * Repository for managing Journey entities.
 */
interface JourneyRepository : JpaRepository<Journey, UUID> {

    /** Find a journey by its unique handle. */
    fun findByHandle(handle: String): Journey?

    /** Check if a handle is already in use. */
    fun existsByHandle(handle: String): Boolean
}

/**
 * Repository for managing active presences (memberships) within journeys.
 */
interface JourneyPresenceRepository : JpaRepository<JourneyPresence, UUID> {

    /** Find the presence of a user across any journey. */
    fun findByUserId(userId: UUID): JourneyPresence?

    /** Check if a user already belongs to a journey. */
    fun existsByUserId(userId: UUID): Boolean
}

/**
 * Repository for managing journey invitations.
 */
interface JourneyInviteRepository : JpaRepository<JourneyInvite, UUID> {

    /** Find all active invitations for a given email that have not yet expired. */
    fun findByInviteeEmailAndExpiresAtAfter(
        email: String,
        now: Instant,
    ): List<JourneyInvite>

    /** Find an invitation by its unique invitation code. */
    fun findByCode(code: String): JourneyInvite?
}

/**
 * Repository for managing journey reservations (pre-journey drafts).
 */
interface JourneyReservationRepository : JpaRepository<JourneyReservation, UUID> {

    /** Find a reservation by its handle, regardless of expiration or claim state. */
    fun findByHandle(handle: String): JourneyReservation?

    /**
     * Find an active, unclaimed reservation by token.
     *
     * Used when a user attempts to claim a journey draft via token link.
     */
    fun findByTokenAndStatusAndExpiresAtAfter(
        token: String,
        status: JourneyReservationStatus,
        now: Instant,
    ): JourneyReservation?
}
