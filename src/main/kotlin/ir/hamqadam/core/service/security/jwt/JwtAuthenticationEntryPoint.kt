package ir.hamqadam.core.service.security.jwt

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import java.io.IOException

/**
 * Component that handles failed authentication attempts (401 Unauthorized).
 * It's triggered when an anonymous user tries to access a protected resource.
 *
 * This entry point rejects every unauthenticated request with a 401 error and a clear JSON message,
 * instead of redirecting to a login page, which is suitable for REST APIs.
 */
@Component
class JwtAuthenticationEntryPoint : AuthenticationEntryPoint {

    private val objectMapper = ObjectMapper()

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint::class.java)
    }

    @Throws(IOException::class)
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        // Log the authentication error for debugging purposes.
        logger.error("Responding with unauthorized error. Message - {}", authException.message)

        // Set response headers
        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.contentType = MediaType.APPLICATION_JSON_VALUE

        // Create a clear error response body
        val body = mapOf(
            "status" to HttpServletResponse.SC_UNAUTHORIZED,
            "error" to "Unauthorized",
            "message" to "Authentication is required to access this resource.",
            "path" to request.servletPath
        )

        // Write the JSON response to the output stream
        response.writer.write(objectMapper.writeValueAsString(body))
    }
}