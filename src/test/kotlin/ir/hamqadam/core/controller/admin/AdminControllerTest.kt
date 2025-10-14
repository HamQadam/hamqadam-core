package ir.hamqadam.core.controller.admin

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.share.model.I18nString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val userRepository: UserRepository
) {

    @BeforeEach
    fun setup() {
        userRepository.deleteAll()
        // Create a few users for the listing test
        userRepository.save(User(email = "user1@example.com", fullName = I18nString("User One", "", "")))
        userRepository.save(User(email = "user2@example.com", fullName = I18nString("User Two", "", "")))
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = ["admin:access"])
    fun `getAllUsers should return 200 OK with a list of users for admin`() {
        mockMvc.get("/api/v1/admin/users") {
            param("page", "0")
            param("size", "10")
        }.andExpect {
            status { isOk() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.content.length()") { value(2) }
            jsonPath("$.data.content[0].email") { value("user1@example.com") }
        }
    }

    @Test
    @WithMockUser(username = "nonadmin@example.com", authorities = ["user:read"]) // Lacks 'admin:access'
    fun `getAllUsers should return 403 Forbidden for non-admin user`() {
        mockMvc.get("/api/v1/admin/users")
            .andExpect {
                status { isForbidden() }
            }
    }
}