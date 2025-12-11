package ir.hamqadam.core.features.financial.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.financial.dto.*
import ir.hamqadam.core.features.financial.model.Expense
import ir.hamqadam.core.features.financial.service.BudgetService
import ir.hamqadam.core.features.financial.service.FinancialService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/financials")
@Tag(name = "Financials", description = "Endpoints for managing expenses and budgets.")
@SecurityRequirement(name = "bearerAuth")
class FinancialController(
    private val financialService: FinancialService,
    private val budgetService: BudgetService, // Injected
    private val userService: UserService,
) {

    // ... (Existing Expense endpoints remain unchanged) ...

    @PostMapping("/expenses")
    @PreAuthorize("hasAuthority('expense:create')")
    fun createExpense(
        @Valid @RequestBody request: ExpenseCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<ExpenseResponseDTO>> {
        val submitter = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val createdExpense = financialService.createExpense(request, submitter)
        return ResponseEntity(ApiResponse.success(createdExpense.toDto()), HttpStatus.CREATED)
    }

    @PatchMapping("/expenses/{expenseId}/approve")
    @PreAuthorize("@financialSecurityService.canApproveExpense(#expenseId, principal.username)")
    fun approveExpense(@PathVariable expenseId: UUID): ResponseEntity<ApiResponse<ExpenseResponseDTO>> {
        val approvedExpense = financialService.approveExpense(expenseId)
        return ResponseEntity.ok(ApiResponse.success(approvedExpense.toDto()))
    }

    @PatchMapping("/expenses/{expenseId}/reject")
    @PreAuthorize("@financialSecurityService.canApproveExpense(#expenseId, principal.username)")
    fun rejectExpense(@PathVariable expenseId: UUID): ResponseEntity<ApiResponse<ExpenseResponseDTO>> {
        val rejectedExpense = financialService.rejectExpense(expenseId)
        return ResponseEntity.ok(ApiResponse.success(rejectedExpense.toDto()))
    }

    // --- Budget Endpoints (NEW) ---

    @PostMapping("/budgets")
    @PreAuthorize("hasAuthority('admin:access')") // Or project:manage_budget
    @Operation(summary = "Create a new budget")
    fun createBudget(@Valid @RequestBody request: BudgetCreationRequest): ResponseEntity<ApiResponse<BudgetResponseDTO>> {
        val budget = budgetService.createBudget(request)
        // Simplified mapping, in real app use the full calculation logic or a mapper
        val response = BudgetResponseDTO(
            id = budget.id,
            name = budget.name,
            totalAmount = budget.amount,
            spentAmount = java.math.BigDecimal.ZERO,
            remainingAmount = budget.amount,
            scope = budget.scope,
            scopeId = budget.scopeId,
            startDate = budget.startDate,
            endDate = budget.endDate
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @GetMapping("/budgets/{budgetId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get budget details and status")
    fun getBudget(@PathVariable budgetId: UUID): ResponseEntity<ApiResponse<BudgetResponseDTO>> {
        val status = budgetService.getBudgetStatus(budgetId)
        return ResponseEntity.ok(ApiResponse.success(status))
    }

    private fun Expense.toDto(): ExpenseResponseDTO {
        return ExpenseResponseDTO(
            id = this.id,
            parentEntityId = this.parentEntityId,
            parentEntityType = this.parentEntityType,
            amount = this.amount,
            description = this.description,
            status = this.status.name,
            transactionDate = this.transactionDate,
            submittedBy = this.submittedBy.toSummaryDTO(),
            shares = this.shares.map {
                ExpenseShareResponseDTO(
                    user = it.user.toSummaryDTO(),
                    shareAmount = it.shareAmount,
                    isPaid = it.isPaid
                )
            },
            category = this.category,
            createdAt = this.createdAt
        )
    }
}