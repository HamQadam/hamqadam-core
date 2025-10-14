package ir.hamqadam.core.controller.gamification

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.features.gamification.dto.KudosCreationRequest
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.share.model.I18nString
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
class GamificationControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
    private val userRepository: UserRepository
) {
    private lateinit var giverUser: User
    private lateinit var receiverUser: User

    @BeforeEach
    fun setup() {
        userRepository.deleteAll()
        giverUser = userRepository.save(User(email = "giver.user@example.com", fullName = I18nString("Giver User", "", "")))
        receiverUser = userRepository.save(User(email = "receiver.user@example.com", fullName = I18nString("Receiver User", "", "")))
    }

    @Test
    @WithMockUser("giver.user@example.com")
    fun `giveKudos should return 201 Created for a valid request`() {
        val request = KudosCreationRequest(
            receiverId = receiverUser.id,
            message = "Thanks for the help!",
            parentEntityId = null,
            parentEntityType = null
        )

        mockMvc.post("/api/v1/gamification/kudos") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isCreated() }
            jsonPath("$.isSuccess") { value(true) }
            jsonPath("$.data.message") { value("Thanks for the help!") }
            jsonPath("$.data.giver.id") { value(giverUser.id.toString()) }
            jsonPath("$.data.receiver.id") { value(receiverUser.id.toString()) }
        }
    }

    @Test
    @WithMockUser("giver.user@example.com")
    fun `giveKudos should return 400 Bad Request when user gives kudos to themselves`() {
        val request = KudosCreationRequest(
            receiverId = giverUser.id, // Trying to give kudos to self
            message = "Self appreciation",
            parentEntityId = null,
            parentEntityType = null
        )

        mockMvc.post("/api/v1/gamification/kudos") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.isSuccess") { value(false) }
            jsonPath("$.error.message") { value("kudos.give.self") }
        }
    }
}