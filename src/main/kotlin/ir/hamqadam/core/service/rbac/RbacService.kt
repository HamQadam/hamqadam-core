package ir.hamqadam.core.service.rbac

import ir.hamqadam.core.dto.rbac.RoleAssignmentRequestDTO
import ir.hamqadam.core.dto.rbac.RoleResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.Role
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.repository.rbac.RoleAssignmentRepository
import ir.hamqadam.core.repository.rbac.RoleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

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
     * @throws ResourceNotFoundException if the user or role does not exist.
     * @throws BadRequestException if the assignment is invalid (e.g., SYSTEM scope with a scopeId).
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
        if (request.scope == ir.hamqadam.core.model.shared.AssignmentScope.SYSTEM && request.scopeId != null) {
            throw BadRequestException("rbac.assignment.system.noScopeId")
        }
        if (request.scope != ir.hamqadam.core.model.shared.AssignmentScope.SYSTEM && request.scopeId == null) {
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
                            ir.hamqadam.core.dto.rbac
                                .PermissionResponseDTO(p.name)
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
