/**
 * @file src/main/kotlin/ir/hamqadam/core/features/gamification/repository/GamificationRepositories.kt
 */
package ir.hamqadam.core.features.gamification.repository

import ir.hamqadam.core.features.gamification.model.Badge
import ir.hamqadam.core.features.gamification.model.UserBadge
import ir.hamqadam.core.features.gamification.model.UserScore
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.Optional
import java.util.UUID

interface UserScoreRepository : JpaRepository<UserScore, UUID> {
    fun findByUserIdAndScopeTypeAndScopeId(userId: UUID, scopeType: AssignmentScope, scopeId: UUID): Optional<UserScore>

    // For Leaderboard: Get top users in a specific scope
    @Query("SELECT us FROM UserScore us WHERE us.scopeType = :scopeType AND us.scopeId = :scopeId ORDER BY us.points DESC")
    fun findTopUsers(scopeType: AssignmentScope, scopeId: UUID, pageable: Pageable): List<UserScore>

    // Global Leaderboard (System wide points aggregation requires more complex query or a separate 'SYSTEM' scope entry)
    // Here we assume 'SYSTEM' scope holds global points.
}

interface BadgeRepository : JpaRepository<Badge, UUID> {
    fun findByName(name: String): Optional<Badge>
}

interface UserBadgeRepository : JpaRepository<UserBadge, UUID> {
    fun findByUserId(userId: UUID): List<UserBadge>
    fun existsByUserIdAndBadgeId(userId: UUID, badgeId: UUID): Boolean
}