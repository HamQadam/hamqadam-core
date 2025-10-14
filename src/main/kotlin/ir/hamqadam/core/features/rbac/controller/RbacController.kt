package ir.hamqadam.core.features.rbac.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.rbac.dto.PermissionResponseDTO
import ir.hamqadam.core.features.rbac.dto.RoleAssignmentRequestDTO
import ir.hamqadam.core.features.rbac.dto.RoleAssignmentResponseDTO
import ir.hamqadam.core.features.rbac.dto.RoleResponseDTO
import ir.hamqadam.core.features.rbac.service.RbacService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/rbac")
@Tag(name = "RBAC", description = "Endpoints for managing Roles and Permissions.")
@SecurityRequirement(name = "bearerAuth")
class RbacController(
    private val rbacService: RbacService,
) {
    @Operation(
        summary = "Get all available roles",
        description = "Lists all roles and their associated permissions defined in the system.",
    )
    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('admin:access')")
    fun getAllRoles(): ResponseEntity<ApiResponse<List<RoleResponseDTO>>> {
        val roles =
            rbacService.getAllRoles().map { role ->
                RoleResponseDTO(
                    id = role.getId(),
                    name = role.name,
                    description = role.description,
                    permissions =
                        role.permissions
                            .map { p ->
                                PermissionResponseDTO(p.name)
                            }.toSet(),
                )
            }
        return ResponseEntity.ok(ApiResponse.success(roles))
    }

    @Operation(
        summary = "Assign a role to a user",
        description = "Assigns a role to a user within a specific scope (SYSTEM, PROJECT, or TEAM). Requires 'admin:access' permission.",
    )
    @PostMapping("/assignments")
    @PreAuthorize("hasAuthority('admin:access')")
    fun assignRole(
        @Valid @RequestBody request: RoleAssignmentRequestDTO,
    ): ResponseEntity<ApiResponse<RoleAssignmentResponseDTO>> {
        val assignment = rbacService.assignRoleToUser(request)
        val response =
            RoleAssignmentResponseDTO(
                assignmentId = assignment.id,
                userId = assignment.user.id,
                roleName = assignment.role.name,
                scope = assignment.scope,
                scopeId = assignment.scopeId,
            )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @Operation(
        summary = "Revoke a role assignment",
        description = "Removes a specific role assignment from a user. Requires 'admin:access' permission.",
    )
    @DeleteMapping("/assignments/{assignmentId}")
    @PreAuthorize("hasAuthority('admin:access')")
    fun revokeRole(
        @PathVariable assignmentId: UUID,
    ): ResponseEntity<Void> {
        rbacService.revokeRoleAssignment(assignmentId)
        return ResponseEntity.noContent().build()
    }
}