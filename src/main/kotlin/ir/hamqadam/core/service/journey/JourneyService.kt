package ir.hamqadam.core.service.journey

import ir.hamqadam.core.dto.infra.DomainRequestDTO
import ir.hamqadam.core.dto.infra.InfraCreationRequestDTO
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
import ir.hamqadam.core.repository.journey.*
import ir.hamqadam.core.service.infrastructure.InfrastructureService
import ir.hamqadam.core.service.notification.EmailService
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
    private val emailService: EmailService, // ✨ 2. تزریق وابستگی EmailService
    private val journeyReservationRepository: JourneyReservationRepository,
    private val infrastructureRepository: InfrastructureRepository,
    private val domainRepository: DomainRepository,
    private val infrastructureService: InfrastructureService,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
) {

    @Transactional
    fun createJourney(request: JourneyCreationRequestDTO, creator: User): Journey {
        // 1. A user can only have one journey.
        if (journeyMemberRepository.findByUserId(creator.id).isPresent) {
            throw ConflictException("journey.user.alreadyInJourney", "Journey", creator.id)
        }
        // 2. The journey and infrastructure handle must be unique.
        if (journeyRepository.findByHandle(request.handle).isPresent ||
            infrastructureRepository.findByHandle(request.handle).isPresent) { // Also check infra handles
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }
        // 3. The domain must also be unique.
        if (domainRepository.findByDomainName(request.handle).isPresent) {
            throw BadRequestException("infra.domain.alreadyExists")
        }

        // ✨ Step 1: Create ALL objects in memory (they are "transient")
        val journey = Journey(
            handle = request.handle,
            name = request.name,
            description = request.description,
            path = request.path
        )
        val member = JourneyMember(
            journey = journey,
            user = creator,
            role = request.creatorRole
        )
        val infrastructure = Infrastructure(
            handle = request.handle,
            name = request.name,
            owner = creator
        )
        val defaultDomain = Domain(
            domainName = request.handle,
            isPrimary = true,
            infrastructure = infrastructure
        )

        // ✨ Step 2: Link all the objects together
        journey.members.add(member)
        infrastructure.domains.add(defaultDomain)
        journey.linkInfrastructure(infrastructure) // This links both sides (Journey <-> Infrastructure)

        // ✨ Step 3: Save ONLY the root entity. Cascade will handle the rest.
        return journeyRepository.save(journey)
    }

    fun existsByHandle(handle: String): Boolean {
        return journeyRepository.existsByHandle(handle)
    }

    fun getJourneyById(journeyId: UUID): Journey {
        return journeyRepository.findById(journeyId)
            .orElseThrow { ResourceNotFoundException("journey.notFound", "journey", journeyId) }
    }

    fun findJourneyByUserId(userId: UUID): Journey? {
        return journeyMemberRepository.findByUserId(userId).map { it.journey }?.orElse(null)
    }

    @Transactional
    fun updateJourney(journeyId: UUID, request: JourneyUpdateRequestDTO): Journey {
        val journey = getJourneyById(journeyId)
        journey.name = request.name
        journey.description = request.description
        return journeyRepository.save(journey)
    }

    @Transactional
    fun createInvitation(journeyId: UUID): JourneyInvite {
        val journey = getJourneyById(journeyId)
        val invite = JourneyInvite(
            journey = journey,
            expiresAt = Instant.now().plus(7, ChronoUnit.DAYS) // Invites are valid for 7 days
        )
        return journeyInviteRepository.save(invite)
    }
    @Transactional
    fun createInvitation(journeyId: UUID, inviteeEmail: String?, inviter: User): JourneyInvite {
        val journey = getJourneyById(journeyId)

        // Optional: Check if the user is already a member
        // if (inviteeEmail != null && journey.members.any { it.user.email == inviteeEmail }) { ... }

        val invite = JourneyInvite(
            journey = journey,
            expiresAt = Instant.now().plus(7, ChronoUnit.DAYS),
            inviteeEmail = inviteeEmail
        )
        val savedInvite = journeyInviteRepository.save(invite)

        // ✨ 3. اگر ایمیلی ارائه شده بود، ایمیل دعوت‌نامه را بفرست
        if (inviteeEmail != null) {
            val inviteLink = "$frontendBaseUrl/register/${savedInvite.code}" // آدرس فرانت‌اند شما
            emailService.sendJourneyInvitationEmail(
                toEmail = inviteeEmail,
                inviterName = inviter.fullName.toString(), // Or use a specific language
                journeyName = journey.name,
                inviteLink = inviteLink
            )
        }

        return savedInvite    }

    @Transactional
    fun joinJourneyWithInvite(inviteCode: String, user: User): Journey {
        val invite = journeyInviteRepository.findByCode(inviteCode)
            .orElseThrow { ResourceNotFoundException("journey.invite.notFound", "journey", inviteCode) }

        if (invite.expiresAt.isBefore(Instant.now())) {
            journeyInviteRepository.delete(invite) // Clean up expired invite
            throw BadRequestException("journey.invite.expired")
        }

        if (journeyMemberRepository.findByUserId(user.id).isPresent) {
            throw ConflictException("journey.user.alreadyInJourney", "journey", user.id)
        }

        val journey = invite.journey
        val newMember = JourneyMember(
            journey = journey,
            user = user,
            role = JourneyRole.PARTICIPANT // New members join as a participant by default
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
            // Check if user is already in a journey before joining
            if (journeyMemberRepository.findByUserId(newUser.id).isEmpty) {
                joinJourneyWithInvite(invite.code, newUser)
            }
        }
    }

    @Transactional
    fun reserveJourney(request: JourneyReservationRequestDTO): JourneyReservation {
        // Check if handle is taken in either real journeys or other reservations
        if (journeyRepository.findByHandle(request.handle).isPresent ||
            journeyReservationRepository.findByHandle(request.handle).isPresent) {
            throw ConflictException("journey.handle.exists", "Journey", request.handle)
        }

        val reservation = JourneyReservation(
            handle = request.handle,
            name = request.name,
            description = request.description,
            path = request.path,
            creatorRole = request.creatorRole
        )
        return journeyReservationRepository.save(reservation)
    }

    @Transactional
    fun claimReservedJourney(token: String, newUser: User): Journey {
        val reservation = journeyReservationRepository.findByTokenAndIsClaimedFalseAndExpiresAtAfter(token, Instant.now())
            .orElseThrow { ResourceNotFoundException("journey.reservation.invalidOrExpiredToken", "token", token) }

        // Mark as claimed to prevent reuse
        reservation.isClaimed = true
        journeyReservationRepository.save(reservation)

        // Create the actual journey using the reserved data
        val journeyRequest = JourneyCreationRequestDTO(
            handle = reservation.handle,
            name = reservation.name,
            description = reservation.description,
            path = reservation.path,
            creatorRole = reservation.creatorRole
        )

        return createJourney(journeyRequest, newUser)
    }
}