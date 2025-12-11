package ir.hamqadam.core.features.partnership.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.partnership.dto.*
import ir.hamqadam.core.features.partnership.service.AgreementService
import ir.hamqadam.core.features.partnership.service.VentureService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/partnerships")
@Tag(name = "Partnership", description = "Endpoints for managing ventures, commitments, and allocations.")
@SecurityRequirement(name = "bearerAuth")
class PartnershipController(
    private val ventureService: VentureService,
    private val agreementService: AgreementService,
    private val userService: UserService
) {

    // --- Venture Endpoints ---

    @PostMapping("/ventures")
    @PreAuthorize("hasAuthority('admin:access')")
    @Operation(summary = "Create a new venture")
    fun createVenture(@Valid @RequestBody request: VentureCreationRequest): ResponseEntity<ApiResponse<Any>> { // Simplified response
        val venture = ventureService.createVenture(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(venture))
    }

    @PostMapping("/ventures/{ventureId}/equity-pools")
    @PreAuthorize("hasAuthority('admin:access')")
    @Operation(summary = "Add an equity pool to a venture")
    fun addEquityPool(
        @PathVariable ventureId: Long,
        @Valid @RequestBody request: EquityPoolCreationRequest
    ): ResponseEntity<ApiResponse<Any>> {
        val pool = ventureService.addEquityPool(ventureId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(pool))
    }

    // --- Agreement Endpoints ---

    @PostMapping("/commitments")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new commitment")
    fun createCommitment(
        @Valid @RequestBody request: CommitmentCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<CommitmentResponseDTO>> {
        val creator = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val commitment = agreementService.createCommitment(request, creator)

        // Simplified mapping (In real app use mapper)
        val response = CommitmentResponseDTO(
            id = commitment.id,
            member = creator.toSummaryDTO(),
            title = commitment.title,
            description = commitment.description,
            status = commitment.status,
            creationDate = commitment.creationDate,
            allocations = emptyList() // New commitment has no allocations yet
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @PostMapping("/allocations")
    @PreAuthorize("hasAuthority('admin:access')") // Only admins can allocate equity
    @Operation(summary = "Create an allocation for a commitment")
    fun createAllocation(
        @Valid @RequestBody request: AllocationCreationRequest
    ): ResponseEntity<ApiResponse<AllocationResponseDTO>> {
        val allocation = agreementService.createAllocation(request)

        val response = AllocationResponseDTO(
            id = allocation.id,
            resourceType = allocation.resourceType,
            allocationType = allocation.allocationType,
            value = allocation.value,
            grantDate = allocation.grantDate,
            vestingDate = allocation.vestingDate,
            description = allocation.description
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }
}