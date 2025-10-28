package ir.hamqadam.core.features.partnership.repository

import ir.hamqadam.core.features.partnership.model.Venture
import org.springframework.data.jpa.repository.JpaRepository


/**
 * Repository for managing Venture entities.
 */
interface VentureRepository : JpaRepository<Venture, Long>