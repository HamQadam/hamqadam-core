/**
 * @file src/main/kotlin/ir/hamqadam/core/features/common/event/DomainEvents.kt
 */
package ir.hamqadam.core.features.common.event

import ir.hamqadam.core.features.identity.model.User
import java.util.UUID

/**
 * Base class for gamification-relevant events.
 */
abstract class GamificationEvent(
    val user: User,
    val sourceEntityId: UUID,
    val points: Long
)

class TaskCompletedEvent(
    user: User,
    taskId: UUID
) : GamificationEvent(user, taskId, 10) // 10 points for a task

class ExpenseApprovedEvent(
    user: User,
    expenseId: UUID
) : GamificationEvent(user, expenseId, 5) // 5 points for an approved expense

class BadgeEarnedEvent(
    val user: User,
    val badgeName: String
)