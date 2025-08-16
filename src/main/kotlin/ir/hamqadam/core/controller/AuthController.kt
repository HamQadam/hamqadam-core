package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.auth.AuthResponse
import ir.hamqadam.core.controller.dto.auth.LoginRequest
import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
import ir.hamqadam.core.controller.dto.user.UserResponseDTO
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import ir.hamqadam.core.service.UserService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService,
    private val tokenProvider: JwtTokenProvider, // **FIXED: Removed duplicate injection**
) {
    @PostMapping("/register")
    fun registerUser(
        @Valid @RequestBody registrationRequest: UserRegistrationRequest,
    ): ResponseEntity<String> {
        userService.registerNewUser(registrationRequest)
        return ResponseEntity.ok("User registered successfully!")
    }

    @PostMapping("/login")
    fun authenticateUser(
        @Valid @RequestBody loginRequest: LoginRequest,
    ): ResponseEntity<AuthResponse> {
        val authentication =
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(loginRequest.email, loginRequest.password),
            )
        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)

        val user: User? = userService.findByEmail(loginRequest.email) // TODO(handle null case)
        if (user == null) {
            throw UnauthorizedException("Username")
        }
        return ResponseEntity.ok(AuthResponse(jwt, UserResponseDTO(user)))
    }
}
