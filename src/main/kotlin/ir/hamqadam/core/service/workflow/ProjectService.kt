package ir.hamqadam.core.service.workflow

import ir.hamqadam.core.dto.workflow.ProjectCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.content.PostStatus
import ir.hamqadam.core.model.content.PostType
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.model.shared.AssignmentScope
import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.workflow.Project
import ir.hamqadam.core.repository.rbac.RoleAssignmentRepository
import ir.hamqadam.core.repository.rbac.RoleRepository
import ir.hamqadam.core.repository.workflow.ProjectRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) {
    fun createProject(
        request: ProjectCreationRequest,
        creator: User,
    ): Project {
        // Instantiate the project first to get a UUID
        val newProject = Project(
            name = request.name,
            // The descriptivePost is initialized here but will be linked below
            descriptivePost = Post(
                author = creator,
                title = request.name,
                contentBody = request.description.en ?: request.description.fa ?: "",
                postType = PostType.PROJECT_PROPOSAL,
                authorType = AuthorType.USER,
                status = PostStatus.PUBLISHED,
                parentEntityId = null, // Will be set after project creation
                parentEntityType = "PROJECT"
            )
        )

        // Set the polymorphic back-reference from the Post to the Project
        newProject.descriptivePost.parentEntityId = newProject.id

        val savedProject = projectRepository.save(newProject)

        // Assign the creator the PROJECT_ADMIN role for this new project
        roleRepository.findByName("PROJECT_ADMIN").ifPresent { adminRole ->
            val assignment =
                RoleAssignment(
                    user = creator,
                    role = adminRole,
                    scope = AssignmentScope.PROJECT,
                    scopeId = savedProject.id,
                )
            roleAssignmentRepository.save(assignment)
        }
        return savedProject
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Project =
        projectRepository
            .findById(id)
            .orElseThrow { ResourceNotFoundException("Project", "id", id) }
}