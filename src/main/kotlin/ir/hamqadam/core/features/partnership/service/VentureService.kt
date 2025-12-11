package ir.hamqadam.core.features.partnership.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.partnership.dto.EquityPoolCreationRequest
import ir.hamqadam.core.features.partnership.dto.ProfitPoolCreationRequest
import ir.hamqadam.core.features.partnership.dto.VentureCreationRequest
import ir.hamqadam.core.features.partnership.model.Equity
import ir.hamqadam.core.features.partnership.model.Profit
import ir.hamqadam.core.features.partnership.model.Venture
import ir.hamqadam.core.features.partnership.repository.EquityRepository
import ir.hamqadam.core.features.partnership.repository.ProfitRepository
import ir.hamqadam.core.features.partnership.repository.VentureRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class VentureService(
    private val ventureRepository: VentureRepository,
    private val equityRepository: EquityRepository,
    private val profitRepository: ProfitRepository
) {

    fun createVenture(request: VentureCreationRequest): Venture {
        return ventureRepository.save(Venture(name = request.name))
    }

    fun addEquityPool(ventureId: Long, request: EquityPoolCreationRequest): Equity {
        val venture = ventureRepository.findById(ventureId)
            .orElseThrow { ResourceNotFoundException("Venture", "id", ventureId) }

        return equityRepository.save(
            Equity(
                venture = venture,
                name = request.name,
                totalUnits = request.totalUnits
            )
        )
    }

    fun addProfitPool(ventureId: Long, request: ProfitPoolCreationRequest): Profit {
        val venture = ventureRepository.findById(ventureId)
            .orElseThrow { ResourceNotFoundException("Venture", "id", ventureId) }

        return profitRepository.save(
            Profit(
                venture = venture,
                periodName = request.periodName,
                totalAmount = request.totalAmount,
                startDate = request.startDate,
                endDate = request.endDate
            )
        )
    }

    @Transactional(readOnly = true)
    fun getVenture(id: Long): Venture =
        ventureRepository.findById(id).orElseThrow { ResourceNotFoundException("Venture", "id", id) }
}