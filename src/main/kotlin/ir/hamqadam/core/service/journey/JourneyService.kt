package ir.hamqadam.core.service.journey

import ir.hamqadam.core.dto.journey.JourneyCreationRequestDTO
import ir.hamqadam.core.dto.journey.JourneyReservationRequestDTO
import ir.hamqadam.core.dto.journey.JourneyUpdateRequestDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ConflictException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.infrastructure.Domain
import ir.hamqadam.core.model.infrastructure.Infrastructure
import ir.hamqadam.core.model.journey.*
import ir.hamqadam.core.repository.infrastructure.DomainRepository
import ir.hamqadam.core.repository.infrastructure.InfrastructureRepository
import ir.hamqadam.core.repository.journey.JourneyInviteRepository
import ir.hamqadam.core.repository.journey.JourneyMemberRepository
import ir.hamqadam.core.repository.journey.JourneyRepository
import ir.hamqadam.core.repository.journey.JourneyReservationRepository
import ir.hamqadam.core.service.infrastructure.InfrastructureService
import ir.hamqadam.core.service.notification.EmailService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

@Service
class JourneyService(
    private val journeyRepository: JourneyRepository,
    private val journeyMemberRepository: JourneyMemberRepository,
    private val journeyInviteRepository: JourneyInviteRepository,
    private val emailService: EmailService,
    private val journeyReservationRepository: JourneyReservationRepository,
    private val infrastructureRepository: InfrastructureRepository,
    private val domainRepository: DomainRepository,
    private val infrastructureService: InfrastructureService,
    @Value("\${hamqadam.url.frontend.base}")
    private val frontendBaseUrl: String,
) {
    @Transactional
    fun createJourney(
        request: JourneyCreationRequestDTO,
        creator: User,
    ): Journey {
        // 1. A user can only have one journey.
        // TODO( we can use require for these checks )
        if (journeyMemberRepository.findByUserId(creator.id) != null) {
            throw ConflictException("journey.user.alreadyInJourney", "Journey", creator.id)
        }

        // 2. The journey and infrastructure handle must be unique.
        if (journeyRepository.findByHandle(request.handle) != null ||
            infrastructureRepository
                .findByHandle(
                    request.handle,
                ).isPresent
        ) {
            // Also check infra handles
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }
        // 3. The domain must also be unique.
        if (domainRepository.findByDomainName(request.handle).isPresent) {
            throw BadRequestException("infra.domain.alreadyExists")
        }
        // this can be handled better with helper functions to make sure we get consistency
        val journey =
            Journey(
                handle = request.handle,
                name = request.name,
                description = request.description,
                path = request.path,
            )
        val member =
            JourneyMember(
                journey = journey,
                user = creator,
                role = request.creatorRole,
            )
        val infrastructure =
            Infrastructure(
                handle = request.handle,
                name = request.name,
                owner = creator,
            )
        val defaultDomain =
            Domain(
                domainName = request.handle,
                isPrimary = true,
                infrastructure = infrastructure,
            )

        journey.members.add(member)
        infrastructure.domains.add(defaultDomain) // TODO(make helpers like linkInfrasturcure)
        journey.linkInfrastructure(infrastructure)

        return journeyRepository.save(journey)
    }

    fun existsByHandle(handle: String): Boolean = journeyRepository.existsByHandle(handle)

    fun getJourneyById(journeyId: UUID): Journey =
        journeyRepository
            .findById(journeyId)
            .orElseThrow { ResourceNotFoundException("journey.notFound", "journey", journeyId) }

    fun findJourneyByUserId(userId: UUID): Journey? = journeyMemberRepository.findByUserId(userId)?.journey

    @Transactional
    fun updateJourney(
        journeyId: UUID, // TODO(uuid?)
        request: JourneyUpdateRequestDTO,
    ): Journey {
        val journey = getJourneyById(journeyId)
        journey.name = request.name
        journey.description = request.description
        return journeyRepository.save(journey)
    }

    @Transactional
    fun createInvitation(journeyId: UUID): JourneyInvite =
        journeyInviteRepository.save(
            JourneyInvite(
                journey = getJourneyById(journeyId),
                expiresAt = Instant.now().plus(7, ChronoUnit.DAYS), // Invites are valid for 7 days
            ),
        )

    @Transactional
    fun createInvitation(
        journeyId: UUID,
        inviteeEmail: String?,
        inviter: User,
    ): JourneyInvite {
        val journey = getJourneyById(journeyId)

        // Optional: Check if the user is already a member
        // if (inviteeEmail != null && journey.members.any { it.user.email == inviteeEmail }) { ... }

        val invite =
            JourneyInvite(
                journey = journey,
                expiresAt = Instant.now().plus(7, ChronoUnit.DAYS),
                inviteeEmail = inviteeEmail,
            )
        val savedInvite = journeyInviteRepository.save(invite)

        // ✨ 3. اگر ایمیلی ارائه شده بود، ایمیل دعوت‌نامه را بفرست
        if (inviteeEmail != null) {
            val inviteLink = "$frontendBaseUrl/register/${savedInvite.code}" // آدرس فرانت‌اند شما
            emailService.sendJourneyInvitationEmail(
                toEmail = inviteeEmail,
                inviterName = inviter.fullName.toString(), // Or use a specific language
                journeyName = journey.name,
                inviteLink = inviteLink,
            )
        }

        return savedInvite
    }

    @Transactional
    fun joinJourneyWithInvite(
        inviteCode: String,
        user: User,
    ): Journey {
        val invite =
            journeyInviteRepository
                .findByCode(inviteCode)
                ?: throw ResourceNotFoundException("journey.invite.notFound", "journey", inviteCode)

        if (invite.expiresAt.isBefore(Instant.now())) {
            journeyInviteRepository.delete(invite) // Clean up expired invite
            throw BadRequestException("journey.invite.expired")
        }

        if (journeyMemberRepository.findByUserId(user.id) != null) {
            throw ConflictException("journey.user.alreadyInJourney", "journey", user.id)
        }

        val journey = invite.journey
        val newMember =
            JourneyMember(
                journey = journey,
                user = user,
                role = JourneyRole.PARTICIPANT, // New members join as a participant by default
            )
        journey.members.add(newMember)

        // Optional: Delete the invite after it's used to make it a single-use code
        // journeyInviteRepository.delete(invite)

        return journeyRepository.save(journey)
    }

    @Transactional
    fun processPendingInvitesForUser(newUser: User) {
        val invites = journeyInviteRepository.findByInviteeEmailAndExpiresAtAfter(newUser.email!!, Instant.now())

        invites.forEach { invite ->
            // TODO(big chunk of sequential)
            // Check if user is already in a journey before joining
            if (journeyMemberRepository.findByUserId(newUser.id) == null) {
                joinJourneyWithInvite(invite.code, newUser)
            }
        }
    }

    @Transactional
    fun reserveJourney(request: JourneyReservationRequestDTO): JourneyReservation {
        // Check if handle is taken in either real journeys or other reservations
        if (journeyRepository.findByHandle(request.handle) != null ||
            journeyReservationRepository
                .findByHandle(
                    request.handle,
                ) != null
        ) {
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }

        return journeyReservationRepository.save(
            JourneyReservation(
                handle = request.handle,
                name = request.name,
                description = request.description,
                path = request.path,
                creatorRole = request.creatorRole,
            ),
        ) // TODO(Saves are actually upserts)
    }

    @Transactional
    fun claimReservedJourney(
        token: String,
        newUser: User,
    ): Journey {
        val reservation =
            journeyReservationRepository
                .findByTokenAndIsClaimedFalseAndExpiresAtAfter(token, Instant.now())
                ?: throw ResourceNotFoundException("journey.reservation.invalidOrExpiredToken", "token", token)

        // Mark as claimed to prevent reuse
        reservation.isClaimed = true
        journeyReservationRepository.save(reservation)

        // Create the actual journey using the reserved data
        val journeyRequest =
            JourneyCreationRequestDTO(
                handle = reservation.handle,
                name = reservation.name,
                description = reservation.description,
                path = reservation.path,
                creatorRole = reservation.creatorRole,
            )

        return createJourney(journeyRequest, newUser)
    }
}
