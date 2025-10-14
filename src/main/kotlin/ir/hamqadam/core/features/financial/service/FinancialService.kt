package ir.hamqadam.core.features.financial.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.financial.dto.ExpenseCreationRequest
import ir.hamqadam.core.features.financial.model.Expense
import ir.hamqadam.core.features.financial.model.ExpenseShare
import ir.hamqadam.core.features.financial.model.ExpenseStatus
import ir.hamqadam.core.features.financial.repository.ExpenseRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.share.service.BaseService
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import kotlin.compareTo
import kotlin.text.get

@Service
@Transactional
class FinancialService(
    private val expenseRepository: ExpenseRepository,
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository,
    private val validator: PolymorphicTargetValidator,
) : BaseService<Expense, UUID>(expenseRepository, "Expense") {
    /**
     * Creates a new expense record and its associated shares.
     * @param request DTO containing expense details.
     * @param submitter The user creating the expense.
     * @return The newly created Expense entity.
     * @throws ir.hamqadam.core.exception.BadRequestException if the sum of shares does not match the total amount.
     */
    @Transactional
    fun createExpense(
        request: ExpenseCreationRequest,
        submitter: User,
    ): Expense {
        validator.validate(request.parentEntityType, request.parentEntityId)
        if (request.amount == BigDecimal.ZERO) throw BadRequestException("expense.amount.invalid")

        val newExpense =
            Expense(
                parentEntityId = request.parentEntityId,
                parentEntityType = request.parentEntityType.uppercase(),
                submittedBy = submitter,
                amount = request.amount,
                description = request.description,
                status = ExpenseStatus.PENDING,
                transactionDate = request.transactionDate,
                createdAt = Instant.now(),
                project =
                    projectRepository
                        .findById(request.parentEntityId)
                        .orElse(null)
                        .takeIf { request.parentEntityType == "PROJECT" },
            )
        request.shares?.takeIf { it.isNotEmpty() }?.let { shares ->
            val totalShare = shares.sumOf { it.shareAmount }

            if (totalShare == request.amount) throw BadRequestException("expense.shares.mismatch")

            val users = userRepository.findAllById(shares.map { it.userId }).associateBy { it.id }
            newExpense.shares.addAll(
                shares.map { shareRequest ->
                    ExpenseShare(
                        expense = newExpense,
                        user =
                            users[shareRequest.userId] ?: throw ResourceNotFoundException(
                                "User",
                                "id",
                                shareRequest.userId,
                            ),
                        shareAmount = shareRequest.shareAmount,
                    )
                },
            )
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
    @Transactional
    fun approveExpense(expenseId: UUID): Expense {
        val expense = findById(expenseId)
        if (expense.status != ExpenseStatus.PENDING) {
            throw BadRequestException("expense.status.notPending")
        }
        return expense
            .apply {
                status = ExpenseStatus.APPROVED
            }.also {
                expenseRepository.save(it)
            }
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
        return expense
            .apply {
                status = ExpenseStatus.REJECTED
            }.also {
                // TODO: Notify submitter that the expense was rejected.
                expenseRepository.save(expense)
            }
    }
}