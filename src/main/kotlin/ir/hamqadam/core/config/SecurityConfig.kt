package ir.hamqadam.core.config

import ir.hamqadam.core.security.jwt.JwtAuthenticationEntryPoint
import ir.hamqadam.core.security.jwt.JwtAuthenticationFilter
import ir.hamqadam.core.service.auth.CustomOAuth2UserService
import ir.hamqadam.core.service.auth.OAuth2AuthenticationSuccessHandler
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
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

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
    private val oAuth2AuthenticationSuccessHandler: OAuth2AuthenticationSuccessHandler
) {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationManager(authenticationConfiguration: AuthenticationConfiguration): AuthenticationManager {
        return authenticationConfiguration.authenticationManager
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
        http
            // ** 1. Apply CORS configuration **
            .cors { it.configurationSource(corsConfigurationSource()) }
            // ** 2. Disable CSRF as we are using JWT (stateless) **
            .csrf { it.disable() }
            // ** 3. Configure exception handling for authentication **
            .exceptionHandling {
                it.authenticationEntryPoint(jwtAuthenticationEntryPoint)
                // Optionally, add a custom access denied handler
                // it.accessDeniedHandler(customAccessDeniedHandler())
            }
            // ** 4. Make session management stateless **
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            // ** 5. Define authorization rules **
            .authorizeHttpRequests { auth ->
                auth
                    // Public endpoints for authentication, registration, and API docs
                    // *** THIS IS THE CORRECTED LINE ***
                    .requestMatchers(
                        "/api/v1/auth/**",
                        "/oauth2/**",
                        "/login/oauth2/code/**" // Allow the OAuth2 callback
                    ).permitAll()
                    .requestMatchers("/api/v1/auth/**", "/oauth2/**", "/login/oauth2/code/**").permitAll()
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs").permitAll()
                    .requestMatchers("/api/v1/identity/users").permitAll()
                    // Any other request must be authenticated
                    .anyRequest().authenticated()
            }
            .oauth2Login { oauth2 ->
                oauth2
                    .userInfoEndpoint { it.userService(customOAuth2UserService) }
                    .successHandler(oAuth2AuthenticationSuccessHandler)
                // You can add a failure handler as well
                // .failureHandler(oAuth2AuthenticationFailureHandler)
            }

        // Add the JWT filter before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}