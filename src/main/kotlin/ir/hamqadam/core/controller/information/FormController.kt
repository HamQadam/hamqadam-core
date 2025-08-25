package ir.hamqadam.core.controller

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.FormSubmissionRequestDTO
import ir.hamqadam.core.dto.FormSubmissionResponseDTO
import ir.hamqadam.core.service.FormService
import ir.hamqadam.core.service.auth.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/v1/forms")
@Tag(name = "Forms", description = "Endpoints for dynamic form submissions.")
class FormController(
    private val formService: FormService,
    private val userService: UserService
) {
    @PostMapping("/submit")
    @Operation(summary = "Submit data for a dynamic form")
    fun submitForm(
        @Valid @RequestBody request: FormSubmissionRequestDTO,
        principal: Principal?
    ): ResponseEntity<ApiResponse<String>> {
        val user = principal?.let { userService.findByEmail(it.name) }
        formService.submitForm(request, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Form submitted successfully."))
    }

    @GetMapping("/{formKey}/submissions")
    @PreAuthorize("hasAuthority('admin:access')")
    @Operation(summary = "Get all submissions for a specific form (Admin only)")
    fun getSubmissions(@PathVariable formKey: String): ResponseEntity<ApiResponse<List<FormSubmissionResponseDTO>>> {
        val submissions = formService.getSubmissions(formKey)
        return ResponseEntity.ok(ApiResponse.success(submissions))
    }
}