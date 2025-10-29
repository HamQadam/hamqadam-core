package ir.hamqadam.core.features.auth.service

import ir.hamqadam.core.features.auth.dto.TelegramRegisterCompleteRequest
import ir.hamqadam.core.features.auth.dto.UserRegistrationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.dto.AuthResponse
import ir.hamqadam.core.features.auth.dto.LoginRequest
import ir.hamqadam.core.features.auth.model.TelegramTempToken
import ir.hamqadam.core.features.auth.model.VerificationToken
import ir.hamqadam.core.features.auth.repository.TelegramTempTokenRepository
import ir.hamqadam.core.features.auth.repository.VerificationTokenRepository
import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.model.AccountStatus
import ir.hamqadam.core.features.identity.model.AuthProvider
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.journey.service.JourneyService
import ir.hamqadam.core.features.notification.service.EmailService
import ir.hamqadam.core.features.notification.service.NotificationService
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.features.rbac.service.RbacService
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import java.time.Instant
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val roleAssignmentRepository: RoleAssignmentRepository,
    private val roleRepository: RoleRepository,
    private val telegramTempTokenRepository: TelegramTempTokenRepository,
    private val verificationTokenRepository: VerificationTokenRepository,
    private val emailService: EmailService, // Inject new EmailService
    private val journeyService: JourneyService, // ✨ [NEW] Inject JourneyService

    private val authenticationManager: AuthenticationManager,
    private val tokenProvider: JwtTokenProvider,
    private val rbacService: RbacService,
    private val notificationService: NotificationService,
) {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)




    /**
     * Registers a new user with default role assignment.
     * Throws an exception if the email is already in use.
     *
     * @param registrationRequest The DTO containing user registration details.
     * @return The newly created User entity.
     */
    fun registerNewUser(registrationRequest: UserRegistrationRequest): User {
        if (userRepository.existsByEmail(registrationRequest.email)) {
            throw BadRequestException("auth.email.inUse")
        }

        val newUser =
            User(
                email = registrationRequest.email.lowercase(),
                passwordHash = passwordEncoder.encode(registrationRequest.password),
                fullName = registrationRequest.fullName,
                accountStatus = AccountStatus.ACTIVE,
//                , // Status is pending now
                telegramId = null,
                bio = null,
                skills = null,
                phoneNumber = registrationRequest.phoneNumber,
                authProvider = AuthProvider.LOCAL,
                linkedProviders = mutableSetOf(AuthProvider.LOCAL),
            )

        val savedUser = userRepository.save(newUser)
        assignDefaultUserRole(savedUser)

        // --- ✨ [NEW] Journey Integration Logic ---

        // 1. Check for and claim a reserved journey
        registrationRequest.journeyReservationToken?.let { token ->
            if (token.isNotBlank()) {
                try {
                    logger.info("Attempting to claim journey for user {} with token {}", savedUser.email, token)
                    journeyService.claimReservedJourney(token, savedUser)
                    logger.info("Successfully claimed journey for user {}", savedUser.email)
                } catch (e: Exception) {
                    // Log the error but DO NOT fail the registration.
                    // The user is more important than the journey claim at this point.
                    logger.warn(
                        "Failed to claim journey for user {}. Token: {}. Reason: {}",
                        savedUser.email,
                        token,
                        e.message,
                    )
                }
            }
        }

//        // 2. Check for and process any pending invites for the user's email
//        try {
//            logger.info("Processing pending invites for new user {}", savedUser.email)
//            journeyService.processPendingInvitesForUser(savedUser)
//        } catch (e: Exception) {
//            // Also, do not fail the registration if invite processing fails.
//            logger.error("An error occurred while processing pending invites for user {}: {}",
//                savedUser.email, e.message)
//        }

        // --- End of Journey Integration Logic ---

        // ✨ [NEW] 3. Join a journey using a generic invite code provided at sign-up
        registrationRequest.inviteCode?.let { code ->
            if (code.isNotBlank()) {
                try {
                    logger.info("Attempting to join journey for user {} with invite code {}", savedUser.email, code)
                    // We use the existing joinJourneyWithInvite method
                    journeyService.joinJourneyWithInvite(code, savedUser)
                    logger.info("Successfully joined journey for user {} with code {}", savedUser.email, code)
                } catch (e: Exception) {
                    // Log the error but don't fail the registration
                    logger.warn(
                        "Failed to join journey for user {} with code {}. Reason: {}",
                        savedUser.email,
                        code,
                        e.message,
                    )
                }
            }
        }

        // Send verification email
        val token = createVerificationToken(savedUser)
        emailService.sendVerificationEmail(savedUser.email!!, token)

        logger.info("Registered new user with email: {} and sent verification email.", savedUser.email)
        return savedUser
    }




    fun authenticateUser(loginRequest: LoginRequest): ResponseEntity<AuthResponse> {
        val authentication =
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(
                    loginRequest.email.lowercase(),
                    loginRequest.password
                )
            )

        SecurityContextHolder.getContext().authentication = authentication
        val jwt = tokenProvider.generateToken(authentication)
        val user: User = findByEmail(loginRequest.email.lowercase())
            ?: throw UnauthorizedException("User not found")

        // [2] Call notification service after successful login
        user.telegramId?.let { notificationService.sendLoginNotificationToBot(it, jwt) }


        val roles = rbacService.getUserRoles(user)
        return ResponseEntity.ok(AuthResponse(jwt, roles, UserResponseDTO(user)))
    }



    /**
     * Creates a temporary, one-time-use token for Telegram login/registration.
     *
     * @param chatId The unique Telegram chat ID.
     * @return The generated temporary token string.
     */
    fun createTelegramTempToken(chatId: String): String {
        val tempToken =
            TelegramTempToken(
                chatId = chatId,
                token = passwordEncoder.encode(chatId + LocalDateTime.now()),
            )
        telegramTempTokenRepository.save(tempToken)
        return tempToken.token
    }

    /**
     * Finds and validates a user based on a one-time Telegram token.
     *
     * @param tempToken The temporary token received from the Telegram bot link.
     * @return The User entity associated with the token.
     * @throws UnauthorizedException If the token is invalid, expired, or no user is found.
     */
    @Transactional(readOnly = true)
    fun findUserByTelegramTempToken(tempToken: String): User {
        val tokenRecord =
            telegramTempTokenRepository
                .findByToken(tempToken)
                .orElseThrow { UnauthorizedException("Invalid or expired token.") }

        if (tokenRecord.expiresAt.isBefore(LocalDateTime.now())) {
            telegramTempTokenRepository.delete(tokenRecord)
            throw UnauthorizedException("Token has expired.")
        }

        val user =
            userRepository
                .findByTelegramId(tokenRecord.chatId)
                .orElseThrow { UnauthorizedException("No user found for this token.") }

        // Token is used, delete it to prevent reuse
        telegramTempTokenRepository.delete(tokenRecord)
        return user
    }

    /**
     * Handles registration for a user coming from Telegram.
     * If an account with the email already exists, it links the Telegram ID.
     * Otherwise, it creates a new user account.
     *
     * @param request The DTO containing registration details and the temporary token.
     * @return The User entity (newly created or updated).
     */
    fun registerNewUserFromTelegram(request: TelegramRegisterCompleteRequest): User {
        val tokenRecord =
            telegramTempTokenRepository
                .findByToken(request.tempToken)
                .orElseThrow { UnauthorizedException("Invalid or expired token.") }

        if (tokenRecord.expiresAt.isBefore(LocalDateTime.now())) {
            telegramTempTokenRepository.delete(tokenRecord)
            throw UnauthorizedException("Token has expired.")
        }

        // Check if an account with this Telegram ID already exists
        if (userRepository.existsByTelegramId(tokenRecord.chatId)) {
            throw BadRequestException("An account is already linked to this Telegram ID.")
        }

        // Check if a user with this email already exists
        val existingUser = userRepository.findByEmail(request.email.lowercase())

        val savedUser: User

        if (existingUser != null) {
            // Case 1: Existing user without a Telegram ID
            existingUser.telegramId = tokenRecord.chatId
            savedUser = userRepository.save(existingUser)
            logger.info("Linked Telegram ID to existing user: ${savedUser.email}")
        } else {
            // Case 2: New user. Create a new account and link Telegram ID.
            val newUser =
                User(
                    email = request.email.lowercase(),
                    passwordHash = passwordEncoder.encode(request.password),
                    telegramId = tokenRecord.chatId,
                    fullName = I18nString(en = request.username, fa = request.username, ar = request.username),
                    bio = null,
                    skills = null,
                    accountStatus = AccountStatus.ACTIVE,
                    createdAt = Instant.now(),
                    updatedAt = Instant.now(),
                    authProvider = AuthProvider.LOCAL,
                )
            savedUser = userRepository.save(newUser)
            assignDefaultUserRole(savedUser)
            logger.info("Registered new user from Telegram with email: ${savedUser.email}")
        }

        // Token is used, delete it to prevent reuse
        telegramTempTokenRepository.delete(tokenRecord)
        return savedUser
    }

    /**
     * Initiates the password reset process for a user.
     * Generates a unique token and sends it via email.
     *
     * @param email The user's email address.
     */
    fun forgotPassword(email: String) {
        val user =
            userRepository.findByEmail(email.lowercase()) ?: return // Silently fail for non-existing users for security
        val token = createVerificationToken(user, isPasswordReset = true)
        emailService.sendPasswordResetEmail(user.email!!, token)
    }

    /**
     * Resets a user's password using a valid token.
     *
     * @param token The password reset token.
     * @param newPassword The new password to set.
     * @throws BadRequestException if the token is invalid or expired.
     */
    fun resetPassword(
        token: String,
        newPassword: String,
    ) {
        val verificationToken =
            verificationTokenRepository
                .findByToken(token)
                .orElseThrow { BadRequestException("auth.errors.invalidResetToken") }

        if (verificationToken.expiryDate.isBefore(Instant.now())) {
            verificationTokenRepository.delete(verificationToken)
            throw BadRequestException("auth.errors.invalidResetToken") // Token expired
        }

        val user = verificationToken.user
        user.passwordHash = passwordEncoder.encode(newPassword)
        userRepository.save(user)

        // Invalidate the token after use
        verificationTokenRepository.delete(verificationToken)
    }

    @Transactional
    fun connectTelegramAccount(
        currentUser: User,
        tempToken: String,
    ) {
        val tokenEntity =
            telegramTempTokenRepository
                .findByToken(tempToken)
                .orElseThrow { BadRequestException("error.telegram.connect.invalidToken") }

        if (tokenEntity.expiresAt.isBefore(LocalDateTime.now())) {
            telegramTempTokenRepository.delete(tokenEntity)
            throw BadRequestException("error.telegram.connect.expiredToken")
        }

        // Check if another user already has this telegramId
        val existingUserWithTelegramId = userRepository.findByTelegramId(tokenEntity.chatId)
        if (existingUserWithTelegramId.isPresent && existingUserWithTelegramId.get().id != currentUser.id) {
            throw BadRequestException("error.telegram.connect.alreadyLinked")
        }

        currentUser.telegramId = tokenEntity.chatId
        userRepository.save(currentUser)
        telegramTempTokenRepository.delete(tokenEntity) // Clean up the token after use

        // Optional: Log or send a success event
        logger.info("Successfully connected Telegram chatId ${tokenEntity.chatId} to user ${currentUser.email}")
    }

    @Transactional(readOnly = true)
    fun findByEmail(email: String): User? = userRepository.findByEmail(email.lowercase())

    @Transactional(readOnly = true)
    fun findById(id: UUID): User? = userRepository.findById(id).getOrNull()

    /**
     * Verifies a user's email address using a valid token.
     *
     * @param token The email verification token.
     * @return The verified User entity.
     * @throws BadRequestException if the token is invalid or expired.
     */
    fun verifyUser(token: String): User {
        val verificationToken =
            verificationTokenRepository
                .findByToken(token)
                .orElseThrow { BadRequestException("Invalid verification token.") }

        if (verificationToken.expiryDate.isBefore(Instant.now())) {
            throw BadRequestException("Verification token has expired.")
        }

        val user = verificationToken.user
        user.accountStatus = AccountStatus.ACTIVE
        userRepository.save(user)

        // Delete the token so it cannot be used again
        verificationTokenRepository.delete(verificationToken)

        logger.info("User with email {} has been successfully verified.", user.email)
        return user
    }

    private fun createVerificationToken(
        user: User,
        isPasswordReset: Boolean = false,
    ): String {
        val token = UUID.randomUUID().toString()
        val expiryDurationHours = if (isPasswordReset) 1 else 24 // Shorter expiry for password reset
        val verificationToken =
            VerificationToken(
                token = token,
                user = user,
                expiryDate = Instant.now().plus(expiryDurationHours.toLong(), ChronoUnit.HOURS),
            )
        verificationTokenRepository.save(verificationToken)
        return token
    }

    public fun assignDefaultUserRole(user: User) {
        roleRepository.findByName("USER").ifPresent { userRole ->
            val assignment =
                RoleAssignment(
                    user = user,
                    role = userRole,
                    scope = AssignmentScope.SYSTEM,
                    scopeId = null,
                )
            roleAssignmentRepository.save(assignment)
        }
    }
}
