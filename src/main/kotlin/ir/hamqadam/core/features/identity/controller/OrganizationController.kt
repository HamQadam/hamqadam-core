package ir.hamqadam.core.features.identity.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.identity.dto.OrganizationCreationRequest
import ir.hamqadam.core.features.identity.dto.OrganizationResponseDTO
import ir.hamqadam.core.features.identity.service.OrganizationService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/organizations")
@Tag(name = "Organization", description = "Endpoints for managing organizations.")
@SecurityRequirement(name = "bearerAuth")
class OrganizationController(
    private val organizationService: OrganizationService,
    private val userService: UserService
) {

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new organization")
    fun createOrganization(
        @Valid @RequestBody request: OrganizationCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<OrganizationResponseDTO>> {
        val owner = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val org = organizationService.createOrganization(request, owner)

        val response = OrganizationResponseDTO(
            id = org.id,
            handle = org.handle,
            name = org.name,
            description = org.description,
            owner = owner.toSummaryDTO(),
            logoUrl = org.logoUrl,
            createdAt = org.createdAt
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    // TODO: Add Get, Update, Delete endpoints
}