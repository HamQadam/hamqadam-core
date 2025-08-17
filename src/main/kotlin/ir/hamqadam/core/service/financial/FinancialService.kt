package ir.hamqadam.core.service.financial

import ir.hamqadam.core.dto.financial.ExpenseCreationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.financial.Expense
import ir.hamqadam.core.model.financial.ExpenseShare
import ir.hamqadam.core.model.financial.ExpenseStatus
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.financial.ExpenseRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.*

@Service
@Transactional
class FinancialService(
    private val expenseRepository: ExpenseRepository,
    private val userRepository: UserRepository,
    private val validator: PolymorphicTargetValidator,
) : BaseService<Expense, UUID>(expenseRepository, "Expense") {

    /**
     * Creates a new expense record and its associated shares.
     * @param request DTO containing expense details.
     * @param submitter The user creating the expense.
     * @return The newly created Expense entity.
     * @throws BadRequestException if the sum of shares does not match the total amount.
     */
    fun createExpense(request: ExpenseCreationRequest, submitter: User): Expense {
        validator.validate(request.parentEntityType, request.parentEntityId)

        val newExpense = Expense(
            parentEntityId = request.parentEntityId,
            parentEntityType = request.parentEntityType.uppercase(),
            submittedBy = submitter,
            amount = request.amount,
            description = request.description,
            status = ExpenseStatus.PENDING,
            transactionDate = request.transactionDate,
            project = null // This can be enhanced to link to project if needed
        )

        if (!request.shares.isNullOrEmpty()) {
            val totalShare = request.shares.sumOf { it.shareAmount }
            if (totalShare.compareTo(request.amount) != 0) {
                throw BadRequestException("expense.shares.mismatch")
            }
            val userIds = request.shares.map { it.userId }
            val users = userRepository.findAllById(userIds).associateBy { it.id }

            val expenseShares = request.shares.map { shareRequest ->
                val user = users[shareRequest.userId]
                    ?: throw ResourceNotFoundException("User", "id", shareRequest.userId)
                ExpenseShare(
                    expense = newExpense,
                    user = user,
                    shareAmount = shareRequest.shareAmount
                )
            }
            newExpense.shares.addAll(expenseShares)
        }

        // TODO: Notify project/team admins about the new expense for approval.
        return expenseRepository.save(newExpense)
    }

    /**
     * Approves a pending expense.
     * @param expenseId The ID of the expense to approve.
     * @return The updated Expense entity.
     * @throws BadRequestException if the expense is not in PENDING status.
     */
    fun approveExpense(expenseId: UUID): Expense {
        val expense = findById(expenseId)
        if (expense.status != ExpenseStatus.PENDING) {
            throw BadRequestException("expense.status.notPending")
        }
        expense.status = ExpenseStatus.APPROVED
        // TODO: Notify submitter that the expense was approved.
        return expenseRepository.save(expense)
    }

    /**
     * Rejects a pending expense.
     * @param expenseId The ID of the expense to reject.
     * @return The updated Expense entity.
     * @throws BadRequestException if the expense is not in PENDING status.
     */
    fun rejectExpense(expenseId: UUID): Expense {
        val expense = findById(expenseId)
        if (expense.status != ExpenseStatus.PENDING) {
            throw BadRequestException("expense.status.notPending")
        }
        expense.status = ExpenseStatus.REJECTED
        // TODO: Notify submitter that the expense was rejected.
        return expenseRepository.save(expense)
    }
}