package ir.hamqadam.core.service

import ir.hamqadam.core.repository.RoleAssignmentRepository
import ir.hamqadam.core.repository.UserRepository
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Service to load user-specific data for Spring Security.
 * It integrates our custom User model with Spring's security framework.
 */
@Service
class UserDetailsService(
    private val userRepository: UserRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) : UserDetailsService {
    companion object {
        private val logger: Logger = LoggerFactory.getLogger(this::class.java)
    }

    /**
     * Locates the user based on the email (username).
     * After finding the user, it loads all their assigned roles and permissions.
     */
    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        logger.debug("Attempting to load user by username: {}", username)

        val user =
            userRepository
                .findByEmail(username)
//                .orElseThrow {
//                    logger.warn("User not found with email: {}", username)
//                    UsernameNotFoundException("User not found with email: $username")
//                }

        if (user == null) {
            logger.warn("User not found with email: {}", username)
            throw UsernameNotFoundException("User not found with email: $username")
        }

        // Fetch all role assignments for the user
        val roleAssignments = roleAssignmentRepository.findByUser(user)

        // Collect all permissions from the user's roles
        val authorities: Set<GrantedAuthority> =
            roleAssignments
                .flatMap { assignment ->
                    // Each role can have multiple permissions
                    assignment.role.permissions.map { permission ->
                        SimpleGrantedAuthority(permission.name)
                    }
                }.toSet() // Use a Set to avoid duplicate authorities

        logger.info("Successfully loaded user '{}' with authorities: {}", username, authorities)

        return org.springframework.security.core.userdetails.User(
            user.email,
            user.passwordHash,
            true,
            true,
            true,
            true,
            authorities,
        )
    }
}
