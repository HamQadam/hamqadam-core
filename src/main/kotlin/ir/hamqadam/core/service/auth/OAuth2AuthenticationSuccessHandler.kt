package ir.hamqadam.core.service.auth

import ir.hamqadam.core.security.jwt.JwtTokenProvider
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder

@Component
class OAuth2AuthenticationSuccessHandler(
    private val jwtTokenProvider: JwtTokenProvider,
    private val userDetailsService: UserDetailsService,
    @Value("\${hamqadam.url.frontend.base}") private val frontendBaseUrl: String
) : SimpleUrlAuthenticationSuccessHandler() {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        // Now, authentication.principal will be the UserDetails object loaded by your UserDetailsService
        val userDetails = authentication.principal as UserDetails

        // The JwtTokenProvider expects an Authentication object, so we can pass the one we have
        val token = jwtTokenProvider.generateToken(authentication)

        val targetUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl)
            .path("/login") // Redirect to the login page which can handle the token
            .queryParam("oauth_token", token) // Use a distinct query param
            .build().toUriString()

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, targetUrl)
    }
}