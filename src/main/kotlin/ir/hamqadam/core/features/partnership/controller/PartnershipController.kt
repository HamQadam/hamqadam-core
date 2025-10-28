package ir.hamqadam.core.features.partnership.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.partnership.dto.VentureCreationRequest
import ir.hamqadam.core.features.partnership.dto.VentureResponseDTO
import ir.hamqadam.core.features.partnership.service.PartnershipService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/partnerships")
@Tag(name = "Partnership", description = "Endpoints for managing ventures and partnerships.")
@SecurityRequirement(name = "bearerAuth")
class PartnershipController(
    private val partnershipService: PartnershipService,
) {
    @PostMapping("/ventures")
    @PreAuthorize("hasAuthority('admin:access')") // Only admins can create a new venture for now
    @Operation(summary = "Create a new venture")
    fun createVenture(
        @Valid @RequestBody request: VentureCreationRequest,
    ): ResponseEntity<ApiResponse<VentureResponseDTO>> {
        val venture = partnershipService.createVenture(request)
        val response = VentureResponseDTO(id = venture.id, name = venture.name)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }
}