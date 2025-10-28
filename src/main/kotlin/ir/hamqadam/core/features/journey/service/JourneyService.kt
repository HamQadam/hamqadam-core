package ir.hamqadam.core.features.journey.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ConflictException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.infrastructure.model.Domain
import ir.hamqadam.core.features.infrastructure.model.Infrastructure
import ir.hamqadam.core.features.infrastructure.repository.DomainRepository
import ir.hamqadam.core.features.infrastructure.repository.InfrastructureRepository
import ir.hamqadam.core.features.infrastructure.service.InfrastructureService
import ir.hamqadam.core.features.journey.dto.JourneyCreationRequestDTO
import ir.hamqadam.core.features.journey.dto.JourneyReservationRequestDTO
import ir.hamqadam.core.features.journey.dto.JourneyUpdateRequestDTO
import ir.hamqadam.core.features.journey.model.*
import ir.hamqadam.core.features.journey.repository.*
import ir.hamqadam.core.features.notification.service.EmailService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

/**
 * Service layer for managing journeys, invitations, and reservations.
 *
 * Handles the full lifecycle:
 * - Journey creation, updating
 * - Invitation creation and acceptance
 * - Reservation and claim flow for pre-journeys
 */
@Service
class JourneyService(
    private val journeyRepository: JourneyRepository,
    private val journeyPresenceRepository: JourneyPresenceRepository,
    private val journeyInviteRepository: JourneyInviteRepository,
    private val journeyReservationRepository: JourneyReservationRepository,
    private val emailService: EmailService,
    private val infrastructureRepository: InfrastructureRepository,
    private val domainRepository: DomainRepository,
    private val infrastructureService: InfrastructureService,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    // ----------------------------------------
    // Journey Creation / Update
    // ----------------------------------------

    /**
     * Creates a new journey and associated infrastructure.
     * Only one journey per user is allowed.
     */
    @Transactional
    fun createJourney(request: JourneyCreationRequestDTO, creator: User): Journey {
        if (journeyPresenceRepository.existsByUserId(creator.id)) {
            throw ConflictException("journey.user.alreadyInJourney", "Journey", creator.id)
        }

        if (journeyRepository.existsByHandle(request.handle) ||
            infrastructureRepository.existsByHandle(request.handle) ||
            domainRepository.existsByDomainName(request.handle)
        ) {
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }

        val journey = Journey(
            handle = request.handle,
            name = request.name,
            description = request.description,
            path = request.path,
            mode = JourneyMode.EXPLORATION, // Default mode, can be updated later
            state = JourneyState.ACTIVE,
        )

        val presence = JourneyPresence(
            journey = journey,
            user = creator,
            role = request.creatorRole,
            state = PresenceState.ACTIVE,
        )

        val infrastructure = Infrastructure(
            handle = request.handle,
            name = request.name,
            owner = creator,
        )

        val defaultDomain = Domain(
            domainName = request.handle,
            isPrimary = true,
            infrastructure = infrastructure,
        )

        journey.members.add(presence)
        infrastructure.domains.add(defaultDomain)
        journey.linkInfrastructure(infrastructure)

        return journeyRepository.save(journey)
    }

    /**
     * Updates a journey's basic metadata (name, description).
     */
    @Transactional
    fun updateJourney(journeyId: UUID, request: JourneyUpdateRequestDTO): Journey {
        val journey = findById(journeyId)
        journey.name = request.name
        journey.description = request.description
        return journeyRepository.save(journey)
    }

    /**
     * Fetch a journey by ID.
     */
    fun findById(journeyId: UUID): Journey =
        journeyRepository.findById(journeyId)
            .orElseThrow { ResourceNotFoundException("journey.notFound", "journey", journeyId) }

    /**
     * Fetch a journey by user ID.
     */
    fun findJourneyByUserId(userId: UUID): Journey? =
        journeyPresenceRepository.findByUserId(userId)?.journey

    // ----------------------------------------
    // Invitations
    // ----------------------------------------

    /**
     * Creates a single-use invitation for a journey.
     */
    @Transactional
    fun createInvitation(journeyId: UUID, inviteeEmail: String? = null, inviter: User? = null): JourneyInvite {
        val journey = findById(journeyId)

        val invite = JourneyInvite(
            journey = journey,
            expiresAt = Instant.now().plus(7, ChronoUnit.DAYS),
            inviteeEmail = inviteeEmail
        )

        val savedInvite = journeyInviteRepository.save(invite)

        inviteeEmail?.let { email ->
            val inviteLink = "$frontendBaseUrl/register/${savedInvite.code}"
            runCatching {
                inviter?.let {
                    emailService.sendJourneyInvitationEmail(
                        toEmail = email,
                        inviterName = inviter.fullName.toString(),
                        journeyName = journey.name,
                        inviteLink = inviteLink
                    )
                }
            }.onFailure { logger.error("Failed to send invitation email to $email", it) }
        }

        return savedInvite
    }

    /**
     * Allows a user to join a journey using an invitation code.
     */
    @Transactional
    fun joinJourneyWithInvite(inviteCode: String, user: User): Journey {
        val invite = journeyInviteRepository.findByCode(inviteCode)
            ?: throw ResourceNotFoundException("journey.invite.notFound", "journey", inviteCode)

        if (invite.expiresAt.isBefore(Instant.now())) {
            journeyInviteRepository.delete(invite)
            throw BadRequestException("journey.invite.expired")
        }

        if (journeyPresenceRepository.existsByUserId(user.id)) {
            throw ConflictException("journey.user.alreadyInJourney", "journey", user.id)
        }

        val journey = invite.journey
        val presence = JourneyPresence(
            journey = journey,
            user = user,
//            role = JourneyRole.PARTICIPANT,
            state = PresenceState.ACTIVE,
            entryPoint = JourneyEntryPoint.INVITATION
        )
        journey.members.add(presence)

        // Optional: make the invite single-use
        journeyInviteRepository.delete(invite)

        return journeyRepository.save(journey)
    }

    /**
     * Processes all pending invites for a new user.
     */
    @Transactional
    fun processPendingInvitesForUser(newUser: User) {
        journeyInviteRepository.findByInviteeEmailAndExpiresAtAfter(newUser.email!!, Instant.now())
            .forEach { invite ->
                if (!journeyPresenceRepository.existsByUserId(newUser.id)) {
                    joinJourneyWithInvite(invite.code, newUser)
                }
            }
    }

    // ----------------------------------------
    // Reservations (Pre-Journey Drafts)
    // ----------------------------------------

    /**
     * Creates a pre-journey reservation (draft) for a user.
     */
    @Transactional
    fun reserveJourney(request: JourneyReservationRequestDTO): JourneyReservation {
        if (journeyRepository.findByHandle(request.handle) != null ||
            journeyReservationRepository.findByHandle(request.handle) != null
        ) {
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }

        val reservation = JourneyReservation(
            handle = request.handle,
            name = request.name,
            description = request.description,
            path = request.path,
            creatorRole = request.creatorRole,
            intent = request.intent
        )

        return journeyReservationRepository.save(reservation)
    }

    /**
     * Claims a reservation and converts it into a full Journey.
     */
    @Transactional
    fun claimReservedJourney(token: String, newUser: User): Journey {
        val reservation = journeyReservationRepository.findByTokenAndStatusAndExpiresAtAfter(
            token,
            JourneyReservationStatus.PENDING,
            Instant.now()
        ) ?: throw ResourceNotFoundException(
            "journey.reservation.invalidOrExpiredToken",
            "token",
            token
        )

        reservation.status = JourneyReservationStatus.CLAIMED
        journeyReservationRepository.save(reservation)

        return createJourney(
            JourneyCreationRequestDTO(
                handle = reservation.handle,
                name = reservation.name,
                description = reservation.description,
                path = reservation.path,
                creatorRole = reservation.creatorRole
            ),
            newUser
        )
    }

    // ----------------------------------------
    // Utility / Checks
    // ----------------------------------------

    /**
     * Checks whether a journey handle is already taken.
     */
    fun checkHandleExists(handle: String): Boolean =
        journeyRepository.existsByHandle(handle)
}
