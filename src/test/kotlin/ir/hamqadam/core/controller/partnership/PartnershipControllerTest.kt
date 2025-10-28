package ir.hamqadam.core.controller.partnership

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.partnership.dto.VentureCreationRequest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PartnershipControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository
) {

    @BeforeEach
    fun setup() {
        // Ensure repositories are clean before each test
        userRepository.deleteAll()
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = ["admin:access"])
    fun `createVenture should return 201 Created for admin user`() {
        val request = VentureCreationRequest(name = "My New Venture")

        mockMvc.post("/api/v1/partnerships/ventures") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.name") { value("My New Venture") }
        }
    }

    @Test
    @WithMockUser(username = "regular.user@example.com", authorities = ["user:read"]) // Lacks 'admin:access'
    fun `createVenture should return 403 Forbidden for non-admin user`() {
        val request = VentureCreationRequest(name = "Forbidden Venture")

        mockMvc.post("/api/v1/partnerships/ventures") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isForbidden() }
        }
    }
}