package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.auth.AuthResponse
import ir.hamqadam.core.controller.dto.auth.LoginRequest
import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.context.MessageSource
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.*
import ir.hamqadam.core.mapper.toResponseDTO // Import the new global mapper
import ir.hamqadam.core.controller.dto.user.UserResponseDTO


@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService,
    private val jwtTokenProvider: JwtTokenProvider,
    private val tokenProvider: JwtTokenProvider, // **FIXED: Removed duplicate injection**
    private val messageSource: MessageSource,
) {

    @PostMapping("/register")
    fun registerUser(@Valid @RequestBody registrationRequest: UserRegistrationRequest): ResponseEntity<String> {
        userService.registerNewUser(registrationRequest)
        return ResponseEntity.ok("User registered successfully!")
    }

    @PostMapping("/login")
    fun authenticateUser(@Valid @RequestBody loginRequest: LoginRequest): ResponseEntity<AuthResponse> {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(loginRequest.email, loginRequest.password)
        )
        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)

        // **FIXED: Fetch user details and include them in the response**
        val user = userService.findByEmail(loginRequest.email).get()
        return ResponseEntity.ok(AuthResponse(jwt, user.toResponseDTO()))
    }

    // Mapper extension function for converting User to DTO
    private fun User.toResponseDTO(): UserResponseDTO {
        return UserResponseDTO(
            id = this.id.toString(),
            fullName = this.fullName,
            email = this.email,
            bio = this.bio,
            skills = this.skills,
            accountStatus = this.accountStatus,
            createdAt = this.createdAt
        )
    }
}