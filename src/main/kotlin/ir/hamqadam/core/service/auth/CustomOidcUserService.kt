package ir.hamqadam.core.service.auth

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.security.UserPrincipal
import org.springframework.context.annotation.Lazy
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomOidcUserService(
    private val userProcessor: UserProcessor // We'll use a shared processor for logic
) : OAuth2UserService<OidcUserRequest, OidcUser> {

    @Transactional
    override fun loadUser(userRequest: OidcUserRequest): OidcUser {
        // 1. Get the initial user from Spring's default OIDC service
        val oidcUser = OidcUserService().loadUser(userRequest)

        // 2. Use the shared processor to find/create the user in your database
        val user = userProcessor.processUser(userRequest, oidcUser)

        // 3. Wrap and return your custom principal
        return UserPrincipal(user, oidcUser.attributes, oidcUser.idToken)
    }
}