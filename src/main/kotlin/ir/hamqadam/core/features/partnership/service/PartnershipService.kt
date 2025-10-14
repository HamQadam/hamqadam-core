package ir.hamqadam.core.features.partnership.service

import ir.hamqadam.core.features.partnership.dto.VentureCreationRequest
import ir.hamqadam.core.features.partnership.model.Venture
import ir.hamqadam.core.features.partnership.repository.VentureRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Service layer for managing Partnerships and Ventures.
 * This is the foundational service for the partnership module.
 */
@Service
@Transactional
class PartnershipService(
    private val ventureRepository: VentureRepository,
) {
    /**
     * Creates a new Venture.
     * @param request The DTO containing the venture's name.
     * @return The newly created Venture entity.
     */
    fun createVenture(request: VentureCreationRequest): Venture =
        ventureRepository.save(
            Venture(name = request.name),
        )
}