package ir.hamqadam.core.features.financial.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.financial.dto.ExpenseCreationRequest
import ir.hamqadam.core.features.financial.dto.ExpenseResponseDTO
import ir.hamqadam.core.features.financial.dto.ExpenseShareResponseDTO
import ir.hamqadam.core.features.financial.model.Expense
import ir.hamqadam.core.features.financial.service.FinancialService
import ir.hamqadam.core.mapper.toSummaryDTO
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/financials")
@Tag(name = "Financials", description = "Endpoints for managing expenses and budgets.")
@SecurityRequirement(name = "bearerAuth")
class FinancialController(
    private val financialService: FinancialService,
    private val userService: UserService,
) {
    @PostMapping("/expenses")
    @PreAuthorize("hasAuthority('expense:create')")
    @Operation(summary = "Create a new expense record")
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
    @Operation(summary = "Approve a pending expense")
    fun approveExpense(@PathVariable expenseId: UUID): ResponseEntity<ApiResponse<ExpenseResponseDTO>> {
        val approvedExpense = financialService.approveExpense(expenseId)
        return ResponseEntity.ok(ApiResponse.success(approvedExpense.toDto()))
    }

    @PatchMapping("/expenses/{expenseId}/reject")
    @PreAuthorize("@financialSecurityService.canApproveExpense(#expenseId, principal.username)") // Same permission check for approve/reject
    @Operation(summary = "Reject a pending expense")
    fun rejectExpense(@PathVariable expenseId: UUID): ResponseEntity<ApiResponse<ExpenseResponseDTO>> {
        val rejectedExpense = financialService.rejectExpense(expenseId)
        return ResponseEntity.ok(ApiResponse.success(rejectedExpense.toDto()))
    }

    // --- Helper DTO Mapper ---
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
            createdAt = this.createdAt
        )
    }
}