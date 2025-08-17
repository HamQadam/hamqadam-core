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
import ir.hamqadam.core.repository.workflow.ProjectRepository
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class FinancialService(
    private val expenseRepository: ExpenseRepository,
    private val userRepository: UserRepository,
    private val projectRepository: ProjectRepository, // Needed to link expense to a project
    private val validator: PolymorphicTargetValidator,
) {
    fun createExpense(
        request: ExpenseCreationRequest,
        submitter: User,
    ): Expense {
        // Validate that the parent entity (e.g., Project or Team) exists
        validator.validate(request.parentEntityType, request.parentEntityId)

        // Find the project if the expense is related to one
        val associatedProject = if (request.parentEntityType.equals("PROJECT", ignoreCase = true)) {
            projectRepository.findById(request.parentEntityId)
                .orElseThrow { ResourceNotFoundException("Project", "id", request.parentEntityId) }
        } else {
            null
        }

        val newExpense =
            Expense(
                parentEntityId = request.parentEntityId,
                parentEntityType = request.parentEntityType.uppercase(),
                submittedBy = submitter,
                amount = request.amount,
                description = request.description,
                status = ExpenseStatus.PENDING,
                transactionDate = request.transactionDate,
                project = associatedProject, // Link to the project
                createdAt = Instant.now(),
            )

        if (!request.shares.isNullOrEmpty()) {
            val totalShare = request.shares.sumOf { it.shareAmount }
            if (totalShare.compareTo(request.amount) != 0) {
                throw BadRequestException("Sum of shares must equal the total expense amount.")
            }
            val expenseShares = request.shares.map { shareRequest ->
                val user =
                    userRepository
                        .findById(shareRequest.userId)
                        .orElseThrow { ResourceNotFoundException("User", "id", shareRequest.userId) }
                ExpenseShare(
                    expense = newExpense,
                    user = user,
                    shareAmount = shareRequest.shareAmount,
                )
            }
            newExpense.shares.addAll(expenseShares)
        }

        // TODO: In a real application, you would notify project/team admins about the new expense.
        return expenseRepository.save(newExpense)
    }

    fun approveExpense(
        expenseId: UUID,
        approver: User,
    ): Expense {
        val expense =
            expenseRepository
                .findById(expenseId)
                .orElseThrow { ResourceNotFoundException("Expense", "id", expenseId) }

        if (expense.status != ExpenseStatus.PENDING) {
            throw BadRequestException("Only pending expenses can be approved.")
        }

        expense.status = ExpenseStatus.APPROVED
        // TODO: Notify submitter that the expense was approved.
        return expenseRepository.save(expense)
    }

    fun rejectExpense(
        expenseId: UUID,
        rejecter: User,
    ): Expense {
        val expense =
            expenseRepository
                .findById(expenseId)
                .orElseThrow { ResourceNotFoundException("Expense", "id", expenseId) }

        if (expense.status != ExpenseStatus.PENDING) {
            throw BadRequestException("Only pending expenses can be rejected.")
        }

        expense.status = ExpenseStatus.REJECTED
        // TODO: Notify submitter that the expense was rejected.
        return expenseRepository.save(expense)
    }
}