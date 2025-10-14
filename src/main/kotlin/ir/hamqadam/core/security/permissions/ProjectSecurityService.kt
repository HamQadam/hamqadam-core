package ir.hamqadam.core.security.permissions

import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service("projectSecurityService")
@Transactional(readOnly = true)
class ProjectSecurityService(
    private val userRepository: UserRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository
) {
    fun canManageProject(projectId: UUID, username: String): Boolean {
        val user = userRepository.findByEmail(username) ?: return false
        // Check for a role like 'PROJECT_ADMIN' in the scope of this project
        return roleAssignmentRepository.existsByUserAndScopeAndScopeIdAndRoleName(
            user, AssignmentScope.PROJECT, projectId, "PROJECT_ADMIN"
        )
    }
}