package ir.hamqadam.core.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import java.time.Instant
import java.util.*

/**
 * A global exception handler to catch and process exceptions across the entire application.
 * It provides consistent, structured JSON error responses.
 */
@ControllerAdvice
class RestExceptionHandler {
    /**
     * Handles the case where a resource is not found.
     */
    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(
        ex: ResourceNotFoundException,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        val errorDetails =
            ErrorDetails(
                timestamp = Instant.now(), // FIXED
                status = HttpStatus.NOT_FOUND.value(),
                error = "Not Found",
                message = ex.message ?: "Resource was not found.",
                path =
                    request
                        .getDescription(false)
                        .substringAfter("uri="),
            )
        return ResponseEntity(errorDetails, HttpStatus.NOT_FOUND)
    }

    /**
     * Handles validation errors from @Valid annotation on DTOs.
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(
        ex: MethodArgumentNotValidException,
        request: WebRequest,
    ): ResponseEntity<ValidationErrorDetails> {
        val errors =
            ex.bindingResult.fieldErrors
                .map { it.defaultMessage ?: "Invalid value" }
                .toList()
        val errorDetails =
            ValidationErrorDetails(
                timestamp = Instant.now(),
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Validation Failed",
                messages = errors,
                path =
                    request
                        .getDescription(false)
                        .substringAfter("uri="),
            )
        return ResponseEntity(errorDetails, HttpStatus.BAD_REQUEST)
    }

    /**
     * A generic handler for all other exceptions.
     * This prevents stack traces from being sent to the client.
     */
    @ExceptionHandler(Exception::class)
    fun handleGlobalException(
        ex: Exception,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        val errorDetails =
            ErrorDetails(
                timestamp = Instant.now(), // FIXED
                status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                error = "Internal Server Error",
                message = "An unexpected error occurred. Please contact support.",
                path =
                    request
                        .getDescription(false)
                        .substringAfter("uri="),
            )
        // Log the full exception for debugging
        // logger.error("An unhandled exception occurred", ex)
        return ResponseEntity(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}

// Data classes for structured error responses
// FIXED: Uncommented the data class
data class ErrorDetails(val timestamp: Instant, val status: Int, val error: String, val message: String, val path: String)

data class ValidationErrorDetails(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val messages: List<String>,
    val path: String,
)