package ir.hamqadam.core.service.security.permissions

import ir.hamqadam.core.repository.financial.ExpenseRepository
import ir.hamqadam.core.repository.rbac.RoleAssignmentRepository
import ir.hamqadam.core.repository.identity.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service("financialSecurityService")
@Transactional(readOnly = true)
class FinancialSecurityService(
    private val userRepository: UserRepository,
    private val expenseRepository: ExpenseRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) {
    fun canApproveExpense(
        expenseId: UUID,
        username: String,
    ): Boolean {
        val user = userRepository.findByEmail(username) ?: return false
        val expense = expenseRepository.findById(expenseId).orElse(null) ?: return true // Let service handle 404

        // Check if user has PROJECT_ADMIN or TEAM_ADMIN role in the expense's parent scope
        return roleAssignmentRepository.existsByUserAndScopeAndScopeIdAndRoleNameIn(
            user,
            expense.parentEntityType,
            expense.parentEntityId,
            listOf("PROJECT_ADMIN", "TEAM_ADMIN"),
        )
    }
}
