package ir.hamqadam.core.exception

import ir.hamqadam.core.controller.dto.common.ApiError
import ir.hamqadam.core.controller.dto.common.ApiResponse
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
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Resource not found: {}", ex.message)
        val message = getMessage("error.resourceNotFound.default", request.locale, ex.resourceName, ex.fieldValue)
        val apiError = ApiError(
            status = HttpStatus.NOT_FOUND.value(),
            message = message
        )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequestException(
        ex: BadRequestException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Bad request: {}", ex.message)
        val apiError = ApiError(
            status = HttpStatus.BAD_REQUEST.value(),
            message = ex.message ?: getMessage("error.validation.default", request.locale),
            validationErrors = ex.errors
        )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Method argument validation failed: {}", ex.bindingResult.toString())
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Invalid value") }
        val apiError = ApiError(
            status = HttpStatus.BAD_REQUEST.value(),
            message = getMessage("error.validation.default", request.locale),
            validationErrors = errors
        )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorizedException(
        ex: UnauthorizedException,
        request: WebRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        logger.warn("Unauthorized access attempt: {}", ex.message)
        val apiError = ApiError(
            status = HttpStatus.FORBIDDEN.value(),
            message = ex.message ?: getMessage("error.accessDenied.default", request.locale)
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
        logger.error("An unexpected error occurred: ", ex)
        val apiError = ApiError(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            message = getMessage("error.unexpected.default", request.locale)
        )
        return ResponseEntity(ApiResponse.failure(apiError), HttpStatus.INTERNAL_SERVER_ERROR)
    }


    /**
     * Retrieves a localized message from the message source.
     * FIXED: Ensures a non-null string is always returned.
     */
    private fun getMessage(code: String, locale: Locale, vararg args: Any): String {
        return messageSource.getMessage(code, args, "An unexpected error occurred.", locale).orEmpty()
    }
}