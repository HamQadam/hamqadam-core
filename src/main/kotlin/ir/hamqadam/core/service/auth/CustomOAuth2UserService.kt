package ir.hamqadam.core.service.auth

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.security.UserPrincipal
import org.springframework.context.annotation.Lazy
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomOAuth2UserService(
    private val userProcessor: UserProcessor // It also uses the shared processor
) : OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        // 1. Get the initial user from Spring's default OAuth2 service
        val oauth2User = DefaultOAuth2UserService().loadUser(userRequest)

        // 2. Use the shared processor to find/create the user
        val user = userProcessor.processUser(userRequest, oauth2User)

        // 3. Wrap and return your custom principal
        return UserPrincipal(user, oauth2User.attributes, null)
    }
}