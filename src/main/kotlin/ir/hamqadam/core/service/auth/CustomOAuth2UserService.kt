package ir.hamqadam.core.service.auth

import ir.hamqadam.core.model.identity.AccountStatus
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.auth.UserService
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.context.annotation.Lazy // <-- **IMPORT THIS**
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.transaction.annotation.Transactional

@Service
class CustomOAuth2UserService(
    private val userRepository: UserRepository,
    @Lazy private val userService: UserService, // <-- **FIX: Use @Lazy to break the cycle** // To assign default roles
    private val userDetailsService: UserDetailsService // Inject your existing UserDetailsService
) : DefaultOAuth2UserService() {

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        print("------------------------- loading user -------------------------")
        val oAuth2User = super.loadUser(userRequest)
        val attributes = oAuth2User.attributes
        val email = attributes["email"] as String? ?: throw IllegalArgumentException("Email not found from OAuth2 provider")

        print(email)

        // Find or create the user in your local database
        val user = userRepository.findByEmail(email) ?: registerNewOAuth2User(attributes)

        // *** START OF THE FIX ***
        // After finding/creating the user, load their details (including authorities) from your system
        val userDetails = userDetailsService.loadUserByUsername(user.email!!)

        // Get the attribute name that Spring Security uses to identify the user's name
        val userNameAttributeName = userRequest.clientRegistration.providerDetails
            .userInfoEndpoint.userNameAttributeName

        // Create a new OAuth2User that includes YOUR authorities, not Google's default ones
        return DefaultOAuth2User(
            userDetails.authorities, // Use the authorities from your database
            attributes,              // Keep the original attributes from the provider (name, picture, etc.)
            userNameAttributeName    // Tell Spring Security which attribute is the "name"
        )
        // *** END OF THE FIX ***
    }


    private fun registerNewOAuth2User(attributes: Map<String, Any>): User {
        val email = attributes["email"] as String
        val fullName = attributes["name"] as String

        val newUser = User(
            email = email,
            passwordHash = null, // No password for OAuth2 users
            fullName = I18nString(en = fullName, fa = fullName, ar = fullName),
            profilePictureUrl = attributes["picture"] as String?,
            accountStatus = AccountStatus.ACTIVE, // Automatically active
            telegramId = null,
            bio = null,
            skills = null,
        )

        val savedUser = userRepository.save(newUser)
        // Assign the default "USER" role
        userService.assignDefaultUserRole(savedUser)
        return savedUser
    }
}