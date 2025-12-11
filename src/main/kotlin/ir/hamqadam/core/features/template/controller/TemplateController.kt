package ir.hamqadam.core.features.template.controller

import io.swagger.v3.oas.annotations.Operation
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.template.model.Template
import ir.hamqadam.core.features.template.model.TemplateType
import ir.hamqadam.core.features.template.service.TemplateService
import ir.hamqadam.core.share.model.I18nString
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/templates")
class TemplateController(
    private val templateService: TemplateService,
    private val userService: UserService
) {

    @GetMapping
    fun getTemplates(@RequestParam type: TemplateType): ResponseEntity<ApiResponse<List<Template>>> {
        return ResponseEntity.ok(ApiResponse.success(templateService.getTemplates(type)))
    }

    @PostMapping("/{templateId}/instantiate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a project/journey from a template")
    fun instantiate(
        @PathVariable templateId: UUID,
        @RequestBody request: Map<String, String>, // { "name": "My New Project" }
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<String>> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("User not found")

        val name = request["name"]?.let { I18nString(it, it, it) }
        val newId = templateService.instantiateProject(templateId, user, name)

        return ResponseEntity.ok(ApiResponse.success(newId.toString()))
    }
}