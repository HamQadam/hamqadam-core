package ir.hamqadam.core.features.partnership.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

/**
 * The central entity linking a Commitment to a specific grant of Equity, Profit, or a Reward.
 * This entity answers: Who gets what, why, how much, and when?
 *
 * @property id The unique identifier for the allocation.
 * @property commitment The commitment that triggers this allocation.
 * @property member The member receiving the allocation.
 * @property resourceType The type of resource being allocated (Equity, Profit, Reward).
 * @property resourceId A reference to the specific pool/reward ID. Can be nullable if not tied to a predefined pool.
 * @property allocationType Specifies if the value is a percentage or a fixed amount.
 * @property value The numeric value of the allocation (e.g., 2.5 for 2.5% or 5000 for 5000 units).
 * @property grantDate The date this allocation was promised.
 * @property vestingDate The date the member gains full access to this allocation. For immediate grants, this is the same as grantDate.
 * @property description Additional notes about this specific allocation.
 */
@Entity
data class Allocation(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commitment_id")
    val commitment: Commitment,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    val member: User,

    @Enumerated(EnumType.STRING)
    val resourceType: ResourceType,

    val resourceId: Long? = null,

    @Enumerated(EnumType.STRING)
    val allocationType: AllocationType,

    val value: BigDecimal,
    val grantDate: LocalDate = LocalDate.now(),
    val vestingDate: LocalDate,
    val description: String
)

enum class ResourceType {
    EQUITY, PROFIT, REWARD
}

enum class AllocationType {
    PERCENTAGE, FIXED_AMOUNT
}