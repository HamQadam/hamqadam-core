package ir.hamqadam.core.exception

import ir.hamqadam.core.features.common.dto.ApiError
import ir.hamqadam.core.features.common.dto.ApiResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import java.util.*

/**
 * The single, centralized global exception handler for the entire application.
 * It provides consistent, structured JSON error responses for all types of exceptions.
 */
@ControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource,
) {
    val logger: Logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * Handles authentication failures, such as bad credentials.
     * This is the FIX for the 500 error on login failure.
     * Returns HTTP 401 (Unauthorized).
     */
    @ExceptionHandler(value = [AuthenticationException::class, BadCredentialsException::class])
    fun handleAuthenticationException(
        ex: Exception, // Catching the parent is enough
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Authentication failed: {}", ex.message)
        val message = getMessage("auth.user.notFound", request.locale) // Use a generic message for security
        val apiError =
            ApiError(
                status = HttpStatus.UNAUTHORIZED.value(),
                message = message,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.UNAUTHORIZED)
    }

    /**
     * Handles cases where a requested resource is not found.
     * Returns HTTP 404 (Not Found).
     */
    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(
        ex: ResourceNotFoundException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Resource not found: {}", ex.message)
        val message = getMessage("error.resourceNotFound.default", request.locale, ex.resourceName, ex.fieldValue)
        val apiError =
            ApiError(
                status = HttpStatus.NOT_FOUND.value(),
                message = message,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.NOT_FOUND)
    }

    /**
     * Handles cases where a requested resource is already exists.
     * Returns HTTP 409 (Conflict).
     */
    @ExceptionHandler(ConflictException::class)
    fun handleConflictException(
        ex: ConflictException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Resource is already exists: {}", ex.message)
        val message = getMessage("error.resourceAlreadyExists.default", request.locale, ex.resourceName, ex.fieldValue)
        val apiError =
            ApiError(
                status = HttpStatus.CONFLICT.value(),
                message = message,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.CONFLICT)
    }

    /**
     * Handles general bad requests.
     * Returns HTTP 400 (Bad Request).
     */
    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequestException(
        ex: BadRequestException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Bad request: {}", ex.message)
        val apiError =
            ApiError(
                status = HttpStatus.BAD_REQUEST.value(),
                message = getMessage(ex.message ?: "error.validation.default", request.locale),
                validationErrors = ex.errors,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.BAD_REQUEST)
    }

    /**
     * Handles validation errors from @Valid annotation on DTOs.
     * Returns HTTP 400 (Bad Request).
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Method argument validation failed: {}", ex.bindingResult.toString())
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Invalid value") }
        val apiError =
            ApiError(
                status = HttpStatus.BAD_REQUEST.value(),
                message = getMessage("error.validation.default", request.locale),
                validationErrors = errors,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.BAD_REQUEST)
    }

    /**
     * Handles authorization failures where a user is authenticated but not permitted.
     * Returns HTTP 403 (Forbidden).
     */
    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorizedException(
        ex: UnauthorizedException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Authorization failed (Forbidden): {}", ex.message)
        val apiError =
            ApiError(
                status = HttpStatus.FORBIDDEN.value(),
                message = getMessage(ex.message ?: "error.accessDenied.default", request.locale),
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.FORBIDDEN)
    }

    /**
     * [NEW] Handles AccessDeniedException thrown by Spring Security's @PreAuthorize.
     * This ensures that a proper 403 Forbidden response is sent instead of a 500 Internal Server Error.
     * Returns HTTP 403 (Forbidden).
     */
    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDeniedException(
        ex: AccessDeniedException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Access Denied: User does not have the required authorities. Message: {}", ex.message)
        val message = getMessage("error.accessDenied.default", request.locale)
        val apiError =
            ApiError(
                status = HttpStatus.FORBIDDEN.value(),
                message = message,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.FORBIDDEN)
    }

    /**
     * [NEW] Handles AuthorizationException thrown by Spring Security's @PreAuthorize.
     * This ensures that a proper 403 Forbidden response is sent instead of a 500 Internal Server Error.
     * Returns HTTP 403 (Forbidden).
     */
    @ExceptionHandler(AuthorizationDeniedException::class)
    fun handleAuthorizationDeniedException(
        ex: AuthorizationDeniedException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Authorization Denied: User does not have the required authorities. Message: {}", ex.message)
        val message = getMessage("error.accessDenied.default", request.locale)
        val apiError =
            ApiError(
                status = HttpStatus.FORBIDDEN.value(),
                message = message,
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.FORBIDDEN)
    }

    /**
     * A catch-all handler for any other unhandled exceptions.
     * Returns HTTP 500 (Internal Server Error).
     */
    @ExceptionHandler(Exception::class)
    fun handleGlobalException(
        ex: Exception,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.error("An unexpected internal server error occurred: ", ex)
        val apiError =
            ApiError(
                status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                message = getMessage("error.unexpected.default", request.locale),
            )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun getMessage(
        code: String,
        locale: Locale,
        vararg args: Any,
    ): String = messageSource.getMessage(code, args, "An unexpected error occurred.", locale).orEmpty()
}
