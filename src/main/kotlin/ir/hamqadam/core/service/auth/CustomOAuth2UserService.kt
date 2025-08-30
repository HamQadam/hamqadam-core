package ir.hamqadam.core.service.auth

import ir.hamqadam.core.aop.LoggingAspect
import ir.hamqadam.core.exception.OAuth2AuthenticationProcessingException
import ir.hamqadam.core.model.identity.AccountStatus
import ir.hamqadam.core.model.identity.AuthProvider
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.security.UserPrincipal
import ir.hamqadam.core.service.auth.oauth2.user.OAuth2UserInfo
import ir.hamqadam.core.service.auth.oauth2.user.OAuth2UserInfoFactory
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Lazy
import org.springframework.security.authentication.InternalAuthenticationServiceException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.oidc.user.OidcUser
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
        logger.info("CustomOAuth2UserService.loadUser called for ${userRequest.clientRegistration.registrationId}")

        val oAuth2User: OAuth2User = if (userRequest is OidcUserRequest) {
            processOidcUser(userRequest)
        } else {
            processOAuth2User(userRequest)
        }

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

        logger.info("Email to use $emailToUse")

        val userOptional = userRepository.findByEmail(emailToUse)
        val user: User

        if (userOptional != null) {
            user = userOptional

            // بررسی اینکه آیا این provider قبلاً لینک شده یا نه
            val currentProvider = AuthProvider.valueOf(providerId.uppercase())
            if (!user.linkedProviders.contains(currentProvider)) {
                // provider جدید رو اضافه کن
                user.linkedProviders.add(currentProvider)
                userRepository.save(user) // ذخیره تغییر
                logger.info("Linked new OAuth2 provider $currentProvider for user $emailToUse")
            }

            // بروزرسانی اطلاعات کاربر
            updateExistingUser(user, userInfo)
        } else {
            // کاربر جدید ثبت نام می‌شود
            user = registerNewUser(userRequest, userInfo, emailToUse)
        }

        val idToken = (oAuth2User as? OidcUser)?.idToken
        return UserPrincipal(user, oAuth2User.attributes, idToken)
    }

    private fun processOidcUser(oidcUserRequest: OidcUserRequest): OidcUser {
        // OidcUserService نمی‌تواند به صورت bean تزریق شود چون state دارد
        // پس یک نمونه جدید از آن می‌سازیم
        val oidcUserService = org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService()
        return oidcUserService.loadUser(oidcUserRequest)
    }

    private fun processOAuth2User(oauth2UserRequest: OAuth2UserRequest): OAuth2User {
        val oauth2UserService = DefaultOAuth2UserService()
        return oauth2UserService.loadUser(oauth2UserRequest)
    }

    private fun registerNewUser(userRequest: OAuth2UserRequest, userInfo: OAuth2UserInfo, email: String): User {
        logger.info("Registering new user with email: ${email}")
        val newUser = User(
            email = email, // <-- Use the provided email (real or placeholder)
            passwordHash = "", // No password for OAuth2 users
            fullName = I18nString(en = userInfo.getName(), fa = userInfo.getName(), ar = userInfo.getName()),
            profilePictureUrl = userInfo.getImageUrl(),
            accountStatus = AccountStatus.ACTIVE, // Automatically active for OAuth users
            authProvider = AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase()),
            providerId = userInfo.getId(),
            linkedProviders = mutableSetOf(AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase()))
        )
        val savedUser = userRepository.save(newUser)
        logger.info("New user registered with email: ${savedUser.email}")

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
