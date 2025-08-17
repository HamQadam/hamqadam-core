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
import org.springframework.transaction.annotation.Transactional

@Service
class CustomOAuth2UserService(
    private val userRepository: UserRepository,
    @Lazy private val userService: UserService, // <-- **FIX: Use @Lazy to break the cycle** // To assign default roles
) : DefaultOAuth2UserService() {

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User = super.loadUser(userRequest)
        val attributes = oAuth2User.attributes
        val email = attributes["email"] as String

        val user = userRepository.findByEmail(email) ?: registerNewOAuth2User(attributes)

        // You can add more logic here, e.g., update user's profile picture from Google
        // user.profilePictureUrl = attributes["picture"] as String?
        // userRepository.save(user)

        return oAuth2User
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
        userService.assignDefaultUserRole(savedUser) // Assign USER role
        return savedUser
    }
}