package ir.hamqadam.core.controller.rbac

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.rbac.RoleAssignmentRequestDTO
import ir.hamqadam.core.dto.rbac.RoleAssignmentResponseDTO
import ir.hamqadam.core.dto.rbac.RoleResponseDTO
import ir.hamqadam.core.service.rbac.RbacService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.*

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
                                ir.hamqadam.core.dto.rbac
                                    .PermissionResponseDTO(p.name)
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
