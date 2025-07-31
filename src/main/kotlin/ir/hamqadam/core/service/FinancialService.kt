package ir.hamqadam.core.service
import ir.hamqadam.core.controller.dto.financial.ExpenseCreationRequest
import ir.hamqadam.core.model.financial.Expense
import ir.hamqadam.core.model.financial.ExpenseStatus
import ir.hamqadam.core.model.identity.User
import java.util.UUID

interface FinancialService {
    fun createExpense(request: ExpenseCreationRequest, submitter: User): Expense
    fun approveExpense(expenseId: UUID, approver: User): Expense
    fun rejectExpense(expenseId: UUID, rejecter: User): Expense
}