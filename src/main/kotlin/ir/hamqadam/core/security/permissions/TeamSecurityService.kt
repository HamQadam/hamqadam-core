package ir.hamqadam.core.security.permissions

import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service("teamSecurityService") // The bean name must match the one used in @PreAuthorize
@Transactional(readOnly = true)
class TeamSecurityService(
    private val userRepository: UserRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) {
    fun isTeamAdmin(
        teamId: UUID,
        username: String,
    ): Boolean {
        val user =
            userRepository.findByEmail(username)
                ?: throw UsernameNotFoundException("User not found")

        // Check if a role assignment exists for this user, with the scope "TEAM",
        // the given teamId, and the role "TEAM_ADMIN".
        return roleAssignmentRepository.existsByUserAndScopeAndScopeIdAndRoleName(
            user = user,
            scope = AssignmentScope.TEAM,
            scopeId = teamId,
            roleName = "TEAM_ADMIN",
        )
    }
}
