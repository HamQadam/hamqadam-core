package ir.hamqadam.core.features.auth.service

import ir.hamqadam.core.features.auth.service.user.OAuth2UserInfoFactory
import ir.hamqadam.core.features.identity.model.AccountStatus
import ir.hamqadam.core.features.identity.model.AuthProvider
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.share.model.I18nString
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class UserProcessor(
    private val userRepository: UserRepository,
    @Lazy private val userService: UserService,
) {

    private val logger: Logger = LoggerFactory.getLogger(UserProcessor::class.java)

    @Transactional
    fun processUser(userRequest: OAuth2UserRequest, oAuth2User: OAuth2User): User {
        val providerId = userRequest.clientRegistration.registrationId
        val accessToken = userRequest.accessToken.tokenValue
        val userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(providerId, oAuth2User.attributes, accessToken)

        val emailToUse = userInfo.getEmail()?.takeIf { it.isNotBlank() }
            ?: "${providerId}_${userInfo.getId()}@cityscape.ir"

        logger.info("Email to use user $emailToUse")

        val userOptional = userRepository.findByEmail(emailToUse)

        return if (userOptional != null) {
            val existingUser = userOptional
            val currentProvider = AuthProvider.valueOf(providerId.uppercase())
            if (!existingUser.linkedProviders.contains(currentProvider)) {
                existingUser.linkedProviders.add(currentProvider)
            }
            updateExistingUser(existingUser, userInfo)
        } else {
            registerNewUser(userRequest, userInfo, emailToUse)
        }
    }

    private fun registerNewUser(userRequest: OAuth2UserRequest, userInfo: ir.hamqadam.core.features.auth.service.user.OAuth2UserInfo, email: String): User {
        val newUser = User(
            email = email,
            passwordHash = "",
            fullName = I18nString(en = userInfo.getName(), fa = userInfo.getName(), ar = userInfo.getName()),
            profilePictureUrl = userInfo.getImageUrl(),
            accountStatus = AccountStatus.ACTIVE,
            authProvider = AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase()),
            providerId = userInfo.getId(),
            linkedProviders = mutableSetOf(AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase()))
        )
        val savedUser = userRepository.save(newUser)
        userService.assignDefaultUserRole(savedUser)
        return savedUser
    }

    private fun updateExistingUser(existingUser: User, userInfo: ir.hamqadam.core.features.auth.service.user.OAuth2UserInfo): User {
        existingUser.fullName = I18nString(en = userInfo.getName(), fa = userInfo.getName(), ar = userInfo.getName())
        existingUser.profilePictureUrl = userInfo.getImageUrl()
        existingUser.accountStatus = AccountStatus.ACTIVE
        return userRepository.save(existingUser)
    }
}