package ir.hamqadam.core.config

import ir.hamqadam.core.features.auth.service.CustomOAuth2UserService
import ir.hamqadam.core.features.auth.service.CustomOidcUserService
import ir.hamqadam.core.features.auth.service.OAuth2AuthenticationFailureHandler
import ir.hamqadam.core.features.auth.service.OAuth2AuthenticationSuccessHandler
import ir.hamqadam.core.security.HttpCookieOAuth2AuthorizationRequestRepository
import ir.hamqadam.core.security.jwt.JwtAuthenticationEntryPoint
import ir.hamqadam.core.security.jwt.JwtAuthenticationFilter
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
    private val customOidcUserService: CustomOidcUserService,
    private val oAuth2AuthenticationSuccessHandler: OAuth2AuthenticationSuccessHandler,
    private val oAuth2AuthenticationFailureHandler: OAuth2AuthenticationFailureHandler, // <-- Inject the new handler
    private val httpCookieOAuth2AuthorizationRequestRepository: HttpCookieOAuth2AuthorizationRequestRepository, // <-- تزریق مخزن جدید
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
        configuration.allowedOrigins = listOf(
            "http://localhost:3000",
            "http://localhost:4200",

            "https://hamqadam.cityscape.ir",
            "https://stage.hamqadam.cityscape.ir",

            "https://namingbook.ir",
            "https://stage.namingbook.ir",

            "https://insightpulse.ir",
            "https://stage.insightpulse.ir"
        )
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
                    .requestMatchers("/api/v1/courses/**", "/api/v1/infrastructures/domains/check/**").permitAll()
                    .requestMatchers("/api/v1/journeys/reserve").permitAll()
                    // Any other request must be authenticated
                    .anyRequest().authenticated()
            }
            .oauth2Login { oauth2 ->
                oauth2
                    .authorizationEndpoint {
                        it.baseUri("/oauth2/authorize") // مسیر شروع لاگین
                        it.authorizationRequestRepository(httpCookieOAuth2AuthorizationRequestRepository) // <-- استفاده از مخزن کوکی
                    }
                    .redirectionEndpoint{
                        it.baseUri("/login/oauth2/code/*") // مسیر بازگشت از گوگل
                    }
                    .userInfoEndpoint {
                        // این خط را از قبل داشتید، که برای گیت‌هاب کار می‌کند
                        it.userService(customOAuth2UserService)

                        // ‼️ این خط جدید و کلیدی را اضافه کنید
                        // این خط به اسپرینگ می‌گوید که برای کاربران OIDC (گوگل) هم از همین سرویس استفاده کن
                        it.oidcUserService(customOidcUserService) // For Google
                    }
                    .successHandler(oAuth2AuthenticationSuccessHandler)
                    .failureHandler(oAuth2AuthenticationFailureHandler)
            }

        // Add the JWT filter before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}