package ir.hamqadam.core.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus
import javax.security.sasl.AuthenticationException

// @ResponseStatus(HttpStatus.NOT_FOUND)
// class ResourceNotFoundException(val resourceName: String, val fieldName: String, val fieldValue: Any) :
//    RuntimeException("$resourceName not found with $fieldName: '$fieldValue'")

@ResponseStatus(HttpStatus.BAD_REQUEST)
class BadRequestException(
    message: String,
    val errors: Map<String, String>? = null,
) : RuntimeException(message)

@ResponseStatus(HttpStatus.BAD_REQUEST)
class FileStorageException(
    message: String,
    val exception: Exception? = null,
) : RuntimeException(message)

@ResponseStatus(HttpStatus.UNAUTHORIZED)
class UnauthorizedException(
    message: String,
) : RuntimeException(message)

@ResponseStatus(HttpStatus.FORBIDDEN)
class ForbiddenException(
    message: String,
) : RuntimeException(message)

/**
 * A custom exception thrown when a specific resource (e.g., a User, Project, or Team)
 * cannot be found in the database.
 *
 * Annotating with @ResponseStatus(HttpStatus.NOT_FOUND) provides a default response,
 * but this will be handled more gracefully by the RestExceptionHandler.
 *
 * @param resourceName The name of the entity, e.g., "Project".
 * @param fieldName The name of the field used for searching, e.g., "id".
 * @param fieldValue The value of the field that was not found.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
class ResourceNotFoundException(
    val resourceName: String,
    val fieldName: String,
    val fieldValue: Any,
) : RuntimeException("$resourceName not found with $fieldName : '$fieldValue'")

@ResponseStatus(HttpStatus.CONFLICT)
class ConflictException(
    val resourceName: String,
    val fieldName: String,
    val fieldValue: Any,
) : RuntimeException("$resourceName exists with $fieldName : '$fieldValue'")

/**
 * Used for kafka runtime errors
 */
class KafkaProcessException : RuntimeException()

/**
 * Custom exception for OAuth2 processing errors.
 */
class OAuth2AuthenticationProcessingException(
    msg: String,
    cause: Throwable?,
) : AuthenticationException(msg, cause) {
    constructor(msg: String) : this(msg, null)
}
