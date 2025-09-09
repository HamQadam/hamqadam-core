package ir.hamqadam.core.repository.journey

import ir.hamqadam.core.model.journey.Journey
import ir.hamqadam.core.model.journey.JourneyInvite
import ir.hamqadam.core.model.journey.JourneyMember
import ir.hamqadam.core.model.journey.JourneyReservation
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant
import java.util.Optional
import java.util.UUID

interface JourneyRepository : JpaRepository<Journey, UUID> {
    fun findByHandle(handle: String): Optional<Journey>
    fun existsByHandle(handle: String): Boolean
}

interface JourneyMemberRepository : JpaRepository<JourneyMember, UUID> {
    fun findByUserId(userId: UUID): Optional<JourneyMember>
}

interface JourneyInviteRepository : JpaRepository<JourneyInvite, UUID> {
    fun findByInviteeEmailAndExpiresAtAfter(email: String, now: Instant): List<JourneyInvite>
    fun findByCode(code: String): Optional<JourneyInvite>
}

interface JourneyReservationRepository : JpaRepository<JourneyReservation, UUID> {
    // Find a reservation that is not expired and not yet claimed.
    fun findByHandle(handle: String): Optional<JourneyReservation>
    fun findByTokenAndIsClaimedFalseAndExpiresAtAfter(token: String, now: Instant): Optional<JourneyReservation>
}