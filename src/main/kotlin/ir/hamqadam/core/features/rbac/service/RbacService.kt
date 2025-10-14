package ir.hamqadam.core.features.rbac.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.dto.PermissionResponseDTO
import ir.hamqadam.core.features.rbac.dto.RoleAssignmentRequestDTO
import ir.hamqadam.core.features.rbac.dto.RoleResponseDTO
import ir.hamqadam.core.features.rbac.model.Role
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * Service for managing Role-Based Access Control (RBAC).
 * Handles logic for roles, permissions, and their assignments to users.
 */
@Service
@Transactional
class RbacService(
    private val roleRepository: RoleRepository,
    private val userRepository: UserRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) {
    /**
     * Retrieves all roles available in the system.
     * @return A list of all Role entities.
     */
    @Transactional(readOnly = true)
    fun getAllRoles(): List<Role> = roleRepository.findAll()

    /**
     * Assigns a role to a user within a specific scope.
     *
     * @param request The DTO containing assignment details.
     * @return The created RoleAssignment entity.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if the user or role does not exist.
     * @throws ir.hamqadam.core.exception.BadRequestException if the assignment is invalid (e.g., SYSTEM scope with a scopeId).
     */
    fun assignRoleToUser(request: RoleAssignmentRequestDTO): RoleAssignment {
        val user =
            userRepository
                .findById(request.userId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.userId) }

        val role =
            roleRepository
                .findByName(request.roleName)
                .orElseThrow { ResourceNotFoundException("Role", "name", request.roleName) }

        // Basic validation for scope
        if (request.scope == AssignmentScope.SYSTEM && request.scopeId != null) {
            throw BadRequestException("rbac.assignment.system.noScopeId")
        }
        if (request.scope != AssignmentScope.SYSTEM && request.scopeId == null) {
            throw BadRequestException("rbac.assignment.scoped.requiresScopeId")
        }
        // In a real-world scenario, you would also validate if the scopeId (e.g., project ID) actually exists.

        val assignment =
            RoleAssignment(
                user = user,
                role = role,
                scope = request.scope,
                scopeId = request.scopeId,
            )

        return roleAssignmentRepository.save(assignment)
    }

    fun getUserRoles(user: User): List<RoleResponseDTO> =
        roleAssignmentRepository.findByUser(user).map { assignment ->
            RoleResponseDTO(
                id = assignment.role.getId(),
                name = assignment.role.name,
                description = assignment.role.description,
                permissions =
                    assignment.role.permissions
                        .map { p ->
                            PermissionResponseDTO(p.name)
                        }.toSet(),
            )
        }

    /**
     * Revokes a specific role assignment from a user.
     *
     * @param assignmentId The ID of the role assignment to revoke.
     * @throws ResourceNotFoundException if the assignment does not exist.
     */
    fun revokeRoleAssignment(assignmentId: UUID) {
        if (!roleAssignmentRepository.existsById(assignmentId)) {
            throw ResourceNotFoundException("RoleAssignment", "id", assignmentId)
        }
        roleAssignmentRepository.deleteById(assignmentId)
    }
}