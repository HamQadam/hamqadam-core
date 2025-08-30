package ir.hamqadam.core.config

import ir.hamqadam.core.security.HttpCookieOAuth2AuthorizationRequestRepository
import ir.hamqadam.core.security.jwt.JwtAuthenticationEntryPoint
import ir.hamqadam.core.security.jwt.JwtAuthenticationFilter
import ir.hamqadam.core.service.auth.CustomOAuth2UserService
import ir.hamqadam.core.service.auth.OAuth2AuthenticationFailureHandler
import ir.hamqadam.core.service.auth.OAuth2AuthenticationSuccessHandler
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.session.web.http.DefaultCookieSerializer
import org.springframework.session.web.http.CookieSerializer

/**
 * Main security configuration class for the application.
 *
 * This class configures:
 * - Web security, including public and protected endpoints.
 * - JWT filter integration.
 * - CORS policy.
 * - Password encoding.
 * - Enables method-level security with @PreAuthorize.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
class SecurityConfig(
    private val jwtAuthenticationEntryPoint: JwtAuthenticationEntryPoint,
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val customOAuth2UserService: CustomOAuth2UserService,
    private val oAuth2AuthenticationSuccessHandler: OAuth2AuthenticationSuccessHandler,
    private val oAuth2AuthenticationFailureHandler: OAuth2AuthenticationFailureHandler, // <-- Inject the new handler
    private val httpCookieOAuth2AuthorizationRequestRepository: HttpCookieOAuth2AuthorizationRequestRepository, // <-- تزریق مخزن جدید
    private val clientRegistrationRepository: ClientRegistrationRepository,
    @Value("\${hamqadam.url.core.domain}") private val coreDomain: String
) {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationManager(authenticationConfiguration: AuthenticationConfiguration): AuthenticationManager {
        return authenticationConfiguration.authenticationManager
    }

    // Add this bean to one of your @Configuration classes
    @Bean
    fun cookieSerializer(): CookieSerializer {
        val serializer = DefaultCookieSerializer()
        serializer.setSameSite("None")
        // You might need to explicitly set other properties too
         serializer.setUseSecureCookie(true) // Recommended
         serializer.setDomainName(coreDomain) // Use if you have subdomains
        return serializer
    }

    /**
     * Defines the CORS configuration for the application.
     * This allows frontend applications from different origins to interact with the API.
     */
    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        // IMPORTANT: In production, restrict this to your frontend's domain.
        configuration.allowedOrigins = listOf("http://localhost:3000", "http://localhost:4200", "https://hamqadam.cityscape.ir", "https://stage.hamqadam.cityscape.ir")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("*")
        configuration.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        val resolver = object : OAuth2AuthorizationRequestResolver {
            private val defaultResolver = DefaultOAuth2AuthorizationRequestResolver(
                clientRegistrationRepository,
                "/oauth2/authorize"
            )

            override fun resolve(request: HttpServletRequest?): OAuth2AuthorizationRequest? {
                val req = defaultResolver.resolve(request) ?: return null
                return OAuth2AuthorizationRequest.from(req)
                    .additionalParameters(
                        req.additionalParameters + mapOf("prompt" to "consent")
                    )
                    .build()
            }

            override fun resolve(request: HttpServletRequest?, clientRegistrationId: String?): OAuth2AuthorizationRequest? {
                val req = defaultResolver.resolve(request, clientRegistrationId) ?: return null
                return OAuth2AuthorizationRequest.from(req)
                    .additionalParameters(
                        req.additionalParameters + mapOf("prompt" to "consent")
                    )
                    .build()
            }
        }


        http
            // ** 1. Apply CORS configuration **
            .cors { it.configurationSource(corsConfigurationSource()) }
            // ** 2. Disable CSRF as we are using JWT (stateless) **
            .csrf { it.disable() }
            .formLogin { it.disable() } // Disable default form login
            .httpBasic { it.disable() } // Disable HTTP Basic
            // ** 4. Make session management stateless **
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            // ** 3. Configure exception handling for authentication **
            .exceptionHandling {
                it.authenticationEntryPoint(jwtAuthenticationEntryPoint)
                // Optionally, add a custom access denied handler
                // it.accessDeniedHandler(customAccessDeniedHandler())
            }
            // ** 5. Define authorization rules **
            .authorizeHttpRequests { auth ->
                auth
                    // Public endpoints for authentication, registration, and API docs
                    .requestMatchers("/api/v1/auth/**", "/oauth2/**", "/login/oauth2/code/**").permitAll()
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs").permitAll()
                    .requestMatchers("/api/v1/forms/**", "/api/v1/files/download/**").permitAll()
                    // Any other request must be authenticated
                    .anyRequest().authenticated()
            }
            .oauth2Login { oauth2 ->
                oauth2
                    .authorizationEndpoint {
                        it.baseUri("/oauth2/authorize") // مسیر شروع لاگین
                        it.authorizationRequestRepository(httpCookieOAuth2AuthorizationRequestRepository) // <-- استفاده از مخزن کوکی

                        // <-- این قسمت مهمه، prompt رو override می‌کنه
                        it.authorizationRequestResolver(resolver) // <--- اینجا

                    }
                    .redirectionEndpoint{
                        it.baseUri("/login/oauth2/code/*") // مسیر بازگشت از گوگل
                    }
                    .userInfoEndpoint { it.userService(customOAuth2UserService) }
                    .successHandler(oAuth2AuthenticationSuccessHandler)
                    .failureHandler(oAuth2AuthenticationFailureHandler)
            }

        // Add the JWT filter before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}