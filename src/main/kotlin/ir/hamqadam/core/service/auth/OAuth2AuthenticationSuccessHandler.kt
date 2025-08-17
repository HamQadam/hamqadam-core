package ir.hamqadam.core.service.auth

import ir.hamqadam.core.repository.UserRepository
import ir.hamqadam.core.security.jwt.JwtTokenProvider
import ir.hamqadam.core.service.UserDetailsService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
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
        val oAuth2User = authentication.principal as OAuth2User
        val email = oAuth2User.attributes["email"] as String

        // Load user details to get authorities
        val userDetails = userDetailsService.loadUserByUsername(email)

        // Create a new Authentication object for token generation
        val authForToken = org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.authorities
        )

        val token = jwtTokenProvider.generateToken(authForToken)
        val targetUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl)
            .queryParam("token", token)
            .build().toUriString()

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, targetUrl)
    }
}