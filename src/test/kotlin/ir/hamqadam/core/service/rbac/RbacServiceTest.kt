package ir.hamqadam.core.service.rbac

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.dto.RoleAssignmentRequestDTO
import ir.hamqadam.core.features.rbac.model.Role
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.features.rbac.service.RbacService
import ir.hamqadam.core.share.model.AssignmentScope
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class RbacServiceTest {

    @Mock
    private lateinit var roleRepository: RoleRepository
    @Mock
    private lateinit var userRepository: UserRepository
    @Mock
    private lateinit var roleAssignmentRepository: RoleAssignmentRepository

    @InjectMocks
    private lateinit var rbacService: RbacService

    private lateinit var testUser: User
    private lateinit var testRole: Role

    @BeforeEach
    fun setUp() {
        testUser = User(id = UUID.randomUUID(), email = "test@example.com", fullName = mock())
        testRole = Role(name = "PROJECT_ADMIN", description = "Test Role", permissions = mutableSetOf())
    }

    @Test
    fun `assignRoleToUser should create assignment successfully`() {
        // ARRANGE
        val projectId = UUID.randomUUID()
        val request = RoleAssignmentRequestDTO(
            userId = testUser.id,
            roleName = "PROJECT_ADMIN",
            scope = AssignmentScope.PROJECT,
            scopeId = projectId
        )
        whenever(userRepository.findById(testUser.id)).thenReturn(Optional.of(testUser))
        whenever(roleRepository.findByName("PROJECT_ADMIN")).thenReturn(Optional.of(testRole))
        whenever(roleAssignmentRepository.save(any())).thenAnswer { it.arguments[0] }

        // ACT
        val result = rbacService.assignRoleToUser(request)

        // ASSERT
        assertNotNull(result)
        assertEquals(testUser.id, result.user.id)
        assertEquals("PROJECT_ADMIN", result.role.name)
        assertEquals(AssignmentScope.PROJECT, result.scope)
        assertEquals(projectId, result.scopeId)

        verify(roleAssignmentRepository, times(1)).save(any())
    }

    @Test
    fun `assignRoleToUser should throw ResourceNotFoundException for non-existent user`() {
        // ARRANGE
        val request = RoleAssignmentRequestDTO(UUID.randomUUID(), "USER", AssignmentScope.SYSTEM, null)
        whenever(userRepository.findById(any())).thenReturn(Optional.empty())

        // ACT & ASSERT
        assertThrows<ResourceNotFoundException> {
            rbacService.assignRoleToUser(request)
        }
    }

    @Test
    fun `assignRoleToUser should throw BadRequestException for SYSTEM scope with scopeId`() {
        // ARRANGE
        val request = RoleAssignmentRequestDTO(testUser.id, "ADMIN", AssignmentScope.SYSTEM, UUID.randomUUID())
        whenever(userRepository.findById(testUser.id)).thenReturn(Optional.of(testUser))
        whenever(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(testRole))


        // ACT & ASSERT
        val exception = assertThrows<BadRequestException> {
            rbacService.assignRoleToUser(request)
        }
        assertEquals("rbac.assignment.system.noScopeId", exception.message)
    }

    @Test
    fun `revokeRoleAssignment should delete the assignment`() {
        // ARRANGE
        val assignmentId = UUID.randomUUID()
        whenever(roleAssignmentRepository.existsById(assignmentId)).thenReturn(true)
        // Use `doNothing()` for methods that return void
        doNothing().`when`(roleAssignmentRepository).deleteById(assignmentId)

        // ACT
        rbacService.revokeRoleAssignment(assignmentId)

        // ASSERT
        // Verify that deleteById was called exactly once with the correct ID
        verify(roleAssignmentRepository, times(1)).deleteById(assignmentId)
    }
}