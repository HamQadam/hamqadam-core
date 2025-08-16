package ir.hamqadam.core.exception

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import java.util.*

@ControllerAdvice
class GlobalExceptionHandler(
    private val messageSource: MessageSource,
) {
    val logger: Logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(
        ex: ResourceNotFoundException,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        logger.warn("Resource not found: ${ex.message}")
        val message = getMessage("error.resourceNotFound", request.locale, ex.resourceName, ex.fieldValue)
        val errorDetails =
            ErrorDetails(
                status = HttpStatus.NOT_FOUND.value(),
                error = getMessage("error.notFound", request.locale),
                message = message,
                path = request.getDescription(false).substringAfter("uri="),
            )
        return ResponseEntity(errorDetails, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequestException(
        ex: BadRequestException,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        logger.warn("Bad request: ${ex.message}")
        val errorDetails =
            ErrorDetails(
                status = HttpStatus.BAD_REQUEST.value(),
                error = getMessage("error.badRequest", request.locale),
                message = ex.message ?: getMessage("error.badRequest.default", request.locale),
                path = request.getDescription(false).substringAfter("uri="),
                validationErrors = ex.errors,
            )
        return ResponseEntity(errorDetails, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        logger.warn("Method argument validation failed: ${ex.message}")
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "") }
        val errorDetails =
            ErrorDetails(
                status = HttpStatus.BAD_REQUEST.value(),
                error = getMessage("error.validationFailed", request.locale),
                message = getMessage("error.validation.default", request.locale),
                path = request.getDescription(false).substringAfter("uri="),
                validationErrors = errors,
            )
        return ResponseEntity(errorDetails, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(Exception::class)
    fun handleGlobalException(
        ex: Exception,
        request: WebRequest,
    ): ResponseEntity<ErrorDetails> {
        logger.error("An unexpected error occurred: ", ex)
        val errorDetails =
            ErrorDetails(
                status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
                error = getMessage("error.internalServerError", request.locale),
                message = getMessage("error.unexpected.default", request.locale),
                path = request.getDescription(false).substringAfter("uri="),
            )
        return ResponseEntity(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun getMessage(
        code: String,
        locale: Locale,
        vararg args: Any,
    ): String? = messageSource.getMessage(code, args, "Error: $code", locale)
}

data class ErrorDetails(
    val timestamp: Date = Date(),
    val status: Int,
    val error: String?,
    val message: String?,
    val path: String,
    val validationErrors: Map<String, String>? = null,
)
