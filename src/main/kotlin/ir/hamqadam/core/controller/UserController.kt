// File: src/main/kotlin/ir/hamqadam/core/controller/UserController.kt
package ir.hamqadam.core.controller
import ir.hamqadam.core.controller.dto.user.UserProfileUpdateRequestDTO
import ir.hamqadam.core.controller.dto.user.UserResponseDTO
import ir.hamqadam.core.mapper.toResponseDTO
import ir.hamqadam.core.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/users")
class UserController(private val userService: UserService) {
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    fun getCurrentUser(@AuthenticationPrincipal userDetails: org.springframework.security.core.userdetails.UserDetails): ResponseEntity<UserResponseDTO> {
        val user = userService.findByEmail(userDetails.username).get()
        return ResponseEntity.ok(user.toResponseDTO())
    }
    // ... other endpoints like GET /{userId}, PUT /me, etc.
}