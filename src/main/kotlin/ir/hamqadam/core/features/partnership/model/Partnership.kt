package ir.hamqadam.core.features.partnership.model

import jakarta.persistence.*
import java.time.LocalDate

/**
 * Represents the central partnership or joint venture entity.
 * It acts as a container for partners and their agreements.
 *
 * @property id The unique identifier for the partnership.
 * @property name The official name of the partnership (e.g., "Innovate & Scale Joint Venture").
 * @property type The legal or strategic type of the partnership.
 * @property status The current operational status of the partnership.
 * @property startDate The date the partnership officially began.
 * @property endDate The planned or actual end date of the partnership. Can be null for ongoing partnerships.
 */
@Entity
data class Partnership(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String,

    @Enumerated(EnumType.STRING)
    val type: PartnershipType,

    @Enumerated(EnumType.STRING)
    val status: PartnershipStatus = PartnershipStatus.PENDING,
    val startDate: LocalDate,
    val endDate: LocalDate? = null
)

enum class PartnershipType {
    JOINT_VENTURE,
    STRATEGIC_ALLIANCE,
    CHANNEL_PARTNERSHIP
}

enum class PartnershipStatus {
    PENDING,
    ACTIVE,
    DISSOLVED
}