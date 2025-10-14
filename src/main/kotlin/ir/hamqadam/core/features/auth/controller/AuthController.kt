package ir.hamqadam.core.features.auth.controller

import io.swagger.v3.oas.annotations.Operation
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.dto.AuthResponse
import ir.hamqadam.core.features.auth.dto.ConnectTelegramRequest
import ir.hamqadam.core.features.auth.dto.LoginRequest
import ir.hamqadam.core.features.auth.dto.TelegramLoginStartRequest
import ir.hamqadam.core.features.auth.dto.TelegramLoginStartResponse
import ir.hamqadam.core.features.auth.dto.UserRegistrationRequest
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.service.NotificationService
import ir.hamqadam.core.features.rbac.service.RbacService
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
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
    private val tokenProvider: JwtTokenProvider,
    private val rbacService: RbacService,
    private val notificationService: NotificationService,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String,
    @Value("\${hamqadam.url.frontend.login}") private val frontendLoginPath: String
) {
    // --- STANDARD AUTH ENDPOINTS (UNCHANGED) ---
    @PostMapping("/register")
    fun registerUser(@Valid @RequestBody registrationRequest: UserRegistrationRequest): ResponseEntity<ApiResponse<String>> {
        userService.registerNewUser(registrationRequest)
        return ResponseEntity.ok(ApiResponse.success("User registered successfully! Please check your email to verify your account."))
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
        val user: User = userService.findByEmail(loginRequest.email.lowercase())
            ?: throw UnauthorizedException("User not found")

        // [2] Call notification service after successful login
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, jwt) }


        val roles = rbacService.getUserRoles(user)
        return ResponseEntity.ok(AuthResponse(jwt, roles, UserResponseDTO(user)))
    }

    // --- NEW, SIMPLIFIED TELEGRAM FLOW ---

    /**
     * Step 1 (Bot-side): The bot calls this endpoint to get a temporary token and a URL.
     * The bot then presents this URL to the user.
     */
    @PostMapping("/telegram/connect/start")
    fun startTelegramConnection(@Valid @RequestBody startRequest: TelegramLoginStartRequest): ResponseEntity<TelegramLoginStartResponse> {
        val tempToken = userService.createTelegramTempToken(startRequest.chatId)
        val connectUrl = "$frontendBaseUrl$frontendLoginPath?connect_token=$tempToken"
        return ResponseEntity.ok(TelegramLoginStartResponse(connectUrl))
    }

    /**
     * Step 2 (Frontend-side): After the user logs in successfully via the standard /login endpoint,
     * the frontend calls this endpoint to link the telegram account.
     * This endpoint requires the user to be authenticated (it uses the JWT from login).
     */
    @PostMapping("/telegram/connect/complete")
    fun completeTelegramConnection(
        @AuthenticationPrincipal principal: UserDetails,
        @Valid @RequestBody connectRequest: ConnectTelegramRequest
    ): ResponseEntity<ApiResponse<String>> {
        val user = userService.findByEmail(principal.username)
            ?: throw UnauthorizedException("Authenticated user not found.")
        userService.connectTelegramAccount(user, connectRequest.tempToken)
        return ResponseEntity.ok(ApiResponse.success("Telegram account connected successfully!"))
    }


    // --- OTHER ENDPOINTS (UNCHANGED) ---
    @GetMapping("/verify-email")
    fun verifyEmail(@RequestParam("token") token: String): RedirectView {
        userService.verifyUser(token)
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