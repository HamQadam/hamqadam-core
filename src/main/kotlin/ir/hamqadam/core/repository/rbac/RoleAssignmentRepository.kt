package ir.hamqadam.core.repository.rbac

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.model.shared.AssignmentScope
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface RoleAssignmentRepository : JpaRepository<RoleAssignment, UUID> {

    fun findByUser(user: User): List<RoleAssignment>

    // Method needed for FinancialSecurityService
    fun existsByUserAndScopeAndScopeIdAndRoleNameIn(
        user: User,
        scope: AssignmentScope, // Keep as String to match polymorphic value
        scopeId: UUID,
        roleNames: List<String>
    ): Boolean

    // Method needed for ProjectSecurityService and TeamSecurityService
    fun existsByUserAndScopeAndScopeIdAndRoleName(
        user: User,
        scope: AssignmentScope, // Keep as String to match polymorphic value
        scopeId: UUID,
        roleName: String
    ): Boolean
}