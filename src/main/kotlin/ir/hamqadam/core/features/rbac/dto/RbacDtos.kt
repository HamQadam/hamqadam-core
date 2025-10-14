package ir.hamqadam.core.features.rbac.dto

import ir.hamqadam.core.share.model.AssignmentScope
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.util.*

data class PermissionResponseDTO(
    val name: String,
)

data class RoleResponseDTO(
    val id: UUID,
    val name: String,
    val description: String,
    val permissions: Set<PermissionResponseDTO>,
)

data class RoleAssignmentRequestDTO(
    @field:NotNull val userId: UUID,
    @field:NotBlank val roleName: String, // e.g., "PROJECT_ADMIN"
    @field:NotNull val scope: AssignmentScope, // e.g., AssignmentScope.PROJECT
    val scopeId: UUID?, // The ID of the project/team. Null for SYSTEM scope.
)

data class RoleAssignmentResponseDTO(
    val assignmentId: UUID,
    val userId: UUID,
    val roleName: String,
    val scope: AssignmentScope,
    val scopeId: UUID?,
)
