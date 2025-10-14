package ir.hamqadam.core.security.permissions

import ir.hamqadam.core.features.financial.repository.ExpenseRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.share.model.AssignmentScope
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
            AssignmentScope.valueOf(expense.parentEntityType.uppercase()),
            expense.parentEntityId,
            listOf("PROJECT_ADMIN", "TEAM_ADMIN"),
        )
    }
}
