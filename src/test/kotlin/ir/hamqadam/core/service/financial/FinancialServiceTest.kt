package ir.hamqadam.core.service.financial

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.financial.dto.ExpenseCreationRequest
import ir.hamqadam.core.features.financial.dto.ExpenseShareRequest
import ir.hamqadam.core.features.financial.model.Expense
import ir.hamqadam.core.features.financial.model.ExpenseStatus
import ir.hamqadam.core.features.financial.repository.ExpenseRepository
import ir.hamqadam.core.features.financial.service.FinancialService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.Instant
import java.util.*

@ExtendWith(MockitoExtension::class)
class FinancialServiceTest {

    @Mock private lateinit var expenseRepository: ExpenseRepository
    @Mock private lateinit var userRepository: UserRepository
    @Mock private lateinit var validator: PolymorphicTargetValidator

    @InjectMocks
    private lateinit var financialService: FinancialService

    @Test
    fun `createExpense should succeed when share amounts match total amount`() {
        // ARRANGE
        val submitter = User(id = UUID.randomUUID(), email = "submitter@example.com", fullName = mock())
        val user1 = User(id = UUID.randomUUID(), email = "user1@example.com", fullName = mock())
        val projectId = UUID.randomUUID()

        val request = ExpenseCreationRequest(
            parentEntityId = projectId,
            parentEntityType = "PROJECT",
            amount = BigDecimal("100.00"),
            description = "Team Lunch",
            transactionDate = Instant.now(),
            shares = listOf(ExpenseShareRequest(user1.id, BigDecimal("100.00")))
        )

        doNothing().whenever(validator).validate(any(), any())
        whenever(userRepository.findAllById(listOf(user1.id))).thenReturn(listOf(user1))
        whenever(expenseRepository.save(any<Expense>())).thenAnswer { it.arguments[0] }

        // ACT
        val result = financialService.createExpense(request, submitter)

        // ASSERT
        assertEquals(BigDecimal("100.00"), result.amount)
        assertEquals(1, result.shares.size)
        assertEquals(user1.id, result.shares.first().user.id)
        verify(expenseRepository, times(1)).save(any())
    }

    @Test
    fun `createExpense should throw BadRequestException when share amounts do not match`() {
        // ARRANGE
        val submitter = User(id = UUID.randomUUID(), email = "submitter@example.com", fullName = mock())
        val request = ExpenseCreationRequest(
            parentEntityId = UUID.randomUUID(),
            parentEntityType = "PROJECT",
            amount = BigDecimal("100.00"),
            description = "Team Lunch",
            transactionDate = Instant.now(),
            shares = listOf(ExpenseShareRequest(UUID.randomUUID(), BigDecimal("50.00"))) // Mismatch
        )

        doNothing().whenever(validator).validate(any(), any())

        // ACT & ASSERT
        val exception = assertThrows<BadRequestException> {
            financialService.createExpense(request, submitter)
        }
        assertEquals("expense.shares.mismatch", exception.message)
    }

    @Test
    fun `approveExpense should change status from PENDING to APPROVED`() {
        // ARRANGE
        val expenseId = UUID.randomUUID()
        val pendingExpense = Expense(
            id = expenseId,
            status = ExpenseStatus.PENDING,
            amount = BigDecimal.ZERO, description = "", parentEntityId = UUID.randomUUID(),
            parentEntityType = "", submittedBy = mock(), transactionDate = Instant.now()
        )
        whenever(expenseRepository.findById(expenseId)).thenReturn(Optional.of(pendingExpense))
        whenever(expenseRepository.save(any())).thenAnswer { it.arguments[0] }

        // ACT
        val result = financialService.approveExpense(expenseId)

        // ASSERT
        assertEquals(ExpenseStatus.APPROVED, result.status)
    }

    @Test
    fun `approveExpense should throw BadRequestException if expense is not PENDING`() {
        // ARRANGE
        val expenseId = UUID.randomUUID()
        val approvedExpense = Expense(
            id = expenseId,
            status = ExpenseStatus.APPROVED, // Already approved
            amount = BigDecimal.ZERO, description = "", parentEntityId = UUID.randomUUID(),
            parentEntityType = "", submittedBy = mock(), transactionDate = Instant.now()
        )
        whenever(expenseRepository.findById(expenseId)).thenReturn(Optional.of(approvedExpense))

        // ACT & ASSERT
        assertThrows<BadRequestException> {
            financialService.approveExpense(expenseId)
        }
    }
}