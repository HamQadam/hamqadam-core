package ir.hamqadam.core.features.partnership.model

import jakarta.persistence.*
import java.math.BigInteger

/**
 * Defines a pool of equity for a specific venture.
 * This represents the total "pie" of ownership that can be allocated.
 *
 * @property id The unique identifier for the equity pool.
 * @property venture The venture this equity pool belongs to.
 * @property name A descriptive name (e.g., "Common Stock Pool").
 * @property totalUnits The total number of available equity units (e.g., shares).
 */
@Entity
data class Equity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venture_id")
    val venture: Venture,

    val name: String,
    val totalUnits: BigInteger
)