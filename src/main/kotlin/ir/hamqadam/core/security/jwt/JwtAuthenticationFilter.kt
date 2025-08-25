package ir.hamqadam.core.security.jwt

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.util.StringUtils
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val tokenProvider: JwtTokenProvider,
    private val userDetailsService: UserDetailsService // Still needed for loading UserDetails by username
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        // *** START OF THE FIX ***
        // If the request is for OAuth2, skip JWT processing entirely.
        if (request.servletPath.startsWith("/login/oauth2/") || request.servletPath.startsWith("/oauth2/")) {
            filterChain.doFilter(request, response)
            return
        }
        // *** END OF THE FIX ***

        try {
            val jwt = getJwtFromRequest(request)
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                val claims = tokenProvider.getAllClaimsFromToken(jwt)
                val username = claims.subject

                // ** Extract authorities from the token's claims **
                val authClaim = claims["auth"]
                val authorities = if (authClaim is String && authClaim.isNotBlank()) {
                    authClaim.split(",").map { SimpleGrantedAuthority(it.trim()) }
                } else {
                    // Return an empty list if the claim is missing or invalid
                    emptyList()
                }

                // Create authentication object without a database call for authorities
                val authentication = UsernamePasswordAuthenticationToken(
                    username, // We can put the username directly
                    null,
                    authorities
                )
                authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
                SecurityContextHolder.getContext().authentication = authentication
            }
        } catch (ex: Exception) {
            logger.error("Could not set user authentication in security context", ex)
        }
        filterChain.doFilter(request, response)
    }

    private fun getJwtFromRequest(request: HttpServletRequest): String? {
        val bearerToken = request.getHeader("Authorization")
        return if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            bearerToken.substring(7)
        } else {
            null
        }
    }
}