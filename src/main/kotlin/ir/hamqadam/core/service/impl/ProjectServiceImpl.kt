package ir.hamqadam.core.service.impl

import ir.hamqadam.core.controller.dto.project.ProjectCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.content.PostType
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.model.shared.AssignmentScope
import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.workflow.Project
import ir.hamqadam.core.repository.PostRepository // **FIXED: Was DescriptivePostRepository**
import ir.hamqadam.core.repository.ProjectRepository
import ir.hamqadam.core.repository.RoleAssignmentRepository
import ir.hamqadam.core.repository.RoleRepository
import ir.hamqadam.core.service.ProjectService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ProjectServiceImpl(
    private val projectRepository: ProjectRepository,
    private val postRepository: PostRepository, // **FIXED: Correct repository injected**
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository
) : ProjectService {

    override fun createProject(request: ProjectCreationRequest, creator: User): Project {
        val descriptivePost = Post(
            author = creator,
            title = request.name,
            contentBody = request.description.fa ?: request.description.en ?: "", // **FIXED: Added contentBody**
            postType = PostType.PROJECT_PROPOSAL,
            authorType = AuthorType.USER,
            id = TODO(),
            parentEntityId = TODO(),
            parentEntityType = TODO(),
//            authorId = TODO(),
//            sections = TODO(),
            status = TODO(),
            createdAt = TODO(),
            updatedAt = TODO()
        )
        // Post is saved via cascade from Project
        val newProject = Project(
            name = request.name,
            descriptivePost = descriptivePost
        )
        // Set the back-reference for the polymorphic relationship
//        descriptivePost.parentEntityId = newProject.id
//        descriptivePost.parentEntityType = "PROJECT"

        val savedProject = projectRepository.save(newProject)

        roleRepository.findByName("PROJECT_ADMIN").ifPresent { adminRole ->
            val assignment = RoleAssignment(
                user = creator,
                role = adminRole,
                scope = AssignmentScope.PROJECT, // **FIXED: Use Enum**
                scopeId = savedProject.id
            )
            roleAssignmentRepository.save(assignment)
        }
        return savedProject
    }

    override fun findById(id: UUID): Project {
        return projectRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Project", "id", id) }
    }
}