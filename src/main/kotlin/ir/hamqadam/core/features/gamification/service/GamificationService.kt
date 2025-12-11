/**
 * @file src/main/kotlin/ir/hamqadam/core/features/gamification/service/GamificationService.kt
 */
package ir.hamqadam.core.features.gamification.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.event.BadgeEarnedEvent
import ir.hamqadam.core.features.common.event.GamificationEvent
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.gamification.dto.LeaderboardEntryDTO
import ir.hamqadam.core.features.gamification.model.UserBadge
import ir.hamqadam.core.features.gamification.model.UserScore
import ir.hamqadam.core.features.gamification.repository.BadgeRepository
import ir.hamqadam.core.features.gamification.repository.UserBadgeRepository
import ir.hamqadam.core.features.gamification.repository.UserScoreRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.PageRequest
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class GamificationService(
    private val userScoreRepository: UserScoreRepository,
    private val badgeRepository: BadgeRepository,
    private val userBadgeRepository: UserBadgeRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService,
    private val eventPublisher: ApplicationEventPublisher
) {

    /**
     * Reacts to any event that extends GamificationEvent (e.g., TaskCompleted).
     */
    @Async
    @EventListener
    fun handleGamificationEvent(event: GamificationEvent) {
        // 1. Award Points (Global Scope for simplicity, can be context-aware)
        // In a real app, we would extract project ID from event if available to award PROJECT scope points.
        // Here we award SYSTEM scope points.
        addPoints(event.user, event.points, AssignmentScope.SYSTEM, UUID.fromString("00000000-0000-0000-0000-000000000000"))

        // 2. Check Rules for Badges (Simple example)
        checkBadgeEligibility(event.user)
    }

    fun addPoints(user: User, points: Long, scopeType: AssignmentScope, scopeId: UUID) {
        val score = userScoreRepository.findByUserIdAndScopeTypeAndScopeId(user.id, scopeType, scopeId)
            .orElseGet {
                userScoreRepository.save(UserScore(user = user, scopeType = scopeType, scopeId = scopeId, points = 0))
            }

        score.points += points
        userScoreRepository.save(score)
    }

    fun checkBadgeEligibility(user: User) {
        // Example Rule: If user has > 100 points, give "Centurion" badge
        val systemScore = userScoreRepository.findByUserIdAndScopeTypeAndScopeId(
            user.id,
            AssignmentScope.SYSTEM,
            UUID.fromString("00000000-0000-0000-0000-000000000000")
        ).map { it.points }.orElse(0L)

        if (systemScore >= 100) {
            awardBadge(user, "CENTURION")
        }

        // Add more rules here or use a Rule Engine
    }

    fun awardBadge(user: User, badgeName: String) {
        val badge = badgeRepository.findByName(badgeName).orElse(null) ?: return // Skip if badge doesn't exist

        if (!userBadgeRepository.existsByUserIdAndBadgeId(user.id, badge.id)) {
            userBadgeRepository.save(UserBadge(user = user, badge = badge, scopeType = AssignmentScope.SYSTEM, scopeId = null))

            // Notify User
            notificationManager.notifyUser(
                user,
                localeService.getI18nMessage("notification.badge.earned", badge.name),
                "/profile/badges"
            )

            // Publish event so other systems can react (e.g. Feed)
            eventPublisher.publishEvent(BadgeEarnedEvent(user, badge.name))
        }
    }

    @Transactional(readOnly = true)
    fun getLeaderboard(scopeType: AssignmentScope, scopeId: UUID, limit: Int): List<LeaderboardEntryDTO> {
        return userScoreRepository.findTopUsers(scopeType, scopeId, PageRequest.of(0, limit))
            .map {
                LeaderboardEntryDTO(
                    user = it.user.toSummaryDTO(),
                    points = it.points,
                    rank = 0 // Rank calculation can be done in DB or memory
                )
            }
            .mapIndexed { index, dto -> dto.copy(rank = index + 1) }
    }
}