package ir.hamqadam.core.service.workflow

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.rbac.model.Role
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.features.workflow.dto.ProjectCreationRequest
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.service.ProjectService
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class ProjectServiceTest {

    @Mock
    private lateinit var projectRepository: ProjectRepository
    @Mock
    private lateinit var roleRepository: RoleRepository
    @Mock
    private lateinit var roleAssignmentRepository: RoleAssignmentRepository

    @InjectMocks
    private lateinit var projectService: ProjectService

    @Test
    fun `createProject should create project and assign admin role to creator`() {
        // ARRANGE
        val creator = User(id = UUID.randomUUID(), email = "creator@example.com", fullName = mock())
        val request = ProjectCreationRequest(
            name = I18nString("New Project", "پروژه جدید", null),
            description = I18nString("A test project.", "یک پروژه تستی.", null)
        )
        val adminRole = Role(name = "PROJECT_ADMIN", description = "Admin of a project", permissions = mutableSetOf())

        whenever(projectRepository.save(any())).thenAnswer { it.arguments[0] }
        whenever(roleRepository.findByName("PROJECT_ADMIN")).thenReturn(Optional.of(adminRole))

        // ACT
        val createdProject = projectService.createProject(request, creator)

        // ASSERT
        assertNotNull(createdProject)
        assertEquals("New Project", createdProject.name.en)
        assertEquals(createdProject.id, createdProject.descriptivePost.parentEntityId) // Check back-reference

        // Verify that the role assignment was saved correctly
        val assignmentCaptor = argumentCaptor<RoleAssignment>()
        verify(roleAssignmentRepository, times(1)).save(assignmentCaptor.capture())

        val capturedAssignment = assignmentCaptor.firstValue
        assertEquals(creator.id, capturedAssignment.user.id)
        assertEquals("PROJECT_ADMIN", capturedAssignment.role.name)
        assertEquals(AssignmentScope.PROJECT, capturedAssignment.scope)
        assertEquals(createdProject.id, capturedAssignment.scopeId)
    }
}