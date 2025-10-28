package ir.hamqadam.core.features.financial.model

import ir.hamqadam.core.share.model.AssignmentScope
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Represents a budget for a project or team.
 */
@Entity
@Table(name = "budgets")
class Budget(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var amount: BigDecimal,

    // The scope this budget applies to
    val scopeId: UUID,
    @Enumerated(EnumType.STRING)
    val scope: AssignmentScope, // e.g., PROJECT or TEAM

    val startDate: Instant,
    val endDate: Instant
)