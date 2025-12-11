package ir.hamqadam.core.features.workflow.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.content.model.Post
import ir.hamqadam.core.features.content.model.PostStatus
import ir.hamqadam.core.features.content.model.PostType
import ir.hamqadam.core.features.content.repository.PostRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.features.workflow.dto.ProjectCreationRequest
import ir.hamqadam.core.features.workflow.dto.ProjectUpdateRequest
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.model.AuthorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val postRepository: PostRepository,
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
) {
    fun createProject(request: ProjectCreationRequest, creator: User): Project {
        val descriptivePost = Post(
            author = creator,
            title = request.name,
            contentBody = request.description.en ?: request.description.fa ?: "",
            postType = PostType.PROJECT_PROPOSAL,
            authorType = AuthorType.USER,
            status = PostStatus.PUBLISHED,
            parentEntityId = null,
            parentEntityType = "PROJECT"
        )
        val newProject = Project(
            name = request.name,
            descriptivePost = descriptivePost,
            owner = creator,
            // [NEW Fields]
            colorCode = request.colorCode,
            deadline = request.deadline
        )
        // Set the polymorphic back-reference from the Post to the Project
        newProject.descriptivePost.parentEntityId = newProject.id

        postRepository.save(descriptivePost)
        val savedProject = projectRepository.save(newProject)

        // Assign the creator the PROJECT_ADMIN role
        roleRepository.findByName("PROJECT_ADMIN").ifPresent { adminRole ->
            roleAssignmentRepository.save(RoleAssignment(
                user = creator,
                role = adminRole,
                scope = AssignmentScope.PROJECT,
                scopeId = savedProject.id
            ))
        }
        return savedProject
    }

    fun updateProject(projectId: UUID, request: ProjectUpdateRequest): Project {
        val project = findById(projectId)
        request.name?.let { project.name = it }
        request.description?.let {
            project.descriptivePost.title = it
            project.descriptivePost.contentBody = it.en ?: it.fa ?: ""
        }
        // [NEW Fields]
        request.colorCode?.let { project.colorCode = it }
        request.deadline?.let { project.deadline = it }
        request.logoUrl?.let { project.logoUrl = it }

        project.updatedAt = Instant.now()
        return projectRepository.save(project)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Project =
        projectRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Project", "id", id) }
}