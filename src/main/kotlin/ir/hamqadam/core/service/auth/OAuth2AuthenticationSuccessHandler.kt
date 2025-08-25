package ir.hamqadam.core.service.auth

import ir.hamqadam.core.security.jwt.JwtTokenProvider
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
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
        print("-------------- Success --------------")
        print(authentication.name)
        print(authentication.principal.toString())
        // The principal is an OAuth2User, not UserDetails.
        val oAuth2User = authentication.principal as OAuth2User
        val email = oAuth2User.attributes["email"] as String

        // Now, use the email to load YOUR UserDetails object, which has the correct structure for the token provider.
        val userDetails = userDetailsService.loadUserByUsername(email)

        // Create a new Authentication object based on your UserDetails for the JWT provider.
        val authForToken = UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.authorities
        )

        // Generate the token using the new, correctly structured authentication object.
        val token = jwtTokenProvider.generateToken(authForToken)

        // Redirect to the frontend with the token.
        val targetUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl)
            .path("/login")
            .queryParam("oauth_token", token) // Use a clear param name
            .build().toUriString()

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, targetUrl)
    }
}