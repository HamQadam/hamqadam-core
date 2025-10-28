package ir.hamqadam.core.features.infrastructure.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.features.infrastructure.dto.DomainRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraCreationRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraLifecycleResponseDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraLogResponseDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraResponseDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraUpdateRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.RepositoryRequestDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.infrastructure.service.InfrastructureService
import ir.hamqadam.core.features.journey.service.JourneyService
import ir.hamqadam.core.mapper.toResponseDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/v1/infrastructures")
@Tag(name = "Infrastructure", description = "Endpoints for managing infrastructures.")
@SecurityRequirement(name = "bearerAuth")
class InfrastructureController(
    private val infraService: InfrastructureService,
    private val userService: UserService, // To get the acting user
    private val journeyService: JourneyService,
) {
    @PostMapping
    @Operation(summary = "Create a new infrastructure")
    @PreAuthorize("isAuthenticated()")
    fun createInfrastructure(
        @Valid @RequestBody request: InfraCreationRequestDTO,
        principal: Principal,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val owner = userService.findByEmail(principal.name) ?: throw BadRequestException("auth.user.notFound")
        val newInfra = infraService.createInfrastructure(request, owner)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(newInfra.toResponseDTO()))
    }

    @GetMapping("/{infraId}")
    @Operation(summary = "Get infrastructure details")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun getInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val infra = infraService.findById(infraId)
        return ResponseEntity.ok(ApiResponse.success(infra.toResponseDTO()))
    }

    @PutMapping("/{infraId}")
    @Operation(summary = "Update an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun updateInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: InfraUpdateRequestDTO,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val updatedInfra = infraService.updateInfrastructure(infraId, request)
        return ResponseEntity.ok(ApiResponse.success(updatedInfra.toResponseDTO()))
    }

    @DeleteMapping("/{infraId}")
    @Operation(summary = "Delete an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun deleteInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<Void>> {
        infraService.deleteInfrastructure(infraId)
        return ResponseEntity.noContent().build()
    }

    // --- Lifecycle Endpoints ---

    @PostMapping("/{infraId}/start")
    @Operation(summary = "Start an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun startInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<InfraLifecycleResponseDTO>> {
        val infra = infraService.start(infraId)
        val response = InfraLifecycleResponseDTO(infra.id, infra.status, "Infrastructure started successfully.")
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/{infraId}/stop")
    @Operation(summary = "Stop an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun stopInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<InfraLifecycleResponseDTO>> {
        val infra = infraService.stop(infraId)
        val response = InfraLifecycleResponseDTO(infra.id, infra.status, "Infrastructure stopped successfully.")
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/{infraId}/restart")
    @Operation(summary = "Restart an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun restartInfrastructure(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<InfraLifecycleResponseDTO>> {
        val infra = infraService.restart(infraId)
        val response = InfraLifecycleResponseDTO(infra.id, infra.status, "Infrastructure is restarting.")
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/{infraId}/logs")
    @Operation(summary = "Get logs for an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun getLogs(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<InfraLogResponseDTO>> {
        val logs = infraService.getLogs(infraId)
        return ResponseEntity.ok(ApiResponse.success(InfraLogResponseDTO(infraId, logs)))
    }

    // --- Sub-resource Management ---

    /**
     * [جدید] یک Endpoint عمومی برای بررسی یکتا بودن نام دامنه در کل سیستم.
     * این Endpoint نیازی به لاگین ندارد.
     */
    //     @PreAuthorize("permitAll()") // اگر می‌خواهید این اندپوینت کاملاً عمومی باشد
    @GetMapping("/domains/check/{domainName}")
    @Operation(summary = "Check if a domain name is already taken in the system.")
    fun checkDomainExistence(
        @PathVariable domainName: String,
    ): ResponseEntity<ApiResponse<Boolean>> {
        val existence = infraService.checkDomainNameExists(domainName)
        val handleExistence = journeyService.checkHandleExists(domainName)
        return ResponseEntity.ok(ApiResponse.success(existence || handleExistence))
    }

    @PostMapping("/{infraId}/domains")
    @Operation(summary = "Add a domain to an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun addDomain(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: DomainRequestDTO,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val updatedInfra = infraService.addDomain(infraId, request)
        return ResponseEntity.ok(ApiResponse.success(updatedInfra.toResponseDTO()))
    }

    @DeleteMapping("/{infraId}/domains/{domainId}")
    @Operation(summary = "Remove a domain from an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun removeDomain(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable domainId: UUID,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val updatedInfra = infraService.removeDomain(infraId, domainId)
        return ResponseEntity.ok(ApiResponse.success(updatedInfra.toResponseDTO()))
    }

    @PostMapping("/{infraId}/repositories")
    @Operation(summary = "Add a repository to an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun addRepository(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: RepositoryRequestDTO,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val updatedInfra = infraService.addRepository(infraId, request)
        return ResponseEntity.ok(ApiResponse.success(updatedInfra.toResponseDTO()))
    }

    @DeleteMapping("/{infraId}/repositories/{repoId}")
    @Operation(summary = "Remove a repository from an infrastructure")
    @PreAuthorize("@infraSecurityService.isOwner(#infraId, #userDetails.username)")
    fun removeRepository(
        @PathVariable infraId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable repoId: UUID,
    ): ResponseEntity<ApiResponse<InfraResponseDTO>> {
        val updatedInfra = infraService.removeRepository(infraId, repoId)
        return ResponseEntity.ok(ApiResponse.success(updatedInfra.toResponseDTO()))
    }
}