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
import ir.hamqadam.core.features.journey.model.Journey
import ir.hamqadam.core.features.journey.model.JourneyInvite
import ir.hamqadam.core.features.journey.model.JourneyMember
import ir.hamqadam.core.features.journey.model.JourneyReservation
import ir.hamqadam.core.features.journey.model.JourneyRole
import ir.hamqadam.core.features.journey.repository.JourneyInviteRepository
import ir.hamqadam.core.features.journey.repository.JourneyMemberRepository
import ir.hamqadam.core.features.journey.repository.JourneyRepository
import ir.hamqadam.core.features.journey.repository.JourneyReservationRepository
import ir.hamqadam.core.features.notification.service.EmailService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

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
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createJourney(
        request: JourneyCreationRequestDTO,
        creator: User,
    ): Journey {
        // 1. A user can only have one journey.
        // TODO( we can use require for these checks )
        if (journeyMemberRepository.existsByUserId(creator.id)) {
            throw ConflictException("journey.user.alreadyInJourney", "Journey", creator.id)
        }

        // 2. The journey and infrastructure handle must be unique.
        if (journeyRepository.existsByHandle(request.handle) || infrastructureRepository.existsByHandle(request.handle)) {
            // Also check infra handles
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }
        // 3. The domain must also be unique.
        if (domainRepository.existsByDomainName(request.handle)) {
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

    fun findById(journeyId: UUID): Journey =
        journeyRepository
            .findById(journeyId)
            .orElseThrow { ResourceNotFoundException("journey.notFound", "journey", journeyId) }

    fun findJourneyByUserId(userId: UUID): Journey? = journeyMemberRepository.findByUserId(userId)?.journey

    @Transactional
    fun updateJourney(
        journeyId: UUID, // TODO(uuid?)
        request: JourneyUpdateRequestDTO,
    ): Journey {
        val journey = findById(journeyId)
        journey.name = request.name
        journey.description = request.description
        return journeyRepository.save(journey)
    }

    @Transactional
    fun createInvitation(journeyId: UUID): JourneyInvite =
        journeyInviteRepository.save(
            JourneyInvite(
                journey = findById(journeyId),
                expiresAt = Instant.now().plus(7, ChronoUnit.DAYS), // Invites are valid for 7 days
            ),
        )

    @Transactional
    fun createInvitation(
        journeyId: UUID,
        inviteeEmail: String?,
        inviter: User,
    ): JourneyInvite {
        val journey = findById(journeyId)

        val invite =
            JourneyInvite(
                journey = journey,
                expiresAt = Instant.now().plus(7, ChronoUnit.DAYS),
                inviteeEmail = inviteeEmail,
            )
        val savedInvite = journeyInviteRepository.save(invite)
        // TODO(Is this async?)
        inviteeEmail?.let { email ->
            val inviteLink = "$frontendBaseUrl/register/${savedInvite.code}"
            runCatching {
                emailService.sendJourneyInvitationEmail(
                    toEmail = email,
                    inviterName = inviter.fullName.toString(),
                    journeyName = journey.name,
                    inviteLink = inviteLink,
                )
            }.onFailure { logger.error("Failed to send invitation email to $email", it) }
        }
        return savedInvite
    }

    fun checkHandleExists(domainName: String): Boolean = journeyRepository.existsByHandle(domainName)

    @Transactional
    fun joinJourneyWithInvite(
        inviteCode: String,
        user: User,
    ): Journey {
        val invite =
            journeyInviteRepository.findByCode(inviteCode) ?: throw ResourceNotFoundException(
                "journey.invite.notFound",
                "journey",
                inviteCode,
            )

        if (invite.expiresAt.isBefore(Instant.now())) {
            journeyInviteRepository.delete(invite) // Clean up expired invite
            throw BadRequestException("journey.invite.expired")
        }

        if (journeyMemberRepository.existsByUserId(user.id)) {
            throw ConflictException("journey.user.alreadyInJourney", "journey", user.id)
        }
        // Optional: Delete the invite after it's used to make it a single-use code
        // journeyInviteRepository.delete(invite)
        return invite.journey
            .apply {
                members.add(JourneyMember(journey = this, user = user, role = JourneyRole.PARTICIPANT))
            }.let { journeyRepository.save(it) }
    }

    @Transactional
    fun processPendingInvitesForUser(newUser: User) =
        journeyInviteRepository
            .findByInviteeEmailAndExpiresAtAfter(newUser.email!!, Instant.now())
            .forEach { invite ->
                // TODO(big chunk of sequential)
                // Check if user is already in a journey before joining
                if (journeyMemberRepository.findByUserId(newUser.id) == null) {
                    joinJourneyWithInvite(invite.code, newUser)
                }
            }

    @Transactional
    fun reserveJourney(request: JourneyReservationRequestDTO): JourneyReservation {
        // Check if handle is taken in either real journeys or other reservations
        if (journeyRepository.findByHandle(request.handle) != null || journeyReservationRepository.findByHandle(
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
            journeyReservationRepository.findByTokenAndIsClaimedFalseAndExpiresAtAfter(token, Instant.now())
                ?: throw ResourceNotFoundException("journey.reservation.invalidOrExpiredToken", "token", token)
        return reservation // this way we preserve immutability
            .apply {
                isClaimed = true
                journeyReservationRepository.save(this)
            }.let {
                createJourney(
                    JourneyCreationRequestDTO(
                        handle = reservation.handle,
                        name = reservation.name,
                        description = reservation.description,
                        path = reservation.path,
                        creatorRole = reservation.creatorRole,
                    ),
                    newUser,
                )
            }
    }
}