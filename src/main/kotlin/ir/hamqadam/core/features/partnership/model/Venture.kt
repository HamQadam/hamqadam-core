package ir.hamqadam.core.features.partnership.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

/**
 * Represents the top-level venture, company, or project.
 * Equity pools, profit pools, and commitments are all scoped to a Venture.
 *
 * @property id The unique identifier for the venture.
 * @property name The official name of the venture (e.g., "Innovate Inc.").
 */
@Entity
data class Venture(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String
)