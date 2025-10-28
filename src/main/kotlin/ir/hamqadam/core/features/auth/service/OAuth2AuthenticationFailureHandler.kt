package ir.hamqadam.core.features.auth.service

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder

/**
 * Handles failed OAuth2 authentications.
 * Redirects the user back to the frontend login page with an error parameter.
 */
@Component
class OAuth2AuthenticationFailureHandler(
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String
) : SimpleUrlAuthenticationFailureHandler() {

    override fun onAuthenticationFailure(
        request: HttpServletRequest,
        response: HttpServletResponse,
        exception: AuthenticationException
    ) {
        // Log the actual exception for debugging on the backend
        logger.warn("OAuth2 Authentication failed: ${exception.message}")

        // Redirect the user to the frontend login page with a generic error
        val targetUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl)
            .path("/login")
            .queryParam("error", "oauth_failed")
            .build().toUriString()

        redirectStrategy.sendRedirect(request, response, targetUrl)
    }
}