//package ir.hamqadam.core.controller
//
//import com.fasterxml.jackson.databind.ObjectMapper
//import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
//import ir.hamqadam.core.model.shared.I18nString
//import org.junit.jupiter.api.Test
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
//import org.springframework.boot.test.context.SpringBootTest
//import org.springframework.http.MediaType
//import org.springframework.test.web.servlet.MockMvc
//import org.springframework.test.web.servlet.post
//import org.springframework.transaction.annotation.Transactional
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@Transactional // Roll back transactions after each test
//class AuthControllerIntegrationTest @Autowired constructor(
//    private val mockMvc: MockMvc,
//    private val objectMapper: ObjectMapper
//) {
//
//    @Test
//    fun `should register a new user successfully`() {
//        val registrationRequest = UserRegistrationRequest(
//            fullName = I18nString("Test User", "کاربر تستی", null),
//            email = "test.user@example.com",
//            password = "password123"
//        )
//
//        mockMvc.post("/api/v1/auth/register") {
//            contentType = MediaType.APPLICATION_JSON
//            content = objectMapper.writeValueAsString(registrationRequest)
//            accept = MediaType.APPLICATION_JSON
//        }.andExpect {
//            status { isCreated() }
//            jsonPath("$.message") { value("User registered successfully! A verification email has been sent.") }
//        }
//    }
//}