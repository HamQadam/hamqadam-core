package ir.hamqadam.core.model.financial

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Project
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
* Represents a single expense record.
*/
@Entity
@Table(name = "expenses")
class Expense(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    val project: Project? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_user_id", nullable = false)
    val submittedBy: User,

    @Column(nullable = false, precision = 19, scale = 4)
    var amount: BigDecimal,

    var description: String,

    @Column(nullable = false)
    val parentEntityId: UUID,
    @Column(nullable = false, length = 50)
    val parentEntityType: String, // PROJECT or TEAM


    @OneToMany(mappedBy = "expense", cascade = [CascadeType.ALL], orphanRemoval = true)
    var shares: MutableList<ExpenseShare> = mutableListOf(),

    @Enumerated(EnumType.STRING)
    var status: ExpenseStatus, // PENDING, APPROVED, REJECTED

    val transactionDate: Instant,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)

enum class ExpenseStatus {
    PENDING, APPROVED, REJECTED
}