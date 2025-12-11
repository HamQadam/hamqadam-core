package ir.hamqadam.core.features.financial.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.financial.dto.BudgetCreationRequest
import ir.hamqadam.core.features.financial.dto.BudgetResponseDTO
import ir.hamqadam.core.features.financial.model.Budget
import ir.hamqadam.core.features.financial.model.ExpenseStatus
import ir.hamqadam.core.features.financial.repository.ExpenseRepository
import ir.hamqadam.core.features.gamification.repository.BudgetRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional
class BudgetService(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository
) {

    fun createBudget(request: BudgetCreationRequest): Budget {
        // Validate scope uniqueness? (e.g. only one active budget per project?)
        // For now allowing multiple.

        return budgetRepository.save(
            Budget(
                name = request.name,
                amount = request.amount,
                scope = request.scope,
                scopeId = request.scopeId,
                startDate = request.startDate,
                endDate = request.endDate
            )
        )
    }

    @Transactional(readOnly = true)
    fun getBudgetStatus(budgetId: UUID): BudgetResponseDTO {
        val budget = budgetRepository.findById(budgetId)
            .orElseThrow { ResourceNotFoundException("Budget", "id", budgetId) }

        // Calculate total approved expenses for this scope within the budget period
        // Note: This query logic is simplified. In a real app, you might query by Expense.budget_id if you link them directly.
        // Or query by Scope + Date Range. Let's use Scope + Date Range for flexibility.

        val expenses = expenseRepository.findAll().filter {
            it.parentEntityType == budget.scope.name &&
                    it.parentEntityId == budget.scopeId &&
                    it.status == ExpenseStatus.APPROVED &&
                    it.transactionDate.isAfter(budget.startDate) &&
                    it.transactionDate.isBefore(budget.endDate)
        }

        val spent = expenses.sumOf { it.amount }
        val remaining = budget.amount.subtract(spent)

        return BudgetResponseDTO(
            id = budget.id,
            name = budget.name,
            totalAmount = budget.amount,
            spentAmount = spent,
            remainingAmount = remaining,
            scope = budget.scope,
            scopeId = budget.scopeId,
            startDate = budget.startDate,
            endDate = budget.endDate
        )
    }
}