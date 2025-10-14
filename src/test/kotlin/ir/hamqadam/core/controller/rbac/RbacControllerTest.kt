package ir.hamqadam.core.controller.rbac

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional
import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.rbac.dto.RoleAssignmentRequestDTO
import ir.hamqadam.core.features.rbac.model.Permission
import ir.hamqadam.core.features.rbac.model.Role
import ir.hamqadam.core.features.rbac.repository.PermissionRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.model.I18nString
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RbacControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
    private val roleRepository: RoleRepository,
    private val permissionRepository: PermissionRepository,
    private val userRepository: UserRepository
) {

    private lateinit var testUser: User
    private lateinit var testRole: Role

    @BeforeEach
    fun setup() {
        // Clear and setup necessary data before each test
        permissionRepository.deleteAll()
        roleRepository.deleteAll()
        userRepository.deleteAll()

        val adminPermission = permissionRepository.save(Permission(name = "admin:access"))
        testRole = roleRepository.save(Role(name = "ADMIN", description = "Admin role", permissions = mutableSetOf(adminPermission)))
        testUser = userRepository.save(User(id = UUID.randomUUID(), email = "test.admin@example.com", fullName = I18nString("test", "تست", "")))
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = ["admin:access"])
    fun `getAllRoles should return 200 OK for admin user`() {
        mockMvc.get("/api/v1/rbac/roles") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data[0].name") { value("ADMIN") }
        }
    }

    @Test
    @WithMockUser(username = "user@example.com", authorities = ["user:read"])
    fun `getAllRoles should return 403 Forbidden for non-admin user`() {
        mockMvc.get("/api/v1/rbac/roles") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isForbidden() }
        }
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = ["admin:access"])
    fun `assignRole should return 201 Created for valid request`() {
        val request = RoleAssignmentRequestDTO(
            userId = testUser.id,
            roleName = "ADMIN",
            scope = AssignmentScope.SYSTEM,
            scopeId = null
        )

        mockMvc.post("/api/v1/rbac/assignments") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.userId") { value(testUser.id.toString()) }
            jsonPath("$.data.roleName") { value("ADMIN") }
        }
    }
}