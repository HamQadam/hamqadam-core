package ir.hamqadam.core.service.partnership

import ir.hamqadam.core.dto.partnership.VentureCreationRequest
import ir.hamqadam.core.model.partnership.Venture
import ir.hamqadam.core.repository.partnership.VentureRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Service layer for managing Partnerships and Ventures.
 * This is the foundational service for the partnership module.
 */
@Service
@Transactional
class PartnershipService(
    private val ventureRepository: VentureRepository
) {

    /**
     * Creates a new Venture.
     * @param request The DTO containing the venture's name.
     * @return The newly created Venture entity.
     */
    fun createVenture(request: VentureCreationRequest): Venture {
        // In the future, you can add checks for duplicate names here.
        val venture = Venture(name = request.name)
        return ventureRepository.save(venture)
    }
}