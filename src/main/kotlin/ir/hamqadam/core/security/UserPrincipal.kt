package ir.hamqadam.core.security

import ir.hamqadam.core.model.identity.User
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.OidcUserInfo
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.oauth2.core.user.OAuth2User

class UserPrincipal(
    private val user: User,
    private var attributes: Map<String, Any>,
    private val idToken: OidcIdToken? = null // برای نگهداری توکن OIDC
) : OidcUser, UserDetails { // هم OidcUser و هم UserDetails را پیاده‌سازی می‌کند

    // --- UserDetails methods ---
    override fun getAuthorities(): Collection<GrantedAuthority> {
        // از roleAssignments که به User اضافه کردیم استفاده می‌کنیم
        return user.roleAssignments
            .map { assignment -> SimpleGrantedAuthority("ROLE_" + assignment.role.name.uppercase()) }
            .toSet()
    }
    
    override fun getPassword(): String = user.passwordHash ?: ""
    override fun getUsername(): String = user.email!!
    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = true

    // --- OAuth2User methods ---
    override fun getName(): String = user.id.toString()
    override fun getAttributes(): Map<String, Any> = attributes

    // --- OidcUser methods ---
    override fun getClaims(): Map<String, Any> = attributes
    override fun getUserInfo(): OidcUserInfo? = null // می‌توانیم نادیده بگیریم
    override fun getIdToken(): OidcIdToken? = idToken

    // --- Custom method ---
    fun getUserEntity(): User = user
}