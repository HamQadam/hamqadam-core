package ir.hamqadam.core.controller.auth

import io.swagger.v3.oas.annotations.Operation
import ir.hamqadam.core.dto.auth.AuthResponse
import ir.hamqadam.core.dto.auth.LoginRequest
import ir.hamqadam.core.dto.auth.TelegramLoginStartRequest
import ir.hamqadam.core.dto.auth.TelegramLoginStartResponse
import ir.hamqadam.core.dto.auth.TelegramRegisterCompleteRequest
import ir.hamqadam.core.dto.auth.TelegramRegisterStartRequest
import ir.hamqadam.core.dto.auth.TelegramRegisterStartResponse
import ir.hamqadam.core.dto.auth.UserRegistrationRequest
import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.service.notification.NotificationService
import ir.hamqadam.core.service.auth.UserDetailsService
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import ir.hamqadam.core.service.rbac.RbacService
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.view.RedirectView

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService,
    private val userDetailsService: UserDetailsService, // Injected for getting authorities
    private val tokenProvider: JwtTokenProvider,
    private val rbacService: RbacService,
    private val notificationService: NotificationService,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
    @Value("\${hamqadam.url.frontend.login}") private val frontendLoginPath: String,
    @Value("\${hamqadam.url.frontend.register}") private val frontendRegisterPath: String
) {
    // EXISTING ENDPOINTS (UNCHANGED)
    @PostMapping("/register")
    fun registerUser(@Valid @RequestBody registrationRequest: UserRegistrationRequest): ResponseEntity<String> {
        val user = userService.registerNewUser(registrationRequest)
        // [1] Call notification service after successful registration
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, "NEW_TOKEN_PLACEHOLDER") }
        return ResponseEntity.ok("User registered successfully!")
    }

    @PostMapping("/login")
    fun authenticateUser(@Valid @RequestBody loginRequest: LoginRequest): ResponseEntity<AuthResponse> {
        val authentication =
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(
                    loginRequest.email.lowercase(),
                    loginRequest.password
                )
            )
        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)
        val user: User? = userService.findByEmail(loginRequest.email.lowercase())
        if (user == null) {
            throw UnauthorizedException("User not found")
        }

        // [2] Call notification service after successful login
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, jwt) }

        val roles = rbacService.getUserRoles(user)
        return ResponseEntity.ok(AuthResponse(jwt, roles, UserResponseDTO(user)))
    }

    // NEW ENDPOINTS FOR TELEGRAM INTEGRATION

    @PostMapping("/telegram/login/start")
    fun startTelegramLogin(@Valid @RequestBody telegramLoginStartRequest: TelegramLoginStartRequest): ResponseEntity<TelegramLoginStartResponse> {
        val tempToken = userService.createTelegramTempToken(telegramLoginStartRequest.chatId)
        val loginUrl = "$frontendBaseUrl$frontendLoginPath?token=$tempToken"
        return ResponseEntity.ok(TelegramLoginStartResponse(loginUrl))
    }

    @GetMapping("/telegram/login/verify")
    fun verifyTelegramLogin(@RequestParam tempToken: String): ResponseEntity<AuthResponse> {
        val user = userService.findUserByTelegramTempToken(tempToken)
        val userDetails = userDetailsService.loadUserByUsername(user.email!!.lowercase()) // Get authorities from user
        val authentication = UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities)
        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)

        // [3] Call notification service after a successful Telegram web login
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, jwt) }

        val roles = rbacService.getUserRoles(user)
        return ResponseEntity.ok(AuthResponse(jwt, roles, UserResponseDTO(user)))
    }

    @PostMapping("/telegram/register/start")
    fun startTelegramRegister(@Valid @RequestBody telegramRegisterStartRequest: TelegramRegisterStartRequest): ResponseEntity<TelegramRegisterStartResponse> {
        val tempToken = userService.createTelegramTempToken(telegramRegisterStartRequest.chatId)
        val registerUrl = "$frontendBaseUrl$frontendRegisterPath?token=$tempToken"
        return ResponseEntity.ok(TelegramRegisterStartResponse(registerUrl))
    }

    @PostMapping("/telegram/register/complete")
    fun completeTelegramRegister(@Valid @RequestBody telegramRegisterCompleteRequest: TelegramRegisterCompleteRequest): ResponseEntity<AuthResponse> {
        val user = userService.registerNewUserFromTelegram(telegramRegisterCompleteRequest)
        val userDetails = userDetailsService.loadUserByUsername(user.email!!.lowercase())
        val authentication = UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities)
        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)

        // [4] Call notification service after a successful Telegram web registration
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, jwt) }

        val roles = rbacService.getUserRoles(user)

        return ResponseEntity.ok(AuthResponse(jwt, roles, UserResponseDTO(user)))
    }

    @GetMapping("/verify-email")
    fun verifyEmail(@RequestParam("token") token: String): RedirectView {
        userService.verifyUser(token)
        // Redirect to a frontend page that shows a "verification successful" message
        val redirectUrl = "$frontendBaseUrl$frontendLoginPath?verified=true"
        return RedirectView(redirectUrl)
    }

    @PostMapping("/password/forgot")
    @Operation(summary = "Initiate password reset")
    fun forgotPassword(@RequestBody request: Map<String, String>): ResponseEntity<ApiResponse<String>> {
        val email = request["email"] ?: throw BadRequestException("Email is required.")
        userService.forgotPassword(email)
        return ResponseEntity.ok(ApiResponse.success("If the email exists, a reset link has been sent."))
    }

    @PostMapping("/password/reset")
    @Operation(summary = "Reset password using a token")
    fun resetPassword(@RequestBody request: Map<String, String>): ResponseEntity<ApiResponse<String>> {
        val token = request["token"] ?: throw BadRequestException("Token is required.")
        val password = request["password"] ?: throw BadRequestException("Password is required.")
        userService.resetPassword(token, password)
        return ResponseEntity.ok(ApiResponse.success("Password has been reset successfully."))
    }
}