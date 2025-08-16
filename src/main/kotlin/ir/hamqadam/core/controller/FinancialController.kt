package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.financial.ExpenseCreationRequest
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.service.FinancialService
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/api/v1/financials")
class FinancialController(
    private val financialService: FinancialService,
    private val userService: UserService,
) {
    @PostMapping("/expenses")
    @PreAuthorize("hasAuthority('expense:create')")
    fun createExpense(
        @Valid @RequestBody request: ExpenseCreationRequest,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<*> {
        val submitter = userService.findByEmail(userDetails.username)
        if (submitter == null) {
            throw UnauthorizedException("Username not found!")
        }
        val createdExpense = financialService.createExpense(request, submitter)
        return ResponseEntity(createdExpense, HttpStatus.CREATED) // Return DTO in real app
    }

    @PatchMapping("/expenses/{expenseId}/approve")
    @PreAuthorize("@financialSecurityService.canApproveExpense(#expenseId, principal.username)")
    fun approveExpense(
        @PathVariable expenseId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<*> {
        val approver = userService.findByEmail(userDetails.username)
        if (approver == null) {
            throw UnauthorizedException("Username not found!")
        }
        val approvedExpense = financialService.approveExpense(expenseId, approver)
        return ResponseEntity.ok(approvedExpense) // Return DTO
    }

    // ... Endpoint for rejecting expense
}
