package ir.hamqadam.core.repository.partnership

import ir.hamqadam.core.model.partnership.Venture
import org.springframework.data.jpa.repository.JpaRepository


/**
 * Repository for managing Venture entities.
 */
interface VentureRepository : JpaRepository<Venture, Long>