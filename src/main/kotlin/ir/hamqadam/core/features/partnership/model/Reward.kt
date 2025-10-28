package ir.hamqadam.core.features.partnership.model

import jakarta.persistence.*
import java.math.BigDecimal

/**
 * Represents a specific, predefined reward that can be allocated.
 * This is useful for non-standard, one-off bonuses.
 *
 * @property id The unique identifier for the reward.
 * @property venture The venture offering this reward.
 * @property name The name of the reward (e.g., "Project Launch Bonus").
 * @property description A description of what the reward is.
 * @property type The nature of the reward (e.g., cash, gift card, extra vacation days).
 * @property value The monetary value of the reward, if applicable.
 */
@Entity
data class Reward(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venture_id")
    val venture: Venture,

    val name: String,
    val description: String,

    @Enumerated(EnumType.STRING)
    val type: RewardType,
    val value: BigDecimal? = null
)

enum class RewardType {
    CASH, GIFT, NON_CASH_BENEFIT
}