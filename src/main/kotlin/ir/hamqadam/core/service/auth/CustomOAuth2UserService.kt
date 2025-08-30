package ir.hamqadam.core.service.auth

import ir.hamqadam.core.aop.LoggingAspect
import ir.hamqadam.core.exception.OAuth2AuthenticationProcessingException
import ir.hamqadam.core.model.identity.AccountStatus
import ir.hamqadam.core.model.identity.AuthProvider
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.auth.oauth2.user.OAuth2UserInfo
import ir.hamqadam.core.service.auth.oauth2.user.OAuth2UserInfoFactory
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.security.authentication.InternalAuthenticationServiceException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * This service is responsible for processing users logging in via OAuth2 providers.
 * It integrates with the existing UserService and UserDetailsService to respect the
 * application's RBAC model and business logic.
 */
@Service
class CustomOAuth2UserService(
    private val userRepository: UserRepository,
    @Lazy private val userService: UserService, // Use @Lazy to break the circular dependency
    private val userDetailsService: UserDetailsService // Use your existing UserDetailsService
) : DefaultOAuth2UserService() {

    val logger: Logger = LoggerFactory.getLogger(DefaultOAuth2UserService::class.java)

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User = super.loadUser(userRequest)
        try {
            return processOAuth2User(userRequest, oAuth2User)
        } catch (ex: AuthenticationException) {
            throw ex
        } catch (ex: Exception) {
            throw InternalAuthenticationServiceException(ex.message, ex.cause)
        }
    }

    private fun processOAuth2User(userRequest: OAuth2UserRequest, oAuth2User: OAuth2User): OAuth2User {
        val providerId = userRequest.clientRegistration.registrationId
        val accessToken = userRequest.accessToken.tokenValue
        val userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(providerId, oAuth2User.attributes, accessToken)

        val emailToUse = userInfo.getEmail()?.takeIf { it.isNotBlank() }
            ?: "${providerId}_${userInfo.getId()}@cityscape.ir"

        val attributes = oAuth2User.attributes.toMutableMap()
        attributes["email"] = emailToUse




        val userOptional = userRepository.findByEmail(emailToUse)
        val user: User

        if (userOptional != null) {
            // Case 1: User with this email already exists
            user = userOptional

            if (user.authProvider != AuthProvider.valueOf(providerId.uppercase())) {
                throw OAuth2AuthenticationProcessingException(
                    "Looks like you're signed up with ${user.authProvider}. " +
                            "Please use your ${user.authProvider} account to login."
                )
            }
            // Update existing user's info (e.g., name, profile picture)
            updateExistingUser(user, userInfo)
        } else {
            // Case 2: User does not exist, register a new one
            // --- CHANGE: Pass the generated email to the register method ---
            user = registerNewUser(userRequest, userInfo, emailToUse)
        }

        // After finding/creating the user, load their details using your existing UserDetailsService
        // This ensures the correct authorities (from RoleAssignment) are loaded.
        val userDetails = userDetailsService.loadUserByUsername(user.email!!)

        val userNameAttributeName = userRequest.clientRegistration.providerDetails
            .userInfoEndpoint.userNameAttributeName

        // Return a new OAuth2User that combines your app's authorities with the provider's attributes
        return DefaultOAuth2User(
            userDetails.authorities,
            attributes,
            userNameAttributeName
        )
    }

    private fun registerNewUser(userRequest: OAuth2UserRequest, userInfo: OAuth2UserInfo, email: String): User {
        val newUser = User(
            email = email, // <-- Use the provided email (real or placeholder)
            passwordHash = "", // No password for OAuth2 users
            fullName = I18nString(en = userInfo.getName(), fa = userInfo.getName(), ar = userInfo.getName()),
            profilePictureUrl = userInfo.getImageUrl(),
            accountStatus = AccountStatus.ACTIVE, // Automatically active for OAuth users
            authProvider = AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase()),
            providerId = userInfo.getId()
        )
        val savedUser = userRepository.save(newUser)

        // Use your existing UserService to assign the default role correctly
        userService.assignDefaultUserRole(savedUser)

        return savedUser
    }

    private fun updateExistingUser(existingUser: User, userInfo: OAuth2UserInfo): User {
        existingUser.fullName = I18nString(en = userInfo.getName(), fa = userInfo.getName(), ar = userInfo.getName())
        existingUser.profilePictureUrl = userInfo.getImageUrl()
        return userRepository.save(existingUser)
//        return existingUser // No need to save, @Transactional handles it
    }
}
