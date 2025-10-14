package ir.hamqadam.core.service.partnership

import ir.hamqadam.core.features.partnership.dto.VentureCreationRequest
import ir.hamqadam.core.features.partnership.model.Venture
import ir.hamqadam.core.features.partnership.repository.VentureRepository
import ir.hamqadam.core.features.partnership.service.PartnershipService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class PartnershipServiceTest {

    @Mock
    private lateinit var ventureRepository: VentureRepository

    @InjectMocks
    private lateinit var partnershipService: PartnershipService

    @Test
    fun `createVenture should create and save a new venture`() {
        // ARRANGE
        val request = VentureCreationRequest(name = "Innovate Inc.")

        // When save is called, return the object that was passed to it
        whenever(ventureRepository.save(any<Venture>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = partnershipService.createVenture(request)

        // ASSERT
        assertNotNull(result)
        assertEquals("Innovate Inc.", result.name)
    }
}