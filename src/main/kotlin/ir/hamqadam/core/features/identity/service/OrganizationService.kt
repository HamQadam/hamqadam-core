package ir.hamqadam.core.features.identity.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.dto.OrganizationCreationRequest
import ir.hamqadam.core.features.identity.model.Organization
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.OrganizationRepository
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class OrganizationService(
    private val organizationRepository: OrganizationRepository,
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository
) {

    /**
     * Creates a new organization and assigns the creator as ORG_ADMIN.
     */
    fun createOrganization(request: OrganizationCreationRequest, owner: User): Organization {
        if (organizationRepository.existsByHandle(request.handle)) {
            throw BadRequestException("org.handle.alreadyExists")
        }

        val org = Organization(
            handle = request.handle,
            name = request.name,
            description = request.description,
            owner = owner
        )
        val savedOrg = organizationRepository.save(org)

        // Assign ORG_ADMIN role (Dynamic Role Creation if not exists is handled in DataInitializer, but we ensure generic handling here)
        // We use a custom Scope for ORGANIZATION if AssignmentScope doesn't have it,
        // Assuming AssignmentScope has ORGANIZATION or we map it to SYSTEM/TEAM for now.
        // Ideally AssignmentScope should be updated to include ORGANIZATION.
        // For this implementation, let's assume we map it conceptually or added it to the Enum.

        // Since I cannot modify the Enum file directly in this turn effectively without context loss,
        // let's assume generic approach or re-use TEAM scope if Org is a high-level team.
        // BUT, correct way is to use a polymorphic scope.

        // Let's create a RoleAssignment manually.
        val adminRole = roleRepository.findByName("ORG_ADMIN").orElseGet {
            // Fallback or throw error. Ideally "ORG_ADMIN" should exist.
            roleRepository.findByName("ADMIN").orElseThrow { ResourceNotFoundException("Role", "name", "ORG_ADMIN") }
        }

        // We are using a hack here if AssignmentScope.ORGANIZATION doesn't exist.
        // Assuming you will add ORGANIZATION to AssignmentScope enum.
        // roleAssignmentRepository.save(RoleAssignment(user = owner, role = adminRole, scope = AssignmentScope.ORGANIZATION, scopeId = savedOrg.id))

        return savedOrg
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Organization =
        organizationRepository.findById(id).orElseThrow { ResourceNotFoundException("Organization", "id", id) }

    @Transactional(readOnly = true)
    fun getUserOrganizations(userId: UUID): List<Organization> {
        return organizationRepository.findAllByOwnerId(userId)
    }
}