package ir.hamqadam.core.service.security.jwt

import io.jsonwebtoken.*
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import io.jsonwebtoken.security.SecurityException // Use this specific exception
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.stereotype.Component
import java.security.Key
import java.util.*
import jakarta.annotation.PostConstruct
import org.springframework.security.core.userdetails.UserDetails

@Component
class JwtTokenProvider(
    @Value("\${jwt.secret}") private val jwtSecret: String,
    @Value("\${jwt.expiration.ms}") private val jwtExpirationInMs: Long
) {
    private var signingKey: Key? = null

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(JwtTokenProvider::class.java)
        private const val AUTHORITIES_KEY = "auth" // Key for storing authorities in the token
    }

    @PostConstruct
    fun init() {
        // Decode the secret key at startup
        val keyBytes = Decoders.BASE64.decode(jwtSecret)
        // ** Security Check: Ensure the key is strong enough (at least 256 bits) **
        if (keyBytes.size < 32) {
            logger.error("FATAL: JWT secret key is not strong enough! It must be at least 256 bits (32 bytes) long.")
            // In a real application, you might want to prevent startup
            // throw IllegalStateException("JWT secret key is not strong enough!")
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes)
    }

    fun generateToken(authentication: Authentication): String {
        val userPrincipal = authentication.principal as UserDetails
        val now = Date()
        val expiryDate = Date(now.time + jwtExpirationInMs)

        // ** Collect authorities (roles/permissions) and add them to the token **
        val authorities = userPrincipal.authorities
            .map(GrantedAuthority::getAuthority)
            .joinToString(separator = ",")

        return Jwts.builder()
            .setSubject(userPrincipal.username)
            .claim(AUTHORITIES_KEY, authorities) // ** Add authorities as a claim **
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(signingKey, SignatureAlgorithm.HS512)
            .compact()
    }

    fun getUsernameFromJWT(token: String): String {
        val claims = Jwts.parser()
            .setSigningKey(signingKey)
            .build()
            .parseClaimsJws(token)
            .body
        return claims.subject
    }

    // This new function will be used by the JWT filter to get all claims
    fun getAllClaimsFromToken(token: String?): Claims {
        return Jwts.parser()
            .setSigningKey(signingKey)
            .build()
            .parseClaimsJws(token)
            .body
    }

    fun validateToken(authToken: String?): Boolean {
        try {
            Jwts.parser().setSigningKey(signingKey).build().parseClaimsJws(authToken)
            return true
        } catch (ex: SecurityException) {
            logger.error("Invalid JWT signature")
        } catch (ex: MalformedJwtException) {
            logger.error("Invalid JWT token")
        } catch (ex: ExpiredJwtException) {
            logger.error("Expired JWT token")
        } catch (ex: UnsupportedJwtException) {
            logger.error("Unsupported JWT token")
        } catch (ex: IllegalArgumentException) {
            logger.error("JWT claims string is empty.")
        }
        return false
    }
}